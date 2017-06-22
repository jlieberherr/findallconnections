package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

/**
 * Created by jlie on 01.06.2017.
 */
public class ConnectionsPerFromToStop {

    public static long dominationTime = 0;
    final private Stop fromStop;
    final private Stop toStop;
    final private TreeSet<Connection> connections;
    private int minJourneyTime;
    private int minNbTransfers;

    public ConnectionsPerFromToStop(Stop fromStop, Stop toStop) {
        this.fromStop = fromStop;
        this.toStop = toStop;
        this.connections = new TreeSet<>(new Comparator<Connection>() {
            @Override
            public int compare(Connection o1, Connection o2) {
                int arrCompare = Integer.compare(o1.getArr(), o2.getArr());
                if (arrCompare != 0) return -arrCompare;
                int depCompare = Integer.compare(o1.getDep(), o2.getDep());
                if (depCompare != 0) return -depCompare;
                return Integer.compare(o1.hashCode(), o2.hashCode());
            }
        });
        minJourneyTime = Integer.MAX_VALUE;
        minNbTransfers = Integer.MAX_VALUE;
    }

    public Stop getFromStop() {
        return fromStop;
    }

    public Stop getToStop() {
        return toStop;
    }

    public TreeSet<Connection> getConnections() {
        return connections;
    }

    public int getMinJourneyTime() {
        return minJourneyTime;
    }

    public int getMinNbTransfers() {
        return minNbTransfers;
    }

    public boolean handleNewConnections(Connection connection) {
        if (!connections.isEmpty()) {
            if (connection.getJourneyTime() <= Parameters.FACTOR_JOURNEYTIME * minJourneyTime + Parameters.CONST_JOURNEYTIME &&
                    connection.getNbTransfers() <= Parameters.DIFF_NB_TRANSFERS + minNbTransfers) {
                List<Connection> existingConnectionsToRemove = new ArrayList<>();
                for (Connection existingConnection: connections) {
                    long startDominationTime = System.currentTimeMillis();
                    if (existingConnection.dominates(connection)) return false;
                    if (connection.dominates(existingConnection)) {
                        existingConnectionsToRemove.add(existingConnection);
                    }
                    dominationTime += (System.currentTimeMillis() - startDominationTime);
                }
                for (Connection existingConnection: existingConnectionsToRemove) {
                    connections.remove(existingConnection);
                }
                addNewConnection(connection);
                return true;
            } else {
                if (Parameters.DO_NOT_DOMINATE_DIRECT_CONNECTIONS) {
                    if (connection.getNbTransfers() == 0) {
                        addNewConnection(connection);
                        return true;
                    } else return false;
                } else return false;
            }
        } else {
            addNewConnection(connection);
            return true;
        }
    }

    private void addNewConnection(Connection newConnection) {
        connections.add(newConnection);
        if (newConnection.getJourneyTime() < minJourneyTime) minJourneyTime = newConnection.getJourneyTime();
        if (newConnection.getNbTransfers() < minNbTransfers) minNbTransfers = newConnection.getNbTransfers();
    }
}
