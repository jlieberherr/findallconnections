package ch.ttools.raptor;

import ch.ttools.algorithms.raptor.RaptorRoute;
import ch.ttools.datastructures.Stop;
import ch.ttools.datastructures.StopPoint;
import ch.ttools.datastructures.Train;
import ch.ttools.datastructures.TrainSection;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Created by Johannes Lieberherr on 09.03.2018.
 */
public class SBBRaptorTest {
    @Test
    public void testTimeConsistenceOfRaptorRoute() {
        List<Train> trains = new ArrayList<>();
        Stop firstStop = new Stop(1, "1", "1");
        Stop secondStop = new Stop(2, "2", "2");
        Stop thirdStop = new Stop(3, "3", "3");

        StopPoint firstStopPoint = new StopPoint(1, "1", "1", firstStop);
        StopPoint secondStopPoint = new StopPoint(2, "2", "2", secondStop);
        StopPoint thirdStopPoint = new StopPoint(3, "3", "3", thirdStop);

        List<TrainSection> firstTrainSections = new ArrayList<>();
        Train firstTrain = new Train(1, "1", firstTrainSections);
        trains.add(firstTrain);
        firstTrainSections.add(new TrainSection(firstStopPoint, secondStopPoint, 10, 15, firstTrain));
        firstTrainSections.add(new TrainSection(secondStopPoint, thirdStopPoint, 16, 20, firstTrain));

        List<TrainSection> secondTrainSections = new ArrayList<>();
        Train secondTrain = new Train(2, "2", secondTrainSections);
        trains.add(secondTrain);
        secondTrainSections.add(new TrainSection(firstStopPoint, secondStopPoint, 12, 16, secondTrain));
        secondTrainSections.add(new TrainSection(secondStopPoint, thirdStopPoint, 18, 20, secondTrain));

        RaptorRoute raptorRoute = new RaptorRoute(1, trains);

        assertEquals(true, createTestRaptorRoute(
                10, 15, 16, 20, 12, 16, 18, 20).testTimeConsistency());
        assertEquals(false, createTestRaptorRoute(
                13, 15, 16, 20, 12, 16, 18, 20).testTimeConsistency());
        assertEquals(false, createTestRaptorRoute(
                10, 17, 18, 20, 12, 16, 18, 20).testTimeConsistency());
        assertEquals(true, createTestRaptorRoute(
                12, 16, 18, 20, 10, 15, 16, 20).testTimeConsistency());
        assertEquals(false, createTestRaptorRoute(
                12, 16, 18, 20, 13, 15, 16, 20).testTimeConsistency());
    }

    private static RaptorRoute createTestRaptorRoute(int dep1_1, int arr1_1, int dep1_2, int arr1_2,
                                                     int dep2_1, int arr2_1, int dep2_2, int arr2_2) {
        List<Train> trains = new ArrayList<>();
        Stop firstStop = new Stop(1, "1", "1");
        Stop secondStop = new Stop(2, "2", "2");
        Stop thirdStop = new Stop(3, "3", "3");

        StopPoint firstStopPoint = new StopPoint(1, "1", "1", firstStop);
        StopPoint secondStopPoint = new StopPoint(2, "2", "2", secondStop);
        StopPoint thirdStopPoint = new StopPoint(3, "3", "3", thirdStop);

        List<TrainSection> firstTrainSections = new ArrayList<>();
        Train firstTrain = new Train(1, "1", firstTrainSections);
        trains.add(firstTrain);
        firstTrainSections.add(new TrainSection(firstStopPoint, secondStopPoint, dep1_1, arr1_1, firstTrain));
        firstTrainSections.add(new TrainSection(secondStopPoint, thirdStopPoint, dep1_2, arr1_2, firstTrain));

        List<TrainSection> secondTrainSections = new ArrayList<>();
        Train secondTrain = new Train(2, "2", secondTrainSections);
        trains.add(secondTrain);
        secondTrainSections.add(new TrainSection(firstStopPoint, secondStopPoint, dep2_1, arr2_1, secondTrain));
        secondTrainSections.add(new TrainSection(secondStopPoint, thirdStopPoint, dep2_2, arr2_2, secondTrain));

        return new RaptorRoute(1, trains);
    }


}
