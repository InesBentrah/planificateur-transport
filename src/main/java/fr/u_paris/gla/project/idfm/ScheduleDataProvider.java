package fr.u_paris.gla.project.idfm;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;


public class ScheduleDataProvider {
    private static ScheduleDataProvider singleton = null;
    private static List<String[]> segments = null;
    private static Map<String,List<LineStartStop>> startStops = null;

    private ScheduleDataProvider(Map<String, TraceEntry> traces) {
        CSVStreamProvider provider = new CSVStreamProvider(traces.values().iterator());
        Stream<String[]> stream = Stream.iterate(provider.next(),
                t -> provider.hasNext(), t -> provider.next());
        segments = stream.toList();
        for(String[] segment : segments) {
            if (segment[8].equals("IDFM:C00799")) {
                System.out.println("IDFM:C00799");
                System.out.println(Arrays.toString(segment));
            }
        }

        CSVScheduleProvider scheduleProvider = new CSVScheduleProvider(traces, segments);
        scheduleProvider.getbifurcation();
        startStops = scheduleProvider.getStartStops();
        segments = scheduleProvider.updateStream();
    }

    public static void initialize(Map<String, TraceEntry> traces) {
        if (singleton == null) {
            singleton = new ScheduleDataProvider(traces);
        }
    }

    public static ScheduleDataProvider getInstance() {
        if (singleton == null) {
            throw new IllegalStateException("ScheduleDataProvider must be initialized first");
        }
        return singleton;
    }

    public List<String[]> getSegments() {
        return segments;
    }

    public Map<String, List<LineStartStop>> getStartStops() {
        return startStops;
    }

}