package main.java.ch.ttools.findallconnections;

import javafx.util.Pair;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;

/**
 * Created by jlie on 01.06.2017.
 */
public class FindAllConnections {

    public ConnectionsPerFromToStopContainer findAllConnections(List<TrainSection> trainSections, Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimePerFromToStopPointPair, Function<Stop, Boolean> calculateFromStop) {
        trainSections.sort(new Comparator<TrainSection>() {
            @Override
            public int compare(TrainSection trainsSection1, TrainSection trainSection2) {
                int sign = Integer.compare(trainsSection1.getDep(), trainSection2.getDep());
                if (sign != 0) return sign;
                else return Integer.compare(trainsSection1.getArr(), trainSection2.getArr());
            }
        });
        ConnectionsPerFromToStopContainer container = new ConnectionsPerFromToStopContainer();
        int ind = 0;
        int maxNumberOfConnections = 0;
        long lastTime = System.currentTimeMillis();
        for (TrainSection aTrainSection: trainSections) {
            Stop fromStop = aTrainSection.getFromStopPoint().getStop();
            Map<Stop, ConnectionsPerFromToStop> connectionsPerFromToStopPerToStop = container.connectionsPerFromToStopPerToStop(fromStop);
            if (connectionsPerFromToStopPerToStop != null) {
                StopPoint fromStopPoint = aTrainSection.getFromStopPoint();
                for (Map.Entry<Stop, ConnectionsPerFromToStop> aEntry: connectionsPerFromToStopPerToStop.entrySet()) {
                    Stop connectionFromStop = aEntry.getKey();
                    TreeSet<Connection> connections = aEntry.getValue().getConnections();
                    if (calculateFromStop.apply(connectionFromStop)) {
                        for (Connection connection: connections) {
                            if (aTrainSection.getDep() >= connection.getArr() + Parameters.MAX_WAITING_TIME) break;
                            maxNumberOfConnections = connections.size() > maxNumberOfConnections ? connections.size() : maxNumberOfConnections;
                            if (!connection.getLastTrain().equals(aTrainSection.getTrain())) {
                                if (connection.getNbTransfers() == Parameters.MAX_NB_TRANSFERS) continue;
                                StopPoint connectionToStopPoint = connection.getToStopPoint();
                                Integer minimalTransferTime = minimalTransferTimePerFromToStopPointPair.get(
                                        new Pair<>(connectionToStopPoint, fromStopPoint));
                                if (minimalTransferTime != null) {
                                    if (connection.getArr() + minimalTransferTime <= aTrainSection.getDep()) {
                                        for (TrainSection inOutTrainSection: aTrainSection.getInOutTrainSections()) {
                                            Connection newConnection = new Connection(connection, inOutTrainSection);
                                            container.handleConnection(connectionFromStop, inOutTrainSection.getToStop(), newConnection);
                                    }
                                }
                                }
                            }


                        }
                    }
                }
            }
            if (calculateFromStop.apply(fromStop)) {
                for (TrainSection inOutTrainSection: aTrainSection.getInOutTrainSections()) {
                    Connection newConnection = new Connection(inOutTrainSection);
                    container.handleConnection(fromStop, inOutTrainSection.getToStop(), newConnection);
                }
            }
            if ((ind % 1000) == 0) {
                long newTime = System.currentTimeMillis();
                System.out.println(ind + ";" + (newTime - lastTime) + ";" + maxNumberOfConnections);
                lastTime = newTime;
            }
            ind += 1;
        }
        return container;
    }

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
//                return true;
            }
        };
        int nbFromStopsToCalculate = 0;
        for (Stop stop: stopPerId.values()) {
            if (calculateFromStop.apply(stop)) nbFromStopsToCalculate += 1;
        }
        System.out.println("number of from-Stop's to calculate: " + nbFromStopsToCalculate);
        long startTime = System.currentTimeMillis();
        FindAllConnections findAllConnections = new FindAllConnections();
        ConnectionsPerFromToStopContainer container = findAllConnections.findAllConnections(inOutTrainSections, minimalTransferTimePerFromToStopPointPair, calculateFromStop);
        System.out.println("finished. time: " + (System.currentTimeMillis() - startTime));
        System.out.println(container.getAllConnections().size());
//        Stop fromStop = new Stop(1311, "", "");
//        Stop toStop = new Stop(2670, "", "");
        StaticMethods.writeConnectionsToCSV(container.getAllConnections(), "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_all_connections.csv");
    }

}
