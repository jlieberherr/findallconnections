package main.java.ch.ttools.findallconnections;

/**
 * Created by jlie on 01.06.2017.
 */
public class TrainSection {

    final private StopPoint fromStopPoint;
    final private StopPoint toStopPoint;
    final private int dep; //in seconds since midnight
    final private int arr; //in seconds since midnight
    final private Train train;

    public TrainSection(StopPoint fromStop, StopPoint toStop, int dep, int arr, Train train) {
        this.fromStopPoint = fromStop;
        this.toStopPoint = toStop;
        this.dep = dep;
        this.arr = arr;
        this.train = train;
    }

    public StopPoint getFromStopPoint() { return fromStopPoint; }

    public StopPoint getToStopPoint() {
        return toStopPoint;
    }

    public Stop getFromStop() { return fromStopPoint.getStop(); }

    public Stop getToStop() { return fromStopPoint.getStop(); }

    public int getDep() {
        return dep;
    }

    public int getArr() {
        return arr;
    }

    public Train getTrain() {
        return train;
    }
}
