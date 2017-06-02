package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jlie on 02.06.2017.
 */
public abstract class AbstractStop {

    final private int id;
    final private String code;
    final private String name;

    public AbstractStop(int id, String code, String name) {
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

        AbstractStop abstractStop = (AbstractStop) o;

        return id == abstractStop.id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    public List<String> getAttributesAsStringList() {
        List<String> attributeList = new ArrayList<>();
        attributeList.add(String.valueOf(this.id));
        attributeList.add(this.code);
        attributeList.add(this.name);
        return attributeList;
    }
}
