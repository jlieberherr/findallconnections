package ch.ttools.datastructures;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jlie on 01.06.2017.
 */
public class Train {

    final private int id;
    final private String name;
    final private List<TrainSection> trainSections;

    public Train(int id, String name, List<TrainSection> trainSections) {
        this.id = id;

        this.name = name;
        this.trainSections = trainSections;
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

    public List<Integer> getIdList() {
        List<Integer> idList = new ArrayList<>();
        idList.add(this.trainSections.get(0).getFromStopPoint().getId());
        for (TrainSection aTrainSection: this.trainSections) {
            idList.add(aTrainSection.getToStopPoint().getId());
        }
        return idList;
    }
}
