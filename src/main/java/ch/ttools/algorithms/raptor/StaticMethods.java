package ch.ttools.algorithms.raptor;


import au.com.bytecode.opencsv.CSVWriter;
import ch.ttools.datastructures.Stop;
import ch.ttools.datastructures.StopPoint;
import ch.ttools.datastructures.Train;
import ch.ttools.datastructures.TrainSection;

import java.io.FileWriter;
import java.util.*;

/**
 * Created by Johannes Lieberherr on 09.03.2018.
 */
public class StaticMethods {
    public static List<Route> calcRaptorRoutes(Set<Train> trains) {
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
        List<Route> routes = new ArrayList<>();
        int ind = 0;
        for (List<Integer> key : trainsPerStopList.keySet()) {
            Route newRoute = new Route(ind, trainsPerStopList.get(key));
            routes.add(newRoute);
            ind += 1;
        }
        return routes;
    }

    public static void main(String[] args) {
        System.out.println("start: " + System.currentTimeMillis());
        String pathStops = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HS.att";
        String pathStopPoints = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_HSB.att";
        String pathTrainSections = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_FPFE.att";
        Map<Integer, Stop> stopPerId = ch.ttools.utils.StaticMethods.readStopsFromVisumAttributeFile(pathStops);
        Map<Integer, StopPoint> stopPointPerId = ch.ttools.utils.StaticMethods.readStopPointsFromVisumAttributeFile(stopPerId, pathStopPoints);
        List<TrainSection> trainSections = ch.ttools.utils.StaticMethods.readTrainSectionsFromVisumAttributeFile(pathTrainSections, stopPerId, stopPointPerId);
        List<Train> trainsList = new ArrayList<>();
        for (TrainSection aTrainSection : trainSections) {
            trainsList.add(aTrainSection.getTrain());
        }
        Set<Train> trains = new HashSet<>(trainsList);
        long startTime = System.currentTimeMillis();
        System.out.println("start calcRaptorRoutes: " + startTime);
        List<Route> routes = calcRaptorRoutes(trains);
        long endTime = System.currentTimeMillis();
        System.out.println("end calcRaptorRoutes: " + endTime);
        System.out.println("time calcRaptorRoutes: " + (endTime - startTime));
        startTime = System.currentTimeMillis();
        System.out.println("start testTimeConsistency in RaptorRoutes: " + startTime);
        for (Route route : routes) {
            if (!route.testTimeConsistency()) throw new IllegalStateException("not time consistent");
        }
        endTime = System.currentTimeMillis();
        System.out.println("end testTimeConsistency in RaptorRoutes: successfull: " + endTime);
        System.out.println("time testTimeConsistency in RaptorRoutes: " + (endTime - startTime));
        System.out.println("# Trains: " + trains.size());
        System.out.println("# RaptorRoutes: " + routes.size());
        String pathOut = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_FPFE_RaptorRoutes.csv";
        try {
            writeRaptorTimetableToCsv(pathOut, routes);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void writeRaptorTimetableToCsv(String pathFile, List<Route> routes) throws Exception {
        CSVWriter writer = new CSVWriter(new FileWriter(pathFile), '\t', CSVWriter.NO_QUOTE_CHARACTER);
        String[] header = {
                "FPLFAHRTNR",
                "INDEX",
                "FPLFAHRTNAME",
                "VONHSTBERNR",
                "NACHHSTBERNR",
                "ABFAHRT_HHMMSS",
                "ANKUNFT_HHMMSS",
                "ABFAHRT_SEC",
                "ANKUNFT_SEC",
                "VONHSTBERCODE",
                "BISHSTBERCODE",
                "VONHSTBERNAME",
                "BISHSTBERNAME",
                "RAPTORROUTEID"};
        writer.writeNext(header);
        for (Route aRoute : routes) {
            for (Train aTrain : aRoute.getTrains()) {
                int nbSections = aTrain.getTrainSections().size();
                for (int i = 0; i < nbSections; i++) {
                    TrainSection aTrainSection = aTrain.getTrainSections().get(i);
                    String[] newLine = {
                            String.valueOf(aTrain.getId()),
                            String.valueOf(i + 1),
                            aTrain.getName(),
                            String.valueOf(aTrainSection.getFromStopPoint().getId()),
                            String.valueOf(aTrainSection.getToStopPoint().getId()),
                            "",
                            "",
                            String.valueOf(aTrainSection.getDep()),
                            String.valueOf(aTrainSection.getArr()),
                            String.valueOf(aTrainSection.getFromStopPoint().getCode()),
                            String.valueOf(aTrainSection.getToStopPoint().getCode()),
                            String.valueOf(aTrainSection.getFromStopPoint().getName()),
                            String.valueOf(aTrainSection.getToStopPoint().getName()),
                            String.valueOf(aRoute.getId())
                    };
                    writer.writeNext(newLine);
                }
            }
        }
        writer.close();
    }
}
