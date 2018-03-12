package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.Stop;

import java.util.List;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorStop extends Stop {

    private final Route[] stopRoutes;
    private final RaptorFootpath[] footpaths;

    public RaptorStop(int id, String code, String name,
                      List<Route> stopRoutes, List<RaptorFootpath> footpaths) {
        super(id, code, name);
        this.stopRoutes = new Route[stopRoutes.size()];
        stopRoutes.toArray(this.stopRoutes);
        this.footpaths = new RaptorFootpath[footpaths.size()];
        footpaths.toArray(this.footpaths);
    }

    public Route[] getStopRoutes() {
        return stopRoutes;
    }

    public RaptorFootpath[] getFootpaths() {
        return footpaths;
    }
}
