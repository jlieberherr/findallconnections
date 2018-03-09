package main.java.ch.ttools.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Johannes Lieberherr on 01.06.2017.
 */
public class TrialAndError {

    public static void main(String[] args) {

        List<Integer> firstList = new ArrayList<>();
        firstList.add(4);
        firstList.add(10);

        List<Integer> secondList = new ArrayList<>();
        secondList.add(4);
        secondList.add(10);

        List<Integer> thirdList = new ArrayList<>();
        thirdList.add(10);
        thirdList.add(4);

        System.out.println(firstList.equals(secondList));
        System.out.println(firstList.equals(thirdList));

//        String format = "%02d:%02d:%02d";
//        int seconds = 3 * 60 * 60 + 5 * 60 + 56;
//        int h = seconds / (60 * 60);
//        int m = (seconds - h * 60 * 60) / 60;
//        int s = (seconds - m * 60 - h * 60 * 60);
//        System.out.println(String.format(format, h, m, s));


//        Function<Integer, Boolean> aFunction;
//        aFunction = new Function<Integer, Boolean>() {
//            @Override
//            public Boolean apply(Integer integer) {
//                if (integer == 1) return true;
//                else return false;
//            }
//        };
//        System.out.println(aFunction.apply(8));
//        System.out.println(aFunction.apply(1));

//        String path = "D:/data/90_divers/000_findallconnections/Systemfahrplan30/SysFP_30_FPFE.att";
//        List<TrainSection> trainSections = StaticMethods.readTrainSectionsFromVisumAttributeFile(path);
//        System.out.println(trainSections.size());
//        System.out.println(trainSections.get(0).getDep());


//        Map<Stop, Map<Stop, ConnectionsPerFromToStop>> container;
//        container = new HashMap<>();
//        Stop aStop = new Stop(1, "1", "1");
//        Map<Stop, ConnectionsPerFromToStop> cons = container.get(aStop);
//        if (cons == null) {
//            System.out.println("leer");
//        }
    }
}
