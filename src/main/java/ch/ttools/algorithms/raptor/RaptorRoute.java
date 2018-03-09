package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.Train;
import ch.ttools.datastructures.TrainSection;

import java.util.List;

/**
 * Created by Johannes Lieberherr on 09.03.2018.
 */
public class RaptorRoute {
    final private int id;
    final private List<Train> trains;

    public RaptorRoute(int id, List<Train> trains) {
        this.id = id;
        this.trains = trains;
    }

    public int getId() {
        return id;
    }

    public List<Train> getTrains() {
        return trains;
    }

    public boolean testTimeConsistency() {
        int nbTrains = this.trains.size();
        for (int i = 0; i < nbTrains; i++) {
            for (int j = i + 1; j < nbTrains; j++) {
                Train firstTrain = this.trains.get(i);
                Train secondTrain = this.trains.get(j);
                int nbStops = firstTrain.getTrainSections().size();
                if (nbStops != secondTrain.getTrainSections().size()) {
                    throw new IllegalStateException("nb stops not equal");
                }
                boolean firstBeforeSecond = true;
                for (int k = 0; k < nbStops; k++) {
                    TrainSection firstTrainSection = firstTrain.getTrainSections().get(k);
                    TrainSection secondTrainSection = secondTrain.getTrainSections().get(k);
                    if (firstTrainSection.getDep() > secondTrainSection.getDep() ||
                            firstTrainSection.getArr() > secondTrainSection.getArr()) {
                        firstBeforeSecond = false;
                        break;
                    }
                }
                boolean secondBeforeFirst = true;
                for (int k = 0; k < nbStops; k++) {
                    TrainSection firstTrainSection = firstTrain.getTrainSections().get(k);
                    TrainSection secondTrainSection = secondTrain.getTrainSections().get(k);
                    if (firstTrainSection.getDep() < secondTrainSection.getDep() ||
                            firstTrainSection.getArr() < secondTrainSection.getArr()) {
                        secondBeforeFirst = false;
                        break;
                    }
                }
                if (!(firstBeforeSecond || secondBeforeFirst)) {
                    return false;
                }
            }
        }
        return true;
    }
}
