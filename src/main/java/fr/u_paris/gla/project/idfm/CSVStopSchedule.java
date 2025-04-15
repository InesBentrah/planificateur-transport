package fr.u_paris.gla.project.idfm;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CSVStopSchedule {
    public static final int subwayTime = 6;
    public static final int tramTime = 8;
    public static final int busTime = 12;
    public static final int raillTime = 10;
    public static final int busTimeNight = 20;

    public List<String[]> segments;
    public List<String[]> scheduleSegments;
    public Map<String, List<LineStartStop>> startStops;

    public String LineId;
    public String stopName;



    public CSVStopSchedule(String LineId, String StopName) {
        this.segments = ScheduleDataProvider.getInstance().getSegments();
        this.scheduleSegments = ScheduleDataProvider.getInstance().getScheduleSegments();
        this.startStops = ScheduleDataProvider.getInstance().getStartStops();
        this.LineId = LineId;
        this.stopName = StopName;
    }


    public List<String[]> createStopScheduleLines(String LineId, String stopName){
        List<LineStartStop> list_startStop = startStops.get(LineId);
        List<String[]> lines = new ArrayList<>();
        if (list_startStop == null) {
            throw new IllegalArgumentException("No start stop found for line: " + LineId);
        }
        for (LineStartStop startStop : list_startStop) {
            if (startStop.getStartStopName().equals(stopName)) {
                Set<List<Integer>> bifurcations = startStop.getBifurcations();
                int adjustedTime= getAdjustedInterval(bifurcations.size(), startStop.getType());

                for (List<Integer> bifurcation : bifurcations) {
                    String[] line =new String[4];
                    line[0] = startStop.getLineName();
                    line[1] = bifurcation.toString();
                    line[2] = startStop.getStartStopName();
                    line[3] = String.valueOf(adjustedTime);
                    lines.add(line);
                }
                return lines;
            }
        }
        return lines;
    }
    /**
     * Adjusts the interval based on the number of bifurcations and the type of transport.
     *
     * @param bifurcations The number of bifurcations
     * @param type         The type of transport (subway, tram, bus, rail, bus_night)
     * @return The adjusted interval in minutes
     */

    public int getAdjustedInterval(int bifurcations, String type) {
        int baseTime;
        switch (type.toLowerCase()) {
            case "subway":
                baseTime = subwayTime;
                break;
            case "tram":
                baseTime = tramTime;
                break;
            case "bus":
                baseTime = busTime;
                break;
            case "rail":
                baseTime = raillTime;
                break;
            case "bus_night":
                baseTime = busTimeNight;
                break;
            default:
                throw new IllegalArgumentException("Unknown transport type: " + type);
        }

        double adjustedTime = baseTime / Math.pow(bifurcations, 0.5); // Faster drop

        adjustedTime = Math.max(adjustedTime, 2); // Min cap

        return (int) Math.floor(adjustedTime); // Round down
    }



}
