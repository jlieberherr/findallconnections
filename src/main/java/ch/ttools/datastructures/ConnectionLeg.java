package main.java.ch.ttools.datastructures;

import main.java.ch.ttools.algorithms.findallconnections.Parameters;
import main.java.ch.ttools.utils.StaticMethods;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jlie on 02.06.2017.
 */
public class ConnectionLeg {
    private final Connection connection;
    private final int legIndex;
    private final TrainSection trainSection;

    public ConnectionLeg(Connection connection, int legIndex, TrainSection trainSection) {
        this.connection = connection;
        this.legIndex = legIndex;
        this.trainSection = trainSection;
    }

    public static String getHeaderString() {
        List<String> attributeList = new ArrayList<>();
        attributeList.add("fromStopId");
        attributeList.add("fromStopCode");
        attributeList.add("fromStopName");
        attributeList.add("toStopId");
        attributeList.add("toStopCode");
        attributeList.add("toStopName");
        attributeList.add("connectionIndex");
        attributeList.add("nbTransfers");
        attributeList.add("journeyTime");
        attributeList.add("startTime");
        attributeList.add("endTime");
        attributeList.add("legIndex");
        attributeList.add("trainId");
        attributeList.add("trainName");
        attributeList.add("nbTrainSectionsInLeg");
        attributeList.add("fromStopPointId");
        attributeList.add("fromStopPointCode");
        attributeList.add("fromStopPointName");
        attributeList.add("toStopPointId");
        attributeList.add("toStopPointCode");
        attributeList.add("toStopPointName");
        attributeList.add("dep");
        attributeList.add("arr");
        attributeList.add("depInSeconds");
        attributeList.add("arrInSeconds");
        return String.join(Parameters.OUT_DELIMITER, attributeList);
    }

    public StopPoint getFromStopPoint() {
        return trainSection.getFromStopPoint();
    }

    public StopPoint getToStopPoint() {
        return trainSection.getToStopPoint();
    }

    public int getDep() {
        return trainSection.getDep();
    }

    public int getArr() {
        return trainSection.getArr();
    }

    public Connection getConnection() {
        return connection;
    }

    public int getLegIndex() {
        return legIndex;
    }

    // TODO
    public int getNbTrainSectionsInLeg() {
        return 1;
    }

    public Train getTrain() {
        return trainSection.getTrain();
    }

    public List<String> getAttributeList(int connectionIndex) {
        List<String> outList = new ArrayList<>();
        outList.addAll(connection.getFromStop().getAttributesAsStringList());
        outList.addAll(connection.getToStop().getAttributesAsStringList());
        outList.add(String.valueOf(connectionIndex));
        outList.add(String.valueOf(connection.getNbTransfers()));
        outList.add(StaticMethods.secondsToHHMMSS(connection.getJourneyTime()));
        outList.add(StaticMethods.secondsToHHMMSS(connection.getDep()));
        outList.add(StaticMethods.secondsToHHMMSS(connection.getArr()));
        outList.add(String.valueOf(legIndex));
        outList.add(String.valueOf(getTrain().getId()));
        outList.add(getTrain().getName());
        outList.add(String.valueOf(getNbTrainSectionsInLeg()));
        outList.addAll(getFromStopPoint().getAttributesAsStringList());
        outList.addAll(getToStopPoint().getAttributesAsStringList());
        outList.add(StaticMethods.secondsToHHMMSS(getDep()));
        outList.add(StaticMethods.secondsToHHMMSS(getArr()));
        outList.add(String.valueOf(getDep()));
        outList.add(String.valueOf(getArr()));
        return outList;
    }
}
