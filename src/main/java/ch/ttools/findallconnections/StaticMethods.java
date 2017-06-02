package main.java.ch.ttools.findallconnections;

import java.io.*;
import java.util.*;

/**
 * Created by jlie on 01.06.2017.
 */
public class StaticMethods {

    public static String secondsToHHMMSS(int seconds) {
        String format = "%02d:%02d:%02d";
        int h = seconds / (60*60);
        int m = (seconds - h*60*60) / 60;
        int s = (seconds - m*60 - h*60*60);
        return String.format(format, h, m, s);
    }


    public static List<TrainSection> readTrainSectionsFromVisumAttributeFile(String pathToFile) {
        int INDEX_TRAINID = 0;
        int INDEX_FROM_STOP = 3;
        int INDEX_TO_STOP = 4;
        int INDEX_DEP_IN_SEC = 7;
        int INDEX_ARR_IN_SEC = 8;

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

    public static void printConnections(ConnectionsPerFromToStopContainer container, Stop fromStop, Stop toStop) {
        List<Connection> connections = container.getAllConnections(fromStop, toStop);
        connections.sort(Connection.getConnectionComparator());
        System.out.println(ConnectionLeg.getHeaderString());
        int connectionIndex = 0;
        for (Connection aConnections: connections) {
            System.out.println(aConnections.toString(connectionIndex));
            connectionIndex += 1;
        }
    }

    public static void writeConnectionsToCSV(List<Connection> connections, String pathCSV) {
        connections.sort(Connection.getConnectionComparator());
        try {
            FileWriter fileWriter = new FileWriter(pathCSV);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

            bufferedWriter.write(ConnectionLeg.getHeaderString());
            bufferedWriter.newLine();
            int connectionIndex = 0;
            for (Connection aConnection: connections) {
                for (String line: aConnection.getStringPerLegList(connectionIndex)) {
                    bufferedWriter.write(line);
                    bufferedWriter.newLine();
                }
                connectionIndex += 1;
            }
            bufferedWriter.close();
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
