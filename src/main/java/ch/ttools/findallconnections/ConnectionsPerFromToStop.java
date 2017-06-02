package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jlie on 01.06.2017.
 */
public class ConnectionsPerFromToStop {

    final private Stop fromStop;
    final private Stop toStop;
    final private List<Connection> connections;
    private int minJourneyTime;
    private int minNbTransfers;

    public ConnectionsPerFromToStop(Stop fromStop, Stop toStop) {
        this.fromStop = fromStop;
        this.toStop = toStop;
        this.connections = new ArrayList<>();
    }

    public Stop getFromStop() {
        return fromStop;
    }

    public Stop getToStop() {
        return toStop;
    }

    public List<Connection> getConnections() {
        return connections;
    }

    public int getMinJourneyTime() {
        return minJourneyTime;
    }

    public int getMinNbTransfers() {
        return minNbTransfers;
    }

    public boolean handleNewConnections(Connection connection) {
        if (!this.connections.isEmpty() && connection.getNbTransfers() > 0) {
            if (connection.getJourneyTime() <= Parameters.FACTOR_JOURNEYTIME * this.minJourneyTime + Parameters.CONST_JOURNEYTIME &&
                    connection.getNbTransfers() <= Parameters.DIFF_NB_TRANSFERS + this.minNbTransfers) {
                List<Connection> existingConnectionsToRemove = new ArrayList<>();
                for (Connection existingConnection: this.connections) {
                    if (existingConnection.dominates(connection)) {
                        return false;
                    }
                    if (connection.dominates(existingConnection)) {
                        existingConnectionsToRemove.add(existingConnection);
                    }
                }
                this.connections.add(connection);
                for (Connection existingConnection: existingConnectionsToRemove) {
                    this.connections.remove(existingConnection);
                }
                if (connection.getJourneyTime() < this.minJourneyTime) {
                    this.minJourneyTime = connection.getJourneyTime();
                }
                if (connection.getNbTransfers() < this.minNbTransfers) {
                    this.minNbTransfers = connection.getNbTransfers();
                }
                return true;
            } else {
                return false;
            }
        } else {
            this.connections.add(connection);
            this.minJourneyTime = connection.getJourneyTime();
            this.minNbTransfers = connection.getNbTransfers();
            return true;
        }
    }
}
