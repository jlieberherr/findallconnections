package main.java.ch.ttools.datastructures;

import javafx.util.Pair;
import main.java.ch.ttools.algorithms.raptor.RaptorRoute;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Johannes Lieberherr on 09.03.2018.
 */
public class StaticMethods {
    public static List<RaptorRoute> calcRaptorRoutes(List<Train> trains) {
        Map<List<Integer>, List<Train>> trainsPerStopList = new HashMap<>();
        for (Train aTrain : trains) {
            List<Integer> key = aTrain.getIdList();
            List<Train> trainsSoFar = trainsPerStopList.get(key);
            if (trainsSoFar == null) {
                trainsSoFar = new ArrayList<>();
                trainsSoFar.add(aTrain);
                trainsPerStopList.put(key, trainsSoFar);
            } else {
                trainsSoFar.add(aTrain);
            }
        }
        List<RaptorRoute> raptorRoutes = new ArrayList<>();
        int ind = 0;
        for (List<Integer> key : trainsPerStopList.keySet()) {
            RaptorRoute newRaptorRoute = new RaptorRoute(ind, trainsPerStopList.get(key));
            raptorRoutes.add(newRaptorRoute);
            ind += 1;
        }
        return raptorRoutes;
    }

    public static void main(String[] args) {
        String pathStops = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HS.att";
        String pathStopPoints = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HSB.att";
        String pathMinimalTransferTimes = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_Umsteigezeiten_HSB.att";
        String pathTrainSections = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_FPFE.att";
        Map<Integer, Stop> stopPerId = main.java.ch.ttools.utils.StaticMethods.readStopsFromVisumAttributeFile(pathStops);
        Map<Integer, StopPoint> stopPointPerId = main.java.ch.ttools.utils.StaticMethods.readStopPointsFromVisumAttributeFile(stopPerId, pathStopPoints);
        Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimePerFromToStopPointPair = main.java.ch.ttools.utils.StaticMethods.readMinimalTransferTimesFromVisumAttributeFile(stopPointPerId, pathMinimalTransferTimes);
        List<TrainSection> trainSections = main.java.ch.ttools.utils.StaticMethods.readTrainSectionsFromVisumAttributeFile(pathTrainSections, stopPerId, stopPointPerId);
        List<Train>
    }
}
