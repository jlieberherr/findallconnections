package main.java.ch.ttools.algorithms.findallconnections;

import main.java.ch.ttools.datastructures.Connection;
import main.java.ch.ttools.datastructures.Stop;

import java.util.*;

/**
 * Created by jlie on 01.06.2017.
 */
public class ConnectionsPerFromToStopContainer {

    public static long initHandlingTime = 0;
    public static long handleNewConnectionTime = 0;

    // first dimension: key: toStop (!!!), value: Map
    // second dimension: key: fromStop, value: connections per (fromStop, toStop)
    private final Map<Stop, Map<Stop, ConnectionsPerFromToStop>> container;

    public ConnectionsPerFromToStopContainer() {
        this.container = new HashMap<>();
    }

    public void handleConnection(Stop fromStop, Stop toStop, Connection connection) {
        long startInitHandlingTime = System.currentTimeMillis();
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
        initHandlingTime += (System.currentTimeMillis() - startInitHandlingTime);
        long startHandleNewConnectionTime = System.currentTimeMillis();
        connectionsPerFromToStop.handleNewConnections(connection);
        handleNewConnectionTime += System.currentTimeMillis() - startHandleNewConnectionTime;
    }

    public Map<Stop, ConnectionsPerFromToStop> connectionsPerFromToStopPerToStop(Stop toStop) {
        return container.get(toStop);
    }

    public List<Connection> getAllConnections() {
        List<Connection> res = new ArrayList<>();
        for (Stop toStop : this.container.keySet()) {
            for (Stop fromStop : this.container.get(toStop).keySet()) {
                res.addAll(this.container.get(toStop).get(fromStop).getConnections());
            }
        }
        return res;
    }

    public TreeSet<Connection> getAllConnections(Stop fromStop, Stop toStop) {
        return this.container.get(toStop).get(fromStop).getConnections();
    }
}
