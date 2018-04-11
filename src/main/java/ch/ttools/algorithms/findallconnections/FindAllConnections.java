package ch.ttools.algorithms.findallconnections;

import javafx.util.Pair;
import ch.ttools.datastructures.Connection;
import ch.ttools.datastructures.Stop;
import ch.ttools.datastructures.StopPoint;
import ch.ttools.datastructures.TrainSection;
import ch.ttools.utils.StaticMethods;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;

/**
 * Created by jlie on 01.06.2017.
 */
public class FindAllConnections {

    public static void main(String[] args) {
        String pathStops = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HS.att";
        String pathStopPoints = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HSB.att";
        String pathMinimalTransferTimes = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_Umsteigezeiten_HSB.att";
        String pathTrainSections = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_FPFE.att";
        Map<Integer, Stop> stopPerId = StaticMethods.readStopsFromVisumAttributeFile(pathStops);
        Map<Integer, StopPoint> stopPointPerId = StaticMethods.readStopPointsFromVisumAttributeFile(stopPerId, pathStopPoints);
        Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimePerFromToStopPointPair = StaticMethods.readMinimalTransferTimesFromVisumAttributeFile(stopPointPerId, pathMinimalTransferTimes);
        List<TrainSection> trainSections = StaticMethods.readTrainSectionsFromVisumAttributeFile(pathTrainSections, stopPerId, stopPointPerId);
        List<TrainSection> inOutTrainSections = StaticMethods.createInOutSectionsFromSimpleSections(trainSections);
        System.out.println(trainSections.size());
        Function<Stop, Boolean> calculateFromStop = new Function<Stop, Boolean>() {
            @Override
            public Boolean apply(Stop stop) {
                return stop.getId() == 1311;
//                return stop.getId() < 800;
//                return true;
            }
        };
        int nbFromStopsToCalculate = 0;
        for (Stop stop : stopPerId.values()) {
            if (calculateFromStop.apply(stop)) nbFromStopsToCalculate += 1;
        }
        System.out.println("number of from-Stop's to calculate: " + nbFromStopsToCalculate);
        long startTime = System.currentTimeMillis();
        FindAllConnections findAllConnections = new FindAllConnections();
        ConnectionsPerFromToStopContainer container = findAllConnections.findAllConnections(inOutTrainSections, minimalTransferTimePerFromToStopPointPair, calculateFromStop);
        System.out.println("nb Connection-objects created: " + Connection.NB_CONNECTIONS);
        System.out.println("finished. time: " + (System.currentTimeMillis() - startTime));
        System.out.println(container.getAllConnections().size());
//        Stop fromStop = new Stop(1311, "", "");
//        Stop toStop = new Stop(2670, "", "");
        StaticMethods.writeConnectionsToCSV(container.getAllConnections(), "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_all_connections.csv");
    }

