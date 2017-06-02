package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Created by jlie on 01.06.2017.
 */
public class Connection {
    final private Stop fromStop;
    final private Stop toStop;
    final private List<TrainSection> trainSections;
    final private int journeyTime;
    final private int nbTransfers;
//    final private Train lastTrain;

    public Connection(TrainSection trainSection) {
        this.fromStop = trainSection.getFromStopPoint().getStop();
        this.toStop = trainSection.getToStopPoint().getStop();
        this.trainSections = new ArrayList<>();
        this.trainSections.add(trainSection);
        this.journeyTime = trainSection.getArr() - trainSection.getDep();
        this.nbTransfers = 0;
    }

    /**
     * Important: there is no check if otherConnection and trainSection are consistent.
     * This has to be checked before the execution of this constructor!!!
     * @param otherConnection the Connection before
     * @param trainSection the TrainSection to be added
     */
    public Connection(Connection otherConnection, TrainSection trainSection) {
        this.fromStop = otherConnection.getFromStop();
        this.toStop = trainSection.getToStopPoint().getStop();
        this.trainSections = new ArrayList<>(otherConnection.getTrainSections());
        this.trainSections.add(trainSection);
        this.journeyTime = trainSection.getArr() - otherConnection.getTrainSections().get(0).getDep();
        if (trainSection.getTrain().equals(otherConnection.getLastTrain())) {
            this.nbTransfers = otherConnection.getNbTransfers();
        } else {
            this.nbTransfers = otherConnection.getNbTransfers() + 1;
        }
    }

    public boolean dominates(Connection otherConnection) {
        if (otherConnection.getNbTransfers() == 0 && Parameters.DO_NOT_DOMINATE_DIRECT_CONNECTIONS) return false;
        if (trainSections.get(0).getDep() < otherConnection.getTrainSections().get(0).getDep()) return false;
        int sizeOfThis = trainSections.size();
        int sizeOfOther = otherConnection.getTrainSections().size();
        if (trainSections.get(sizeOfThis - 1).getArr() > otherConnection.getTrainSections().get(sizeOfOther - 1).getArr()) return false;
        if (nbTransfers > otherConnection.getNbTransfers()) return false;
        if (journeyTime > otherConnection.getJourneyTime()) return false;

        if (nbTransfers < otherConnection.getNbTransfers()) return true;
//        if (journeyTime < otherConnection.getJourneyTime()) return true;
        if (trainSections.get(0).getDep() > otherConnection.getTrainSections().get(0).getDep()) return true;
//        if (trainSections.get(sizeOfThis - 1).getArr() < otherConnection.getTrainSections().get(sizeOfOther - 1).getArr()) return true;
        return false;
    }

    public Stop getFromStop() {
        return fromStop;
    }

    public Stop getToStop() { return toStop; }

    public StopPoint getFromStopPoint() { return trainSections.get(0).getFromStopPoint(); }

    public StopPoint getToStopPoint() { return trainSections.get(trainSections.size() - 1).getToStopPoint() ;}

    public int getJourneyTime() {
        return journeyTime;
    }

    public int getNbTransfers() {
        return nbTransfers;
    }

    public List<TrainSection> getTrainSections() {
        return this.trainSections;
    }

    public Train getLastTrain() {
        return trainSections.get(trainSections.size() - 1).getTrain();
    }

    public int getDep() {
        return trainSections.get(0).getDep();
    }

    public int getArr() {
        return trainSections.get(trainSections.size() - 1).getArr();
    }

    public List<ConnectionLeg> getLegs() {
        List<ConnectionLeg> legs = new ArrayList<>();
        int legIndex = 0;
        Train oldTrain = null;
        List<TrainSection> actTrainSections = new ArrayList<>();
        for (TrainSection aTrainSection: trainSections) {
            if (!aTrainSection.getTrain().equals(oldTrain) && oldTrain != null) {
                legs.add(new ConnectionLeg(this, legIndex, actTrainSections));
                actTrainSections = new ArrayList<>();
                legIndex += 1;
            }
            actTrainSections.add(aTrainSection);
            oldTrain = aTrainSection.getTrain();
        }
        legs.add(new ConnectionLeg(this, legIndex, actTrainSections));
        return legs;
    }

    public List<List<String>> getAttributesAsStringList(int connectionIndex) {
        List<List<String>> attributeListList = new ArrayList<>();
        List<ConnectionLeg> legs = this.getLegs();
        for (ConnectionLeg aLeg: legs) {
            attributeListList.add(aLeg.getAttributeList(connectionIndex));
        }
        return attributeListList;
    }

    public List<String> getStringPerLegList(int connectionIndex) {
        List<String> stringList = new ArrayList<>();
        List<List<String>> attributeListList = getAttributesAsStringList(connectionIndex);
        for (List<String> legStringList: attributeListList) {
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

    public static Comparator<Connection> getConnectionComparator() {
        return new Comparator<Connection>() {
            @Override
            public int compare(Connection o1, Connection o2) {
                if (Integer.compare(o1.getFromStop().getId(), o2.getFromStop().getId()) != 0) return Integer.compare(o1.getFromStop().getId(), o2.getFromStop().getId());
                if (Integer.compare(o1.getToStop().getId(), o2.getToStop().getId()) != 0) return Integer.compare(o1.getToStop().getId(), o2.getToStop().getId());
                if (Integer.compare(o1.getDep(), o2.getDep()) != 0) return Integer.compare(o1.getDep(), o2.getDep());
                return Integer.compare(o1.getArr(), o2.getArr());
            }
        };
    }
}
