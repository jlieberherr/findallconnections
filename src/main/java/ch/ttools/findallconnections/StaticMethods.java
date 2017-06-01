package main.java.ch.ttools.findallconnections;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.Inet4Address;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by jlie on 01.06.2017.
 */
public class StaticMethods {

    private static int INDEX_TRAINID = 0;
    private static int INDEX_FROM_STOP = 3;
    private static int INDEX_TO_STOP = 4;
    private static int INDEX_DEP_IN_SEC = 7;
    private static int INDEX_ARR_IN_SEC = 8;

    public static List<TrainSection> readTrainSectionsFromVisumAttributeFile(String pathToFile) {
        List<TrainSection> trainSections = new ArrayList<>();
        try {
            Map<Integer, StopPoint> stopPointPerId = new HashMap<>();
            Map<Integer, Stop> stopPerId = new HashMap<>();
            FileReader fileReader = new FileReader(pathToFile);
            BufferedReader bufferedReader = new BufferedReader(fileReader);
            String currentLine;
            for (int i=0; i<13; i++) {
                bufferedReader.readLine();
            }
            int oldTrainId = -1;
            Train train = null;
            while ((currentLine = bufferedReader.readLine()) != null) {
                String[] attributes = currentLine.split("\t");
                int trainId = Integer.valueOf(attributes[INDEX_TRAINID]);
                int fromStopPointId = Integer.valueOf(attributes[INDEX_FROM_STOP]);
                StopPoint fromStopPoint = stopPointPerId.get(fromStopPointId);
                if (fromStopPoint == null) {
                    Stop stop = new Stop(fromStopPointId, "", "");
                    fromStopPoint = new StopPoint(fromStopPointId, "", "", stop);
                    stopPointPerId.put(fromStopPointId, fromStopPoint);
                    stopPerId.put(fromStopPointId, stop);
                }
                int toStopPointId = Integer.valueOf(attributes[INDEX_TO_STOP]);
                StopPoint toStopPoint = stopPointPerId.get(toStopPointId);
                if (toStopPoint == null) {
                    Stop stop = new Stop(toStopPointId, "", "");
                    toStopPoint = new StopPoint(toStopPointId, "", "", stop);
                    stopPointPerId.put(toStopPointId, toStopPoint);
                    stopPerId.put(toStopPointId, stop);
                }
                int dep = Integer.valueOf(attributes[INDEX_DEP_IN_SEC]);
                int arr = Integer.valueOf(attributes[INDEX_ARR_IN_SEC]);
                if (trainId != oldTrainId) {
                    train = new Train(trainId, "");
                }
                trainSections.add(new TrainSection(fromStopPoint, toStopPoint, dep, arr, train));
                oldTrainId = trainId;
            }
            System.out.println(stopPerId.size());
            System.out.println(stopPointPerId.size());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return trainSections;
    }
}