    public ConnectionsPerFromToStopContainer findAllConnections(List<TrainSection> trainSections, Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimePerFromToStopPointPair, Function<Stop, Boolean> calculateFromStop) {
        long startSorting = System.currentTimeMillis();
        trainSections.sort(new Comparator<TrainSection>() {
            @Override
            public int compare(TrainSection trainsSection1, TrainSection trainSection2) {
                int sign = Integer.compare(trainsSection1.getDep(), trainSection2.getDep());
                if (sign != 0) return sign;
                else return Integer.compare(trainsSection1.getArr(), trainSection2.getArr());
            }
        });
        long sortingTime = System.currentTimeMillis() - startSorting;
        long startKernel = System.currentTimeMillis();
        long handlingTime = 0;
        long connectionIterationTime = 0;
        long getTransferTimesTime = 0;
        long createNewConnectionTime = 0;
        long nbHandlings = 0;
        ConnectionsPerFromToStopContainer container = new ConnectionsPerFromToStopContainer();
        int ind = 0;
        int maxNumberOfConnections = 0;
        long lastTime = System.currentTimeMillis();
        for (TrainSection aTrainSection : trainSections) {
            Stop fromStop = aTrainSection.getFromStopPoint().getStop();
            Map<Stop, ConnectionsPerFromToStop> connectionsPerFromToStopPerToStop = container.connectionsPerFromToStopPerToStop(fromStop);
            if (connectionsPerFromToStopPerToStop != null) {
                StopPoint fromStopPoint = aTrainSection.getFromStopPoint();
                for (Map.Entry<Stop, ConnectionsPerFromToStop> aEntry : connectionsPerFromToStopPerToStop.entrySet()) {
                    Stop connectionFromStop = aEntry.getKey();
                    if (calculateFromStop.apply(connectionFromStop)) {  // TODO why that ???
                        long startConnectionIterationTime = System.currentTimeMillis();
                        TreeSet<Connection> connections = aEntry.getValue().getConnections();
                        for (Connection connection : connections) {
                            if (aTrainSection.getDep() >= connection.getArr() + Parameters.MAX_WAITING_TIME) break;
                            maxNumberOfConnections = connections.size() > maxNumberOfConnections ? connections.size() : maxNumberOfConnections;
                            if (!connection.getLastTrain().equals(aTrainSection.getTrain())) {
                                if (connection.getNbTransfers() == Parameters.MAX_NB_TRANSFERS) continue;
                                StopPoint connectionToStopPoint = connection.getToStopPoint();
                                long startTime = System.currentTimeMillis();
                                Integer minimalTransferTime = minimalTransferTimePerFromToStopPointPair.get(
                                        new Pair<>(connectionToStopPoint, fromStopPoint));
                                getTransferTimesTime += (System.currentTimeMillis() - startTime);
                                if (minimalTransferTime != null) {
                                    if (connection.getArr() + minimalTransferTime <= aTrainSection.getDep()) {
                                        for (TrainSection inOutTrainSection : aTrainSection.getInOutTrainSections()) {
                                            long anotherStartTime = System.currentTimeMillis();
                                            Connection newConnection = new Connection(connection, inOutTrainSection);
                                            createNewConnectionTime += (System.currentTimeMillis() - anotherStartTime);
                                            long startHandlingTime = System.currentTimeMillis();
                                            container.handleConnection(connectionFromStop, inOutTrainSection.getToStop(), newConnection);
                                            nbHandlings += 1;
                                            handlingTime += (System.currentTimeMillis() - startHandlingTime);
                                        }
                                    }
                                }
                            }
                        }
                        connectionIterationTime += (System.currentTimeMillis() - startConnectionIterationTime);
                    }
                }
            }
            if (calculateFromStop.apply(fromStop)) {
                for (TrainSection inOutTrainSection : aTrainSection.getInOutTrainSections()) {
                    Connection newConnection = new Connection(inOutTrainSection);
                    container.handleConnection(fromStop, inOutTrainSection.getToStop(), newConnection);
                }
            }
            if ((ind % 1000) == 0) {
                long newTime = System.currentTimeMillis();
                System.out.println(ind + ";" + (newTime - lastTime) + ";" + maxNumberOfConnections + ";" + Connection.NB_CONNECTIONS + ";" + createNewConnectionTime);
                lastTime = newTime;
            }
            ind += 1;
        }
        System.out.println("sorting time: " + sortingTime);
        System.out.println("kernel time: " + (System.currentTimeMillis() - startKernel));
        System.out.println("connection iteration time: " + connectionIterationTime);
        System.out.println("handling time: " + handlingTime);
        System.out.println("number of handlings: " + nbHandlings);
        System.out.println("init-handling time: " + ConnectionsPerFromToStopContainer.initHandlingTime);
        System.out.println("domination time: " + ConnectionsPerFromToStop.dominationTime);
        System.out.println("remove time: " + ConnectionsPerFromToStop.removeTime);
        System.out.println("add time: " + ConnectionsPerFromToStop.addTime);
        System.out.println("handle new connection time: " + ConnectionsPerFromToStopContainer.handleNewConnectionTime);
        System.out.println("check time: " + ConnectionsPerFromToStop.checkTime);
        System.out.println("get transfer-times time: " + getTransferTimesTime);
        System.out.println("create new connection time: " + createNewConnectionTime);
        return container;
    }

}
