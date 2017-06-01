package main.java.ch.ttools.findallconnections;

import com.sun.org.apache.xpath.internal.operations.Bool;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Created by Johannes Lieberherr on 01.06.2017.
 */
public class FindAllConnections {

    public static final int MAX_NB_TRANSFERS = 5;

    public ConnectionsPerFromToStopContainer findAllConnections(List<TrainSection> trainSections, Map<Stop, Boolean> calculateFromStop) {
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
            for (Map.Entry<Stop, ConnectionsPerFromToStop> aEntry: container.connectionsPerFromToStopPerToStop(fromStop).entrySet()) {
                Stop connectionFromStop = aEntry.getKey();
                List<Connection> connections = aEntry.getValue().getConnections();
                if (calculateFromStop.get(connectionFromStop)) {
                    for (Connection connection: connections) {
                        int connectionSize = connection.getTrainSections().size();
                        // TODO: minimal transfer time between StopPoint's or even between TrainSection's
                        if (connection.getTrainSections().get(connectionSize - 1).getArr() < aTrainSection.getDep() &&
                                connection.getNbTransfers() <= MAX_NB_TRANSFERS) {
                            if (connection.getLastTrain() != aTrainSection.getTrain()) {
                                if (connection.getNbTransfers() == MAX_NB_TRANSFERS) continue;
                            }
                            Connection newConnection = new Connection(connection, aTrainSection);
                            container.handleConnection(connectionFromStop, toStop, newConnection);
                        }
                    }
                }
            }
            if (calculateFromStop.get(fromStop)) {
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
}
