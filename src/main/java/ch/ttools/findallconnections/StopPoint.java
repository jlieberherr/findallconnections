package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jlie on 01.06.2017.
 */
public class StopPoint extends AbstractStop {

    final private Stop stop;

    public StopPoint(int id, String code, String name, Stop stop) {
        super(id, code, name);
        this.stop = stop;
    }

    public Stop getStop() {
        return stop;
    }
}
