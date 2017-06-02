package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jlie on 01.06.2017.
 */
public class Train {

    final private int id;
    final private String name;
    final private List<TrainSection> trainSections;

    public Train(int id, String name) {
        this.id = id;

        this.name = name;
        this.trainSections = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<TrainSection> getTrainSections() {
        return trainSections;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Train train = (Train) o;

        return id == train.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
