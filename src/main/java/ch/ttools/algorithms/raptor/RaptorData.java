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
    private final StopPoint[] routeStops;
    private final int[] stopTimes;
    private final Map<Integer, TrainSection> trainSectionsPerStopTime = new HashMap<>(); // used only for reconstruction of trip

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
                Pair<StopPoint, Integer> newEntry = new Pair<StopPoint, Integer>(toStopPoint, transferTime);
                List<Pair<StopPoint, Integer>> entries = outgoingFootpathsPerStopPoint.get(fromStopPoint);
                if (entries == null) {
                    entries = new ArrayList<>();
                }
                entries.add(newEntry);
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
        this.routeStops = new StopPoint[tmpRouteStopPoints.size()];
        tmpRouteStopPoints.toArray(this.routeStops);
        this.stopTimes = new int[times.size()];
        for (int i = 0; i < this.stopTimes.length; i++) {
            this.stopTimes[i] = times.get(i);
        }
        List<RaptorStopPoint> tmpRaptorStopPoints = new ArrayList<>();
        for (StopPoint aStopPoint : tmpStops) {
            tmpRaptorStopPoints.add(new RaptorStopPoint(
                    aStopPoint, routesPerStopPoint.get(aStopPoint), transferTimePerStopPoint.get(aStopPoint),
                    outgoingFootpathsPerStopPoint.get(aStopPoint)));
        }
        this.stops = new RaptorStopPoint[tmpRaptorStopPoints.size()];
        tmpRaptorStopPoints.toArray(this.stops);
        System.out.println("end RaptorData: " + (System.currentTimeMillis() - startTime));
        System.out.println("nb routes: " + this.routes.length);
        System.out.println("nb stops: " + this.stops.length);
        System.out.println("nb routeStops: " + this.routeStops.length);
        System.out.println("nb stopTimes: " + this.stopTimes.length);
    }
}
