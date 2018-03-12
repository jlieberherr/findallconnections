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
                System.out.println(aMarkedStopPoint.getStopPoint().getName());
                if (aMarkedStopPoint.getStopPoint().getName().equals("Basel SBB Gleise 30-35")) {
                    System.out.println("hier");
                }
                for (RaptorRoute aRaptorRoute : aMarkedStopPoint.getStopPointRoutes()) {
                    RaptorStopPoint actFirstStopPoint = routesToQuery.get(aRaptorRoute);
                    if (actFirstStopPoint == null) {
                        routesToQuery.put(aRaptorRoute, aMarkedStopPoint);
                    } else {
                        int routeStopsIndexFrom = aRaptorRoute.getRouteStopsIndexFrom();
                        for (int routeStopsIndex = routeStopsIndexFrom; routeStopsIndex < routeStopsIndexFrom + aRaptorRoute.getNbStops(); routeStopsIndex++) {
                            RaptorStopPoint aStop = raptorData.getRouteStops()[routeStopsIndex];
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
                RaptorRoute aRouteToQuery = aEntry.getKey();
                RaptorStopPoint firstStopPointOnRoute = aEntry.getValue();
                int nbStops = aRouteToQuery.getNbStops();
                int hopInStopTimesIndex = -1;
                int routeStopsIndexFrom = aRouteToQuery.getRouteStopsIndexFrom();
                int nbProcessedStops = 0;
                int stopTimesIndexFrom = aRouteToQuery.getStopTimesIndexFrom();
                int nbProcessedTrips = 0;
                boolean found = false;
                for (int routeStopsIndex = routeStopsIndexFrom; routeStopsIndex < routeStopsIndexFrom + nbStops; routeStopsIndex++) {
                    RaptorStopPoint actStopPoint = raptorData.getRouteStops()[routeStopsIndex];
                    if (!found) {
                        if (actStopPoint == firstStopPointOnRoute) {
                            found = true;
                            System.out.println("gefunden: " + actStopPoint.getStopPoint().getName());
                        }
                    }
                    if (found) {
                        if (hopInStopTimesIndex >= 0) {
                            int arrIndex = stopTimesIndexFrom + nbProcessedTrips * 2 * (nbStops - 1) + 2 * nbProcessedStops + 1;
                            int arrTime = raptorData.getStopTimes()[arrIndex];
                            if (arrTime < depTime) {
                                System.out.println("geht nicht: " + arrTime);
                            }
                            if (arrTime < actStopPoint.getLabelLocalPruning() && arrTime < targetStop.getLabelLocalPruning()) {
                                actStopPoint.setLabelPerRound(arrTime, k);
                                actStopPoint.setLabelLocalPruning(arrTime);
                                actStopPoint.setHopInStopTimesIndexPerRound(hopInStopTimesIndex, k);
//                                actStopPoint.setHopOutIndexPerRound(arrIndex, k);
                                System.out.println("marked stop: " + actStopPoint.getStopPoint().getName());
                                markedStopPoints.add(actStopPoint);
                            }
                        }
                        int transferTime = (k == 1) ? 0 : actStopPoint.getTransferTime(); // TODO transferTime may depend on trips!!!
                        int earliestPossibleDepTime = actStopPoint.getLabelPerRound(k - 1) + transferTime;
                        if (hopInStopTimesIndex < 0 ||
                                earliestPossibleDepTime <
                                        raptorData.getStopTimes()[stopTimesIndexFrom + nbProcessedTrips * (nbStops - 1) + 2 * nbProcessedStops]) {
                            nbProcessedTrips = 0;
                            for (int stopTimesIndex = stopTimesIndexFrom + 2 * nbProcessedStops;
                                 stopTimesIndex < stopTimesIndexFrom + 2 * nbProcessedStops * aRouteToQuery.getNbTrips(); stopTimesIndex += 2 * (nbStops - 1)) {
                                if (earliestPossibleDepTime <= raptorData.getStopTimes()[stopTimesIndex]) {
                                    hopInStopTimesIndex = stopTimesIndex;
                                    System.out.println("hoped on: " + hopInStopTimesIndex);
                                    break;
                                }
                                nbProcessedTrips += 1;
                            }
                        }
                    }
                    nbProcessedStops += 1;
                }
            }
            Set<RaptorStopPoint> stopPointsToMark = new HashSet<>();
            for (RaptorStopPoint aMarkedStop : markedStopPoints) {
                System.out.println(aMarkedStop.getStopPoint().getName());
                for (Pair<RaptorStopPoint, Integer> aFootpath : aMarkedStop.getOutgoingFootpaths()) {
                    RaptorStopPoint otherStop = aFootpath.getKey();
                    System.out.println(otherStop.getStopPoint().getName());
                    Integer footpathTime = aFootpath.getValue();
                    int potNewArrTime = aMarkedStop.getLabelPerRound(k) + footpathTime;
                    if (potNewArrTime < otherStop.getLabelPerRound(k)) {
                        otherStop.setLabelPerRound(potNewArrTime, k);
                        otherStop.setLabelLocalPruning(potNewArrTime);
                        otherStop.setHopInStopTimesIndexPerRound(aMarkedStop.getHopInStopTimesIndexPerRound(k), k);
                        stopPointsToMark.add(otherStop);
                    }
                }
            }
            markedStopPoints.addAll(stopPointsToMark);
            if (markedStopPoints.isEmpty()) {
                System.out.println("calcRoute finished. elapsed time: " + (System.currentTimeMillis() - startTime));
                for (int i = 0; i < k; i++) {
                    System.out.println("   round " + i + ": " + targetStop.getLabelPerRound(i));
                }
                return;
            }
        }
    }
}
