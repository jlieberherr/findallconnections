package main.java.ch.ttools.datastructures;

import main.java.ch.ttools.algorithms.findallconnections.Parameters;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Created by jlie on 01.06.2017.
 */
public class Connection {
    final private Stop fromStop;
    final private Connection beforeConnection;
    final private TrainSection lastTrainSection;
    final private int dep;
    final private int nbTransfers;

    public Connection(TrainSection trainSection) {
        this.fromStop = trainSection.getFromStopPoint().getStop();
        this.beforeConnection = null;
        this.lastTrainSection = trainSection;
        this.dep = trainSection.getDep();
        this.nbTransfers = 0;
    }

    /**
     * Important: there is no check if otherConnection and trainSection are consistent.
     * This has to be checked before the execution of this constructor!!!
     *
     * @param otherConnection the Connection before
     * @param trainSection    the TrainSection to be added
     */
    public Connection(Connection otherConnection, TrainSection trainSection) {
        this.fromStop = otherConnection.getFromStop();
        this.beforeConnection = otherConnection;
        this.lastTrainSection = trainSection;
        this.dep = otherConnection.getDep();
        this.nbTransfers = otherConnection.getNbTransfers() + 1;
    }

    public static Comparator<Connection> getConnectionComparator() {
        return new Comparator<Connection>() {
            @Override
            public int compare(Connection o1, Connection o2) {
                if (Integer.compare(o1.getFromStop().getId(), o2.getFromStop().getId()) != 0)
                    return Integer.compare(o1.getFromStop().getId(), o2.getFromStop().getId());
                if (Integer.compare(o1.getToStop().getId(), o2.getToStop().getId()) != 0)
                    return Integer.compare(o1.getToStop().getId(), o2.getToStop().getId());
                if (Integer.compare(o1.getDep(), o2.getDep()) != 0) return Integer.compare(o1.getDep(), o2.getDep());
                return Integer.compare(o1.getArr(), o2.getArr());
            }
        };
    }

    public boolean dominates(Connection otherConnection) {
        if (otherConnection.getNbTransfers() == 0 && Parameters.DO_NOT_DOMINATE_DIRECT_CONNECTIONS) return false;
        if (dep < otherConnection.getDep()) return false;
        if (lastTrainSection.getArr() > otherConnection.getArr()) return false;
        if (getNbTransfers() > otherConnection.getNbTransfers()) return false;
        if (getJourneyTime() > otherConnection.getJourneyTime()) return false;

        if (getNbTransfers() < otherConnection.getNbTransfers()) return true;
        if (getJourneyTime() < otherConnection.getJourneyTime()) return true;
        if (dep > otherConnection.dep) return true;
        if (lastTrainSection.getArr() < otherConnection.lastTrainSection.getArr()) return true;
        return false;
    }

    public Stop getFromStop() {
        return fromStop;
    }

    public Stop getToStop() {
        return lastTrainSection.getToStop();
    }

    public StopPoint getToStopPoint() {
        return lastTrainSection.getToStopPoint();
    }

    public int getJourneyTime() {
        return lastTrainSection.getArr() - dep;
    }

    public int getNbTransfers() {
        return nbTransfers;
    }

    public Train getLastTrain() {
        return lastTrainSection.getTrain();
    }

    public int getDep() {
        return dep;
    }

    public int getArr() {
        return lastTrainSection.getArr();
    }

    public List<ConnectionLeg> getLegs() {
        List<ConnectionLeg> legs = new ArrayList<>();
        ConnectionLeg actConnLeg = new ConnectionLeg(this, nbTransfers, lastTrainSection);
        legs.add(actConnLeg);
        if (beforeConnection != null) beforeConnection.addConnLeg(legs);
        return legs;
    }

    private void addConnLeg(List<ConnectionLeg> legs) {
        ConnectionLeg conLeg = legs.get(0);
        ConnectionLeg newConLeg = new ConnectionLeg(conLeg.getConnection(), conLeg.getLegIndex() - 1, lastTrainSection);
        legs.add(0, newConLeg);
        if (beforeConnection != null) beforeConnection.addConnLeg(legs);
    }

    public List<List<String>> getAttributesAsStringList(int connectionIndex) {
        List<List<String>> attributeListList = new ArrayList<>();
        List<ConnectionLeg> legs = this.getLegs();
        for (ConnectionLeg aLeg : legs) {
            attributeListList.add(aLeg.getAttributeList(connectionIndex));
        }
        return attributeListList;
    }

    public List<String> getStringPerLegList(int connectionIndex) {
        List<String> stringList = new ArrayList<>();
        List<List<String>> attributeListList = getAttributesAsStringList(connectionIndex);
        for (List<String> legStringList : attributeListList) {
            stringList.add(String.join(Parameters.OUT_DELIMITER, legStringList));
        }
        return stringList;
    }

    public String toString(int connectionIndex) {
        return String.join("\n", getStringPerLegList(connectionIndex));
    }

    @Override
    public String toString() {
        return toString(0);
    }
}
