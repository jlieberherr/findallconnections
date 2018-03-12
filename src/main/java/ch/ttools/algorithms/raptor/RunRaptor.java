package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.Stop;
import ch.ttools.datastructures.StopPoint;
import ch.ttools.datastructures.Train;
import ch.ttools.datastructures.TrainSection;
import ch.ttools.utils.*;
import javafx.util.Pair;

import java.util.*;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RunRaptor {
    public static void main(String[] args) {
        System.out.println("start: " + System.currentTimeMillis());
        String pathStops = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HS.att";
        String pathStopPoints = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HSB.att";
        String pathMinimalTransferTimes = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_Umsteigezeiten_HSB.att";
        String pathTrainSections = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_FPFE.att";
        Map<Integer, Stop> stopPerId = ch.ttools.utils.StaticMethods.readStopsFromVisumAttributeFile(pathStops);
        Map<Integer, StopPoint> stopPointPerId = ch.ttools.utils.StaticMethods.readStopPointsFromVisumAttributeFile(stopPerId, pathStopPoints);
        Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimePerFromToStopPointPair = ch.ttools.utils.StaticMethods.readMinimalTransferTimesFromVisumAttributeFile(stopPointPerId, pathMinimalTransferTimes);
        List<TrainSection> trainSections = ch.ttools.utils.StaticMethods.readTrainSectionsFromVisumAttributeFile(pathTrainSections, stopPerId, stopPointPerId);
        List<Train> trainsList = new ArrayList<>();
        for (TrainSection aTrainSection : trainSections) {
            trainsList.add(aTrainSection.getTrain());
        }
        Set<Train> trains = new HashSet<>(trainsList);
        RaptorData raptorData = new RaptorData(trains, minimalTransferTimePerFromToStopPointPair);
    }
}
