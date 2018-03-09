package main.java.ch.ttools.algorithms.raptor;

import main.java.ch.ttools.datastructures.Train;

import java.util.List;

/**
 * Created by Johannes Lieberherr on 09.03.2018.
 */
public class RaptorRoute {
    final private int id;
    final private List<Train> trains;

    public RaptorRoute(int id, List<Train> trainSections) {
        this.id = id;
        this.trains = trainSections;
    }

    public int getId() {
        return id;
    }

    public List<Train> getTrains() {
        return trains;
    }
}
