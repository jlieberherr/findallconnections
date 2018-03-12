package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.StopPoint;
import ch.ttools.datastructures.Train;
import javafx.util.Pair;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorData {
    private List<Route> routes;
    private List<RaptorStop> stops;
    private RaptorStop[] routeStops;
    private int[] stopTimes;
    private Route[] stopRoutes;
    private RaptorFootpath[] footpaths;

    public RaptorData(Set<Train> trains,
                      Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimePerFromToStopPointPair) {
        this.routes = StaticMethods.calcRaptorRoutes(trains);
    }
}
