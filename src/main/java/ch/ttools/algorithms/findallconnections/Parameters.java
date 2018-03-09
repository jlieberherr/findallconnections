package main.java.ch.ttools.algorithms.findallconnections;

/**
 * Created by jlie on 02.06.2017.
 */
public class Parameters {
    public static final int MAX_NB_TRANSFERS = 5;
    public final static double FACTOR_JOURNEYTIME = 2.0;
    public final static double CONST_JOURNEYTIME = 21 * 60; // in seconds
    public final static int DIFF_NB_TRANSFERS = 3;
    public final static boolean DO_NOT_DOMINATE_DIRECT_CONNECTIONS = true;
    public final static int MAX_WAITING_TIME = 2 * 60 * 60; // in seconds

    public final static String OUT_DELIMITER = ";";

    public final static int NB_HEADER_LINES_VISUM_ATTRIBUTEFILES = 13;
    public final static String VISUM_DELIMITER = "\t";
    public final static String VISUM_CHARSET_NAME = "Cp1252";

}
