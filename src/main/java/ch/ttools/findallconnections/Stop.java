package main.java.ch.ttools.findallconnections;

/**
 * Created by jlie on 01.06.2017.
 */
public class Stop {

    final private int id;
    final private String code;
    final private String name;

    public Stop(int id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Stop stop = (Stop) o;

        return id == stop.id;
    }

    @Override
    public int hashCode() {
        return id;
    }
}
