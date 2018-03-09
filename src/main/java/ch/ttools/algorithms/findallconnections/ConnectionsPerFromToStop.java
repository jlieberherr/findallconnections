package main.java.ch.ttools.algorithms.findallconnections;

import main.java.ch.ttools.datastructures.Connection;
import main.java.ch.ttools.datastructures.Stop;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

/**
 * Created by jlie on 01.06.2017.
 */
public class ConnectionsPerFromToStop {

    public static long dominationTime = 0;
    public static long removeTime = 0;
    public static long addTime = 0;
    public static long checkTime = 0;

    final private Stop fromStop;
    final private Stop toStop;
    final private TreeSet<Connection> connections;
    private int minJourneyTime;
    private double minGeneralisedJourneyTime;
    private int minNbTransfers;
    private int minGeneralizedTranferTime;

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
        long startCheckTime = System.currentTimeMillis();
        if (!connections.isEmpty()) {
            if (connection.getJourneyTime() <= minGeneralisedJourneyTime &&
                    connection.getNbTransfers() <= minGeneralizedTranferTime) {
                checkTime += System.currentTimeMillis() - startCheckTime;
                long startDominationTime = System.currentTimeMillis();
                List<Connection> existingConnectionsToRemove = new ArrayList<>();
                for (Connection existingConnection : connections) {
                    if (existingConnection.dominates(connection)) return false;
                    if (connection.dominates(existingConnection)) {
                        existingConnectionsToRemove.add(existingConnection);
                    }
                }
                dominationTime += (System.currentTimeMillis() - startDominationTime);

                long startRemoveTime = System.currentTimeMillis();
                for (Connection existingConnection : existingConnectionsToRemove) {
                    connections.remove(existingConnection);
                }
                removeTime += (System.currentTimeMillis() - startRemoveTime);
                addNewConnection(connection);
                return true;
            } else {
                if (Parameters.DO_NOT_DOMINATE_DIRECT_CONNECTIONS) {
                    if (connection.getNbTransfers() == 0) {
                        checkTime += System.currentTimeMillis() - startCheckTime;
                        addNewConnection(connection);
                        return true;
                    } else {
                        checkTime += System.currentTimeMillis() - startCheckTime;
                        return false;
                    }
                } else return false;
            }
        } else {
            checkTime += System.currentTimeMillis() - startCheckTime;
            addNewConnection(connection);
            return true;
        }
    }

    private void addNewConnection(Connection newConnection) {
        long startAddTime = System.currentTimeMillis();
        connections.add(newConnection);
        if (newConnection.getJourneyTime() < minJourneyTime) {
            minJourneyTime = newConnection.getJourneyTime();
            minGeneralisedJourneyTime = Parameters.FACTOR_JOURNEYTIME * minJourneyTime + Parameters.CONST_JOURNEYTIME;
        }
        if (newConnection.getNbTransfers() < minNbTransfers) {
            minNbTransfers = newConnection.getNbTransfers();
            minGeneralizedTranferTime = Parameters.DIFF_NB_TRANSFERS + minNbTransfers;
        }
        addTime += (System.currentTimeMillis() - startAddTime);
    }
}
