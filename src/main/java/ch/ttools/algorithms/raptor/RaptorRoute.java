package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.Train;

import java.util.List;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorRoute extends Route {
    private final int nbStops = super.getTrains().get(0).getTrainSections().size() + 1;
    private final int nbTrips = super.getTrains().size();
    private final int fromStopTimesIndex;
    private final int fromRouteStopsIndex;

    public RaptorRoute(int id, List<Train> trains, int fromStopTimesIndex, int fromRouteStopsIndex) {
        super(id, trains);
        this.fromStopTimesIndex = fromStopTimesIndex;
        this.fromRouteStopsIndex = fromRouteStopsIndex;
    }

    public int getNbStops() {
        return nbStops;
    }

    public int getNbTrips() {
        return nbTrips;
    }

    public int getFromStopTimesIndex() {
        return fromStopTimesIndex;
    }

    public int getFromRouteStopsIndex() {
        return fromRouteStopsIndex;
    }
}
