package main.java.ch.ttools.findallconnections;

/**
 * Created by jlie on 01.06.2017.
 */
public class StopPoint {

    final private int id;
    final private String code;
    final private String name;
    final private Stop stop;

    public StopPoint(int id, String code, String name, Stop stop) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.stop = stop;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Stop getStop() {
        return stop;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        StopPoint stopPoint = (StopPoint) o;

        return id == stopPoint.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
