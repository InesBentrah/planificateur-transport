package fr.u_paris.gla.project.idfm;

import java.util.List;

public class CSVStopSchedule {
    public static final int subwayTime = 5;
    public static final int tramTime = 7;
    public static final int busTime = 12;
    public static final int raillTime = 10;
    public static final int busTimeNight = 20;

    public final List<String[]> csvData;

    public CSVStopSchedule(List<String[]> csvData) {
        this.csvData = csvData;
    }
    public List<String[]> getRouteSegments() {
        return ScheduleDataProvider.getInstance().getSegments();
    }

    public List<String[]> getScheduleSegments() {
        return ScheduleDataProvider.getInstance().getScheduleSegments();
    }


}
