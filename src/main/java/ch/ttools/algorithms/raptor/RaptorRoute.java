package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.Train;

import java.util.List;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorRoute {
    private final Route route;
    private final int nbStops;
    private final int nbTrips;
    private final int fromStopTimesIndex;
    private final int fromRouteStopsIndex;

    public RaptorRoute(Route route, int fromStopTimesIndex, int fromRouteStopsIndex) {
        this.route = route;
        nbStops = route.getTrains().get(0).getTrainSections().size() + 1;
        nbTrips =  route.getTrains().size();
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
