package main.java.ch.ttools.findallconnections;

import javafx.util.Pair;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Created by jlie on 01.06.2017.
 */
public class FindAllConnections {

    public ConnectionsPerFromToStopContainer findAllConnections(List<TrainSection> trainSections, Function<Stop, Boolean> calculateFromStop) {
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
        long lastTime = System.currentTimeMillis();
        for (TrainSection aTrainSection: trainSections) {
            Stop fromStop = aTrainSection.getFromStopPoint().getStop();
            Stop toStop = aTrainSection.getToStopPoint().getStop();
            Map<Stop, ConnectionsPerFromToStop> connectionsPerFromToStopPerToStop = container.connectionsPerFromToStopPerToStop(fromStop);
            if (connectionsPerFromToStopPerToStop != null) {
                for (Map.Entry<Stop, ConnectionsPerFromToStop> aEntry: connectionsPerFromToStopPerToStop.entrySet()) {
                    Stop connectionFromStop = aEntry.getKey();
                    List<Connection> connections = aEntry.getValue().getConnections();
                    if (calculateFromStop.apply(connectionFromStop)) {
                        for (Connection connection: connections) {
                            int connectionSize = connection.getTrainSections().size();
                            // TODO: minimal transfer time between StopPoint's or even between TrainSection's
                            if (connection.getTrainSections().get(connectionSize - 1).getArr() < aTrainSection.getDep() &&
                                    connection.getNbTransfers() <= Parameters.MAX_NB_TRANSFERS) {
                                if (connection.getLastTrain() != aTrainSection.getTrain()) {
                                    if (connection.getNbTransfers() == Parameters.MAX_NB_TRANSFERS) continue;
                                }
                                Connection newConnection = new Connection(connection, aTrainSection);
                                container.handleConnection(connectionFromStop, toStop, newConnection);
                            }
                        }
                    }
                }
            }
            if (calculateFromStop.apply(fromStop)) {
                Connection newConnection = new Connection(aTrainSection);
                container.handleConnection(fromStop, toStop, newConnection);
            }
            if ((ind % 1000) == 0) {
                long newTime = System.currentTimeMillis();
                System.out.println(ind + ";" + (newTime - lastTime));
                lastTime = newTime;
            }
            ind += 1;
        }
        return container;
    }

    public static void main(String[] args) {
        String pathStops = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HS.att";
        String pathStopPoints = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HSB.att";
        String pathTrainSections = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_FPFE.att";
        Map<Integer, Stop> stopsPerId = StaticMethods.readStopsFromVisumAttributeFile(pathStops);
        Map<Integer, StopPoint> stopPointsPerId = StaticMethods.readStopPointsFromVisumAttributeFile(stopsPerId, pathStopPoints);
        List<TrainSection> trainSections = StaticMethods.readTrainSectionsFromVisumAttributeFile(pathTrainSections, stopsPerId, stopPointsPerId);
        System.out.println(trainSections.size());
        Function<Stop, Boolean> calculateFromStop = new Function<Stop, Boolean>() {
            @Override
            public Boolean apply(Stop stop) {
                if (stop.getId() == 1311) return true;
                else return false;
            }
        };
        long startTime = System.currentTimeMillis();
        FindAllConnections findAllConnections = new FindAllConnections();
        ConnectionsPerFromToStopContainer container = findAllConnections.findAllConnections(trainSections, calculateFromStop);
        System.out.println("finished. time: " + (System.currentTimeMillis() - startTime));
        System.out.println(container.getAllConnections().size());
        Stop fromStop = new Stop(1311, "", "");
        Stop toStop = new Stop(803, "", "");
        StaticMethods.writeConnectionsToCSV(container.getAllConnections(), "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_all_connections.csv");
    }

}
