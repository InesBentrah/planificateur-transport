package fr.u_paris.gla.project.idfm;

import lombok.Getter;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class ScheduleDataProvider {
    private static ScheduleDataProvider singleton = null;
    private List<String[]> segments;
    private Map<String, List<LineStartStop>> startStops;
    private Map<String, Map<String, StopScheduleInfo>> scheduleMap;
    @Getter
    private  Map<String, List<String[]>> segmentsByLine;
    @Getter
    private  Map<String, Graph<String, DefaultWeightedEdge>> lineGraphs;
    private List<String[]> lines;

    // Private lightweight constructor
    private ScheduleDataProvider() {
    }

    // Refactored build logic that was originally in the constructor
    private void build(Map<String, TraceEntry> traces) {
        CSVStreamProvider provider = new CSVStreamProvider(traces.values().iterator());
        Stream<String[]> stream = Stream.iterate(provider.next(),
                t -> provider.hasNext(), t -> provider.next());
        List<String[]> initialSegments = stream.toList();

        CSVScheduleProvider scheduleProvider = new CSVScheduleProvider(traces, initialSegments);
        scheduleProvider.getbifurcation();
        this.startStops = scheduleProvider.getStartStops();
        this.segments = scheduleProvider.updateStream();
        this.segmentsByLine = scheduleProvider.getSegmentsByLine();
        this.lineGraphs = scheduleProvider.getLineGraphs();

        StopsScheduleGen schedule = new StopsScheduleGen(); // Will now be safe
        this.lines = schedule.createStopScheduleLines();
        this.scheduleMap = schedule.getScheduleMap();
    }

    // Modified initialize method to safely construct the singleton
    public static void initialize(Map<String, TraceEntry> traces) {
        if (singleton == null) {
            singleton = new ScheduleDataProvider(); // create object first
            singleton.build(traces);                // then populate it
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

    public Map<String, Map<String, StopScheduleInfo>> getScheduleMap() {
        return scheduleMap;
    }

    public List<String[]> getLines() {
        return lines;
    }
}