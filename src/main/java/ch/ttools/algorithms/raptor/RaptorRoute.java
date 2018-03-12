package ch.ttools.algorithms.raptor;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorRoute {
    private final Route route;
    private final int nbStops;
    private final int nbTrips;
    private final int stopTimesIndexFrom;
    private final int routeStopsIndexFrom;

    public RaptorRoute(Route route, int stopTimesIndexFrom, int routeStopsIndexFrom) {
        this.route = route;
        nbStops = route.getTrains().get(0).getTrainSections().size() + 1;
        nbTrips =  route.getTrains().size();
        this.stopTimesIndexFrom = stopTimesIndexFrom;
        this.routeStopsIndexFrom = routeStopsIndexFrom;
    }

    public int getNbStops() {
        return nbStops;
    }

    public int getNbTrips() {
        return nbTrips;
    }

    public int getStopTimesIndexFrom() {
        return stopTimesIndexFrom;
    }

    public int getRouteStopsIndexFrom() {
        return routeStopsIndexFrom;
    }
}
