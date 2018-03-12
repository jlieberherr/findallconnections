package ch.ttools.utils;

import javafx.util.Pair;
import ch.ttools.algorithms.findallconnections.Parameters;
import ch.ttools.datastructures.*;

import java.io.*;
import java.util.*;

/**
 * Created by jlie on 01.06.2017.
 */
public class StaticMethods {

    public static String secondsToHHMMSS(int seconds) {
        String format = "%02d:%02d:%02d";
        int h = seconds / (60 * 60);
        int m = (seconds - h * 60 * 60) / 60;
        int s = (seconds - m * 60 - h * 60 * 60);
        return String.format(format, h, m, s);
    }

    public static Map<Integer, Stop> readStopsFromVisumAttributeFile(String pathToFile) {
        int INDEX_ID = 0;
        int INDEX_CODE = 1;
        int INDEX_NAME = 2;

        Map<Integer, Stop> stopsPerId = new HashMap<>();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(pathToFile), Parameters.VISUM_CHARSET_NAME));
            String currentLine;
            for (int i = 0; i < Parameters.NB_HEADER_LINES_VISUM_ATTRIBUTEFILES; i++) {
                bufferedReader.readLine();
            }
            while ((currentLine = bufferedReader.readLine()) != null) {
                String[] attributes = currentLine.split(Parameters.VISUM_DELIMITER);
                int id = Integer.valueOf(attributes[INDEX_ID]);
                String code = attributes[INDEX_CODE];
                String name = attributes[INDEX_NAME];
                stopsPerId.put(id, new Stop(id, code, name));
            }
            System.out.println("nb of Stop's: " + stopsPerId.size());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return stopsPerId;
    }

    public static Map<Integer, StopPoint> readStopPointsFromVisumAttributeFile(Map<Integer, Stop> stopsPerId, String pathToFile) {
        int INDEX_ID = 0;
        int INDEX_HSNR = 1;
        int INDEX_CODE = 2;
        int INDEX_NAME = 3;

        Map<Integer, StopPoint> stopPointPerId = new HashMap<>();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(pathToFile), Parameters.VISUM_CHARSET_NAME));
            String currentLine;
            for (int i = 0; i < Parameters.NB_HEADER_LINES_VISUM_ATTRIBUTEFILES; i++) {
                bufferedReader.readLine();
            }
            while ((currentLine = bufferedReader.readLine()) != null) {
                String[] attributes = currentLine.split(Parameters.VISUM_DELIMITER);
                int id = Integer.valueOf(attributes[INDEX_ID]);
                int stopId = Integer.valueOf(attributes[INDEX_HSNR]);
                String code = attributes[INDEX_CODE];
                String name = attributes[INDEX_NAME];
                stopPointPerId.put(id, new StopPoint(id, code, name, stopsPerId.get(stopId)));
            }
            System.out.println("nb of StopPoint's: " + stopPointPerId.size());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return stopPointPerId;
    }

    public static Map<Pair<StopPoint, StopPoint>, Integer> readMinimalTransferTimesFromVisumAttributeFile(Map<Integer, StopPoint> stopPointPerId, String pathToFile) {
        int INDEX_FROMSTOPPOINT_ID = 0;
        int INDEX_TOSTOPPOINT_ID = 1;
        int INDEX_MINIMALTRANSFERTIME = 4;

        Map<Pair<StopPoint, StopPoint>, Integer> minimalTransferTimesPerFromToStopPointPair = new HashMap<>();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(pathToFile), Parameters.VISUM_CHARSET_NAME));
            String currentLine;
            for (int i = 0; i < Parameters.NB_HEADER_LINES_VISUM_ATTRIBUTEFILES; i++) {
                bufferedReader.readLine();
            }
            while ((currentLine = bufferedReader.readLine()) != null) {
                String[] attributes = currentLine.split(Parameters.VISUM_DELIMITER);
                int fromStopPointId = Integer.valueOf(attributes[INDEX_FROMSTOPPOINT_ID]);
                int toStopPointId = Integer.valueOf(attributes[INDEX_TOSTOPPOINT_ID]);
                int minimalTransferTime = Integer.valueOf(attributes[INDEX_MINIMALTRANSFERTIME]);
                minimalTransferTimesPerFromToStopPointPair.put(new Pair<>(stopPointPerId.get(fromStopPointId), stopPointPerId.get(toStopPointId)), minimalTransferTime);
            }
            System.out.println("nb of minimal transfer times: " + minimalTransferTimesPerFromToStopPointPair.size());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return minimalTransferTimesPerFromToStopPointPair;
    }

    public static List<TrainSection> readTrainSectionsFromVisumAttributeFile(String pathToFile, Map<Integer, Stop> stopPerId, Map<Integer, StopPoint> stopPointPerId) {
        int INDEX_TRAINID = 0;
        int INDEX_FROM_STOPPOINT = 3;
        int INDEX_TO_STOPPOINT = 4;
        int INDEX_DEP_IN_SEC = 7;
        int INDEX_ARR_IN_SEC = 8;

        List<TrainSection> trainSections = new ArrayList<>();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(pathToFile), Parameters.VISUM_CHARSET_NAME));
            String currentLine;
            for (int i = 0; i < Parameters.NB_HEADER_LINES_VISUM_ATTRIBUTEFILES; i++) {
                bufferedReader.readLine();
            }
            int oldTrainId = -1;
            Train train = null;
            List<TrainSection> currentTrainSections = null;
            while ((currentLine = bufferedReader.readLine()) != null) {
                String[] attributes = currentLine.split(Parameters.VISUM_DELIMITER);
                int trainId = Integer.valueOf(attributes[INDEX_TRAINID]);
                int fromStopPointId = Integer.valueOf(attributes[INDEX_FROM_STOPPOINT]);
                StopPoint fromStopPoint = stopPointPerId.get(fromStopPointId);
                int toStopPointId = Integer.valueOf(attributes[INDEX_TO_STOPPOINT]);
                StopPoint toStopPoint = stopPointPerId.get(toStopPointId);
                int dep = Integer.valueOf(attributes[INDEX_DEP_IN_SEC]);
                int arr = Integer.valueOf(attributes[INDEX_ARR_IN_SEC]);
                if (trainId != oldTrainId) {
                    if (currentTrainSections != null) trainSections.addAll(currentTrainSections);
                    currentTrainSections = new ArrayList<>();
                    train = new Train(trainId, "", currentTrainSections);
                }
                currentTrainSections.add(new TrainSection(fromStopPoint, toStopPoint, dep, arr, train));
                oldTrainId = trainId;
            }
            trainSections.addAll(currentTrainSections);
            System.out.println(stopPerId.size());
            System.out.println(stopPointPerId.size());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return trainSections;
    }

    public static List<TrainSection> createInOutSectionsFromSimpleSections(List<TrainSection> simpleTrainSections) {

        Map<Train, List<TrainSection>> simpleTrainSectionsPerTrain = new HashMap<>();
        for (TrainSection aTrainSection : simpleTrainSections) {
            Train train = aTrainSection.getTrain();
            List<TrainSection> existingTrainSectionsInTrain = simpleTrainSectionsPerTrain.get(train);
            if (existingTrainSectionsInTrain == null) {
                existingTrainSectionsInTrain = new ArrayList<>();
                simpleTrainSectionsPerTrain.put(train, existingTrainSectionsInTrain);
            }
            existingTrainSectionsInTrain.add(aTrainSection);
        }

        for (Train aTrain : simpleTrainSectionsPerTrain.keySet()) {
            List<TrainSection> simpleTrainSectionsInTrain = simpleTrainSectionsPerTrain.get(aTrain);
            simpleTrainSectionsInTrain.sort(new Comparator<TrainSection>() {
                @Override
                public int compare(TrainSection o1, TrainSection o2) {
                    return Integer.compare(o1.getDep(), o2.getDep());
                }
            });
            for (int i = 0; i < simpleTrainSectionsInTrain.size(); i++) {
                for (int j = i; j < simpleTrainSectionsInTrain.size(); j++) {
                    StopPoint fromStopPoint = simpleTrainSectionsInTrain.get(i).getFromStopPoint();
                    StopPoint toStopPoint = simpleTrainSectionsInTrain.get(j).getToStopPoint();
                    if (fromStopPoint.getStop().equals(toStopPoint.getStop()))
                        continue; // does not make sense in a in-out-section-logic and will throw ConcurrentModificationException when iteration over connections
                    TrainSection newInOutTrainSection = new TrainSection(
                            simpleTrainSectionsInTrain.get(i).getFromStopPoint(),
                            simpleTrainSectionsInTrain.get(j).getToStopPoint(),
                            simpleTrainSectionsInTrain.get(i).getDep(),
                            simpleTrainSectionsInTrain.get(j).getArr(),
                            aTrain);
                    simpleTrainSectionsInTrain.get(i).addInOutTrainSection(newInOutTrainSection);
                }
            }
        }
        return simpleTrainSections;
    }

    public static void writeConnectionsToCSV(List<Connection> connections, String pathCSV) {
        connections.sort(Connection.getConnectionComparator());
        try {
            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(pathCSV), Parameters.VISUM_CHARSET_NAME));

            bufferedWriter.write(ConnectionLeg.getHeaderString());
            bufferedWriter.newLine();
            int connectionIndex = 0;
            for (Connection aConnection : connections) {
                for (String line : aConnection.getStringPerLegList(connectionIndex)) {
                    bufferedWriter.write(line);
                    bufferedWriter.newLine();
                }
                connectionIndex += 1;
            }
            bufferedWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static <E, V> void addEntryToListPerEntry(Map<E, List<V>> listPerEntry, E key, V newEntry) {
        List<V> existingList = listPerEntry.get(key);
        if (existingList == null) {
            existingList = new ArrayList<>();
            listPerEntry.put(key, existingList);
        }
        existingList.add(newEntry);
    }
}
