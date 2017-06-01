package main.java.ch.ttools.findallconnections;

import java.util.ArrayList;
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
    final private Train lastTrain;

    public Connection(TrainSection trainSection) {
        this.fromStop = trainSection.getFromStopPoint().getStop();
        this.toStop = trainSection.getToStopPoint().getStop();
        this.trainSections = new ArrayList<>();
        this.trainSections.add(trainSection);
        this.journeyTime = trainSection.getArr() - trainSection.getDep();
        this.nbTransfers = 0;
        this.lastTrain = trainSection.getTrain();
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
        this.lastTrain = otherConnection.getLastTrain();
    }

    public boolean dominates(Connection otherConnections) {
        if (this.trainSections.get(0).getDep() < otherConnections.getTrainSections().get(0).getDep()) return false;
        int sizeOfThis = this.trainSections.size();
        int sizeOfOther = otherConnections.getTrainSections().size();
        if (this.trainSections.get(sizeOfThis - 1).getArr() > otherConnections.getTrainSections().get(sizeOfOther - 1).getArr()) return false;
        if (this.nbTransfers > otherConnections.getNbTransfers()) return false;
        if (this.journeyTime > otherConnections.getJourneyTime()) return false;

        if (this.nbTransfers < otherConnections.getNbTransfers()) return true;
        if (this.journeyTime < otherConnections.getJourneyTime()) return true;
        if (this.trainSections.get(0).getDep() > otherConnections.getTrainSections().get(0).getDep()) return true;
        if (this.trainSections.get(sizeOfThis - 1).getArr() < otherConnections.getTrainSections().get(sizeOfOther - 1).getArr()) return true;
        return false;
    }

    public Stop getFromStop() {
        return fromStop;
    }

    public Stop getToStop() {
        return toStop;
    }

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
        return lastTrain;
    }
}
