package fr.u_paris.gla.project.idfm;
import lombok.Getter;

import java.time.LocalTime;
import java.util.*;

import fr.u_paris.gla.project.io.ScheduleFormat;


public class StopsScheduleGenerator {

    private static final int SUBWAY_TIME = 5;
    private static final int TRAM_TIME = 7;
    private static final int BUS_TIME = 12;
    private static final int RAIL_TIME = 10;
    private static final int BUS_NIGHT_TIME = 20;
    private final Map<String, List<LineStartStop>> startStops;
    @Getter
    private final Map<String, Map<String, List<StopScheduleInfo>>> scheduleMap = new HashMap<>();


    public StopsScheduleGenerator(IDFMNetworkDataService provider) {
        this.startStops = provider.getStartStops();
    }

    private static final Map<String, LocalTime> START_HOURS = new HashMap<>() {{
        put("subway", LocalTime.of(5, 30));
        put("tram", LocalTime.of(5, 0));
        put("bus", LocalTime.of(5, 0));
        put("rail", LocalTime.of(5, 0));
        put("bus_night", LocalTime.of(0, 30));
        put("funicular", LocalTime.of(9, 0));
    }};

    private static final Map<String, LocalTime> END_HOURS = new HashMap<>() {{
        put("subway", LocalTime.of(23, 30));
        put("tram", LocalTime.of(23, 30));
        put("bus", LocalTime.of(23, 0));
        put("rail", LocalTime.of(23, 30));
        put("bus_night", LocalTime.of(5, 30));
        put("funicular", LocalTime.of(20, 0));
    }};

    public List<String[]> createStopScheduleLines() {
        List<String[]> lines = new ArrayList<>();

        for (Map.Entry<String, List<LineStartStop>> entry : startStops.entrySet()) {
            List<LineStartStop> lineStartStops = entry.getValue();

            for (LineStartStop startStop : lineStartStops) {
                Set<List<Integer>> bifurcations = startStop.getBifurcations();
                String type = startStop.getType().toLowerCase();
                int adjustedTime = getAdjustedInterval(bifurcations.size(), type);

                LocalTime startHour = START_HOURS.getOrDefault(type, LocalTime.of(6, 0));
                LocalTime endHour = END_HOURS.getOrDefault(type, LocalTime.of(23, 0));
                String endHourFormatted = endHour.format(ScheduleFormat.getTimeFormatter());

                LocalTime currentStart = startHour;
                List<StopScheduleInfo> scheduleInfos = new ArrayList<>();

                for (List<Integer> bifurcation : bifurcations) {
                    String currentStartFormatted = currentStart.format(ScheduleFormat.getTimeFormatter());

                    lines.add(new String[]{
                            startStop.getLineName(),
                            bifurcation.toString(),
                            startStop.getStartStopName(),
                            String.valueOf(adjustedTime*bifurcations.size()),
                            currentStartFormatted,
                            endHourFormatted
                    });
                    scheduleInfos.add(new StopScheduleInfo(
                            bifurcation,
                            adjustedTime*bifurcations.size(),
                            currentStartFormatted,
                            endHourFormatted
                    ));


                    currentStart = currentStart.plusMinutes(adjustedTime);
                }
                scheduleMap
                        .computeIfAbsent(startStop.getLineId(), k -> new HashMap<>())
                        .put(startStop.getStartStopName(), scheduleInfos);
            }
        }

        return lines;
    }

    private int getAdjustedInterval(int bifurcationsCount, String type) {
        int baseTime = switch (type.toLowerCase()) {
            case "subway" -> SUBWAY_TIME;
            case "tram" -> TRAM_TIME;
            case "bus" -> BUS_TIME;
            case "rail" -> RAIL_TIME;
            case "bus_night" -> BUS_NIGHT_TIME;
            case "funicular" -> 10;
            default -> throw new IllegalArgumentException("Unknown transport type: " + type);
        };

        double adjusted = (double) baseTime / bifurcationsCount;
        return Math.max((int) Math.floor(adjusted), 1);
    }
}