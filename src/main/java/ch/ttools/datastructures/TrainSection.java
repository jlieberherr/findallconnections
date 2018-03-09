package main.java.ch.ttools.datastructures;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jlie on 01.06.2017.
 */
public class TrainSection {

    final private StopPoint fromStopPoint;
    final private StopPoint toStopPoint;
    final private int dep; //in seconds since midnight
    final private int arr; //in seconds since midnight
    final private Train train;
    final private List<TrainSection> inOutTrainSections;

    public TrainSection(StopPoint fromStop, StopPoint toStop, int dep, int arr, Train train) {
        this.fromStopPoint = fromStop;
        this.toStopPoint = toStop;
        this.dep = dep;
        this.arr = arr;
        this.train = train;
        this.inOutTrainSections = new ArrayList<>();

    }

    public StopPoint getFromStopPoint() {
        return fromStopPoint;
    }

    public StopPoint getToStopPoint() {
        return toStopPoint;
    }

    public Stop getFromStop() {
        return fromStopPoint.getStop();
    }

    public Stop getToStop() {
        return toStopPoint.getStop();
    }

    public int getDep() {
        return dep;
    }

    public int getArr() {
        return arr;
    }

    public Train getTrain() {
        return train;
    }

    public List<TrainSection> getInOutTrainSections() {
        return inOutTrainSections;
    }

    public void addInOutTrainSection(TrainSection trainSection) {
        inOutTrainSections.add(trainSection);
    }
}
