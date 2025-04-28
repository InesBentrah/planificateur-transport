package fr.u_paris.gla.project.idfm;

import lombok.Getter;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Getter
public class IDFMNetworkDataService {
    private final Map<String, TraceEntry> traces;
    private final List<String[]> segments;
    private final Map<String, List<LineStartStop>> startStops;
    private final Map<String, Map<String, StopScheduleInfo>> scheduleMap;
    private final Map<String, List<String[]>> segmentsByLine;
    private final Map<String, Graph<String, DefaultWeightedEdge>> lineGraphs;
    private final List<String[]> lines;

    public IDFMNetworkDataService(Map<String, TraceEntry> traces) {
        this.traces = traces;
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

        StopsScheduleGen schedule = new StopsScheduleGen(this);
        this.lines = schedule.createStopScheduleLines();
        this.scheduleMap = schedule.getScheduleMap();
    }
}