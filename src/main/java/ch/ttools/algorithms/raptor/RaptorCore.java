package ch.ttools.algorithms.raptor;

import javafx.util.Pair;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorCore {
    private static int NB_ROUNDS = 20;

    private final RaptorData raptorData;

    private Set<RaptorStopPoint> markedStopPoints;

    public RaptorCore(RaptorData raptorData) {
        this.raptorData = raptorData;
    }

    private void init() {
        for (RaptorStopPoint aStopPoint : raptorData.getStops()) {
            aStopPoint.initGlobal(NB_ROUNDS);
        }
        markedStopPoints = new HashSet<>();
    }

    public void calcRoute(RaptorStopPoint sourceStop, RaptorStopPoint targetStop, int depTime) {
        long startTime = System.currentTimeMillis();
        init();
        sourceStop.setLabelPerRound(depTime, 0);
        sourceStop.setLabelLocalPruning(depTime);
        markedStopPoints.add(sourceStop);
        for (int k = 1; k <= NB_ROUNDS; k++) {
            Map<RaptorRoute, RaptorStopPoint> routesToQuery = new HashMap<>();
            for (RaptorStopPoint aMarkedStopPoint : markedStopPoints) {
                for (RaptorRoute aRaptorRoute : aMarkedStopPoint.getStopPointRoutes()) {
                    RaptorStopPoint actFirstStopPoint = routesToQuery.get(aRaptorRoute);
                    if (actFirstStopPoint == null) {
                        routesToQuery.put(aRaptorRoute, aMarkedStopPoint);
                    } else {
                        int indexFrom = aRaptorRoute.getFromRouteStopsIndex();
                        for (int i = indexFrom; i <= aRaptorRoute.getNbStops(); i++) {
                            RaptorStopPoint aStop = raptorData.getRouteStops()[i];
                            if (aStop == actFirstStopPoint) {
                                break;
                            } else if (aStop == aMarkedStopPoint) {
                                routesToQuery.put(aRaptorRoute, aMarkedStopPoint);
                                break;
                            }
                        }
                    }
                }
            }
            markedStopPoints = new HashSet<>();
            for (Map.Entry<RaptorRoute, RaptorStopPoint> aEntry : routesToQuery.entrySet()) {
                RaptorRoute routeToQuery = aEntry.getKey();
                RaptorStopPoint stopPoint = aEntry.getValue();
                int nbStops = routeToQuery.getNbStops();
                int hopInTimeIndex = -1;
                int indexFromStops = routeToQuery.getFromRouteStopsIndex();
                int nbProcessedStops = 0;
                int indexFromTimes = routeToQuery.getFromStopTimesIndex();
                int nbProcessedTrips = 0;
                for (int i = indexFromStops; i < indexFromStops + nbStops; i++) {
                    boolean found = false;
                    RaptorStopPoint actStopPoint = raptorData.getRouteStops()[i];
                    if (actStopPoint == stopPoint) {
                        found = true;
                    }
                    if (found) {
                        if (hopInTimeIndex >= 0) {
                            int arrIndex = indexFromTimes + nbProcessedTrips * nbStops + 2 * nbProcessedStops + 1;
                            int arrTime = raptorData.getStopTimes()[arrIndex];
                            if (arrTime < actStopPoint.getLabelLocalPruning() && arrTime < targetStop.getLabelLocalPruning()) {
                                actStopPoint.setLabelPerRound(arrTime, k);
                                actStopPoint.setLabelLocalPruning(arrTime);
                                actStopPoint.setHopInIndexPerRound(hopInTimeIndex, k);
//                                actStopPoint.setHopOutIndexPerRound(arrIndex, k);
                                markedStopPoints.add(actStopPoint);
                            }
                        }
                        int transferTime = (k == 1) ? 0 : actStopPoint.getTransferTime(); // TODO transferTime may depend on trips!!!
                        int earliestPossibleDepTime = actStopPoint.getLabelPerRound(k - 1) + transferTime;
                        if (hopInTimeIndex < 0 ||
                                earliestPossibleDepTime < raptorData.getStopTimes()[indexFromTimes + nbProcessedTrips * nbStops + 2 * nbProcessedStops]) {
                            nbProcessedTrips = 0;
                            for (int j = indexFromTimes + 2 * nbProcessedStops; j < indexFromTimes + 2 * nbProcessedStops * routeToQuery.getNbTrips(); j += nbStops) {
                                if (earliestPossibleDepTime <= raptorData.getStopTimes()[j]) {
                                    hopInTimeIndex = j;
                                }
                                nbProcessedTrips += 1;
                            }
                        }
                    }
                    nbProcessedStops += 1;
                }
            }
            for (RaptorStopPoint aMarkedStop: markedStopPoints) {
                for (Pair<RaptorStopPoint, Integer> aFootpath: aMarkedStop.getOutgoingFootpaths()) {
                    RaptorStopPoint otherStop = aFootpath.getKey();
                    Integer footpathTime = aFootpath.getValue();
                    int potNewArrTime = aMarkedStop.getLabelPerRound(k) + footpathTime;
                    if (potNewArrTime < otherStop.getLabelPerRound(k)) {
                        otherStop.setLabelPerRound(potNewArrTime, k);
                        otherStop.setLabelLocalPruning(potNewArrTime);
                        otherStop.setHopInIndexPerRound(aMarkedStop.getHopInIndexPerRound(k), k);
                        markedStopPoints.add(otherStop);
                    }
                }
            }
            if (markedStopPoints.isEmpty()) {
                System.out.println("calcRoute finshed. elapsed time: " + (System.currentTimeMillis() - startTime));
                for (int i = 0; i < k; i ++) {
                    System.out.println("   round " + k + ": " + targetStop.getLabelPerRound(i));
                }
                return;
            }
        }
    }
}
