package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by jlie on 01.06.2017.
 */
public class ConnectionsPerFromToStopContainer {

    // first dimension: key: toStop (!!!), value: Map
    // second dimension: key: fromStop, value: connections per (fromStop, toStop)
    private final Map<Stop, Map<Stop, ConnectionsPerFromToStop>> container;

    public ConnectionsPerFromToStopContainer() {
        this.container = new HashMap<>();
    }

    public void handleConnection(Stop fromStop, Stop toStop, Connection connection) {
        ConnectionsPerFromToStop connectionsPerFromToStop;
        Map<Stop, ConnectionsPerFromToStop> connectionsPerToStop = this.container.get(toStop);
        if (connectionsPerToStop == null) {
            connectionsPerToStop = new HashMap<>();
            connectionsPerFromToStop = new ConnectionsPerFromToStop(fromStop, toStop);
            connectionsPerToStop.put(fromStop, connectionsPerFromToStop);
            this.container.put(toStop, connectionsPerToStop);
        } else {
            connectionsPerFromToStop = connectionsPerToStop.get(fromStop);
            if (connectionsPerFromToStop == null) {
                connectionsPerFromToStop = new ConnectionsPerFromToStop(fromStop, toStop);
                connectionsPerToStop.put(fromStop, connectionsPerFromToStop);
            }
        }
        connectionsPerFromToStop.handleNewConnections(connection);
    }

    public Map<Stop, ConnectionsPerFromToStop> connectionsPerFromToStopPerToStop(Stop toStop) {
        return container.get(toStop);
    }

    public List<Connection> getAllConnections() {
        List<Connection> res = new ArrayList<>();
        for (Stop toStop: this.container.keySet()) {
            for (Stop fromStop: this.container.get(toStop).keySet()) {
                res.addAll(this.container.get(toStop).get(fromStop).getConnections());
            }
        }
        return res;
    }

    public List<Connection> getAllConnections(Stop fromStop, Stop toStop) {
        return this.container.get(toStop).get(fromStop).getConnections();
    }
}
