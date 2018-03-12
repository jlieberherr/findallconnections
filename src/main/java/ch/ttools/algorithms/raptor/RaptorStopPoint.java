package ch.ttools.algorithms.raptor;

import ch.ttools.datastructures.StopPoint;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Johannes Lieberherr on 12.03.2018.
 */
public class RaptorStopPoint {
    // static
    private final StopPoint stopPoint;
    private final List<RaptorRoute> stopPointRoutes;
    private final int transferTime;
    private List<Pair<RaptorStopPoint, Integer>> outgoingFootpaths = new ArrayList<>();

    // dynamic
    private int[] labelPerRound;
    private int[] hopInIndexPerRound;
    private int labelLocalPruning;


    public RaptorStopPoint(StopPoint stopPoint, List<RaptorRoute> stopPointRoutes, int transferTime) {
        this.stopPoint = stopPoint;
        this.stopPointRoutes = stopPointRoutes;
        this.transferTime = transferTime;
    }

    public StopPoint getStopPoint() {
        return stopPoint;
    }

    public List<RaptorRoute> getStopPointRoutes() {
        return stopPointRoutes;
    }

    public int getTransferTime() {
        return transferTime;
    }

    public void setOutgoingFootpath(Pair<RaptorStopPoint, Integer> outgoingFootpath) {
        this.outgoingFootpaths.add(outgoingFootpath);
    }

    public List<Pair<RaptorStopPoint, Integer>> getOutgoingFootpaths() {
        return outgoingFootpaths;
    }

    public void initRound(int i) {
        this.labelPerRound[i] = Integer.MAX_VALUE;
    }

    public void initGlobal(int nbRounds) {
        this.labelPerRound = new int[nbRounds];
        for (int k = 0; k < nbRounds; k++) {
            initRound(k);
        }
        this.labelLocalPruning = Integer.MAX_VALUE;
    }

    public void setLabelPerRound(int value, int round) {
        this.labelPerRound[round] = value;
    }

    public int getLabelPerRound(int k) {
        return labelPerRound[k];
    }

    public int getLabelLocalPruning() {
        return labelLocalPruning;
    }

    public void setLabelLocalPruning(int labelLocalPruning) {
        this.labelLocalPruning = labelLocalPruning;
    }

    public void setHopInIndexPerRound(int hopInIndex, int round) {
        this.hopInIndexPerRound[round] = hopInIndex;
    }

    public int getHopInIndexPerRound(int k) {
        return hopInIndexPerRound[k];
    }
}
