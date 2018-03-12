package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.StopPoint;
import javafx.util.Pair;

import java.util.List;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorStopPoint {

    private final StopPoint stopPoint;
    private final List<RaptorRoute> stopPointRoutes;
    private final int transferTime;
    private final List<Pair<StopPoint, Integer>> outgoingFootpaths;


    public RaptorStopPoint(StopPoint stopPoint, List<RaptorRoute> stopPointRoutes, int transferTime,
                           List<Pair<StopPoint, Integer>> outgoingFootpaths) {
        this.stopPoint = stopPoint;
        this.stopPointRoutes = stopPointRoutes;
        this.transferTime = transferTime;
        this.outgoingFootpaths = outgoingFootpaths;
    }

    public StopPoint getStopPoint() {
        return stopPoint;
    }

    public List<RaptorRoute> getStopPointRoutes() {
        return stopPointRoutes;
    }

    public int getTransferTime() {
        return transferTime;
    }

    public List<Pair<StopPoint, Integer>> getOutgoingFootpaths() {
        return outgoingFootpaths;
    }
}
