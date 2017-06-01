package main.java.ch.ttools.findallconnections;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by Johannes Lieberherr on 01.06.2017.
 */
public class TrialAndError {

    public static void main(String[] args) {
        Map<Stop, Map<Stop, ConnectionsPerFromToStop>> container;
        container = new HashMap<>();
        Stop aStop = new Stop(1, "1", "1");
        Map<Stop, ConnectionsPerFromToStop> cons = container.get(aStop);
        if (cons == null) {
            System.out.println("leer");
        }
    }
}
