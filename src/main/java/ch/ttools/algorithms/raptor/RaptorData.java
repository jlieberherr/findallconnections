package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.StopPoint;
import ch.ttools.datastructures.Train;
import ch.ttools.datastructures.TrainSection;
import javafx.util.Pair;

import java.util.*;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorData {

    private final RaptorRoute[] routes;
    private final RaptorStopPoint[] stops;
    private final RaptorStopPoint[] routeStops;
    private final int[] stopTimes;
    private final Map<Integer, TrainSection> trainSectionsPerStopTime = new HashMap<>(); // used only for reconstruction of trip
    private final Map<Integer, RaptorStopPoint> raptorStopPointPerStopId = new HashMap<>();

    public RaptorData(Set<Train> trains, Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimePerFromToStopPointPair) {
        long startTime = System.currentTimeMillis();
        System.out.println("start RaptorData: ");
        List<StopPoint> tmpStops = new ArrayList<>();
        Map<StopPoint, Integer> transferTimePerStopPoint = new HashMap<>();
        Map<StopPoint, List<Pair<StopPoint, Integer>>> outgoingFootpathsPerStopPoint = new HashMap<>();
        for (Map.Entry<Pair<StopPoint, StopPoint>, Integer> aEntry : minimalTransferTimePerFromToStopPointPair.entrySet()) {
            StopPoint fromStopPoint = aEntry.getKey().getKey();
            StopPoint toStopPoint = aEntry.getKey().getValue();
            Integer transferTime = aEntry.getValue();
            if (fromStopPoint.equals(toStopPoint)) {
                transferTimePerStopPoint.put(fromStopPoint, transferTime);
                tmpStops.add(fromStopPoint); // we assume that every stop occurs here
            } else {
                ch.ttools.utils.StaticMethods.addEntryToListPerEntry(outgoingFootpathsPerStopPoint, fromStopPoint, new Pair<StopPoint, Integer>(toStopPoint, transferTime));
            }
        }
        List<RaptorRoute> tmpRoutes = new ArrayList<>();
        List<Integer> times = new ArrayList<>();
        int timesIndex = 0;
        List<StopPoint> tmpRouteStopPoints = new ArrayList<>();
        int routeStopPointsIndex = 0;
        Map<StopPoint, List<RaptorRoute>> routesPerStopPoint = new HashMap<>();
        List<Route> routes = StaticMethods.calcRaptorRoutes(trains);
        for (Route aRoute : routes) {
            RaptorRoute aRaptorRoute = new RaptorRoute(aRoute, timesIndex, routeStopPointsIndex);
            tmpRoutes.add(aRaptorRoute);
            List<Train> trainsOrdered = aRoute.getTrains();
            Collections.sort(trainsOrdered, (Train firstTrain, Train secondTrain) -> {
                int nbSections = firstTrain.getTrainSections().size();
                for (int i = 0; i < nbSections; i++) {
                    if (firstTrain.getTrainSections().get(i).getDep() < secondTrain.getTrainSections().get(i).getDep() ||
                            firstTrain.getTrainSections().get(i).getArr() < secondTrain.getTrainSections().get(i).getArr()) {
                        return -1;
                    } else if (firstTrain.getTrainSections().get(i).getDep() > secondTrain.getTrainSections().get(i).getDep() ||
                            firstTrain.getTrainSections().get(i).getArr() > secondTrain.getTrainSections().get(i).getArr()) {
                        return 1;
                    }
                }
                return 0;
            });
            Train firstTrain = trainsOrdered.get(0);
            StopPoint aStopPoint = firstTrain.getTrainSections().get(0).getFromStopPoint();
            tmpRouteStopPoints.add(aStopPoint);
            routeStopPointsIndex += 1;
            ch.ttools.utils.StaticMethods.addEntryToListPerEntry(routesPerStopPoint, aStopPoint, aRaptorRoute);
            for (TrainSection aTrainSection : firstTrain.getTrainSections()) {
                aStopPoint = aTrainSection.getToStopPoint();
                tmpRouteStopPoints.add(aStopPoint);
                routeStopPointsIndex += 1;
                ch.ttools.utils.StaticMethods.addEntryToListPerEntry(routesPerStopPoint, aStopPoint, aRaptorRoute);

            }
            for (Train aTrain : trainsOrdered) {
                for (TrainSection aTrainSection : aTrain.getTrainSections()) {
                    times.add(aTrainSection.getDep());
                    trainSectionsPerStopTime.put(timesIndex, aTrainSection);
                    timesIndex += 1;
                    times.add(aTrainSection.getArr());
                    trainSectionsPerStopTime.put(timesIndex, aTrainSection);
                    timesIndex += 1;
                }
            }
        }
        this.routes = new RaptorRoute[tmpRoutes.size()];
        tmpRoutes.toArray(this.routes);
        this.stopTimes = new int[times.size()];
        for (int i = 0; i < this.stopTimes.length; i++) {
            this.stopTimes[i] = times.get(i);
        }
        Map<StopPoint, RaptorStopPoint> raptorStopPointPerStopPoint = new HashMap<>();
        List<RaptorStopPoint> tmpRaptorStopPoints = new ArrayList<>();
        for (StopPoint aStopPoint : tmpStops) {
            RaptorStopPoint aRaptorStopPoint = new RaptorStopPoint(
                    aStopPoint, routesPerStopPoint.get(aStopPoint), transferTimePerStopPoint.get(aStopPoint));
            tmpRaptorStopPoints.add(aRaptorStopPoint);
            raptorStopPointPerStopPoint.put(aRaptorStopPoint.getStopPoint(), aRaptorStopPoint);
        }
        this.stops = new RaptorStopPoint[tmpRaptorStopPoints.size()];
        tmpRaptorStopPoints.toArray(this.stops);
        for (RaptorStopPoint stop: this.stops) {
            raptorStopPointPerStopId.put(stop.getStopPoint().getId(), stop);
        }
        this.routeStops = new RaptorStopPoint[tmpRouteStopPoints.size()];
        for (int i = 0; i < this.routeStops.length; i++) {
            this.routeStops[i] = raptorStopPointPerStopPoint.get(tmpRouteStopPoints.get(i));
        }
        int nbFootpaths = 0;
        // TODO assure that set of footpaths is transitiv!!!
        for (StopPoint aFromStopPoint : outgoingFootpathsPerStopPoint.keySet()) {
            for (Pair<StopPoint, Integer> footpath : outgoingFootpathsPerStopPoint.get(aFromStopPoint)) {
                raptorStopPointPerStopPoint.get(aFromStopPoint).setOutgoingFootpath(
                        new Pair<RaptorStopPoint, Integer>(raptorStopPointPerStopPoint.get(footpath.getKey()), footpath.getValue()));
                nbFootpaths += 1;
            }
        }
        System.out.println("end RaptorData: " + (System.currentTimeMillis() - startTime));
        System.out.println("nb routes: " + this.routes.length);
        System.out.println("nb stops: " + this.stops.length);
        System.out.println("nb routeStops: " + this.routeStops.length);
        System.out.println("nb stopTimes: " + this.stopTimes.length);
        System.out.println("nb footpaths: " + nbFootpaths);
    }

    public RaptorRoute[] getRoutes() {
        return routes;
    }

    public RaptorStopPoint[] getStops() {
        return stops;
    }

    public RaptorStopPoint[] getRouteStops() {
        return routeStops;
    }

    public int[] getStopTimes() {
        return stopTimes;
    }

    public RaptorStopPoint getRaptorStopPoint(int id) {
        return raptorStopPointPerStopId.get(id);
    }
}
