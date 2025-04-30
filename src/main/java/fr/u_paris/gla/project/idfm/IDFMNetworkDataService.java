package fr.u_paris.gla.project.idfm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.Getter;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;
import java.util.stream.Stream;

@Getter
public class IDFMNetworkDataService {
    private final Map<String, TraceEntry> traces;
    private final List<String[]> segments;
    private final Map<String, List<LineStartStop>> startStops;
    private final Map<String, Map<String, StopScheduleInfo>> scheduleMap;
    private final Map<String, Set<StopLatitudeLongitude>> stopsLatitudeLongitude;
    private final Map<String, List<String[]>> segmentsByLine;
    private final Map<String, Graph<String, DefaultWeightedEdge>> lineGraphs;
    private final List<String[]> linesSchedules;

    public IDFMNetworkDataService(Map<String, TraceEntry> traces) {
        this.traces = traces;
        CSVStreamProvider provider = new CSVStreamProvider(traces.values().iterator());
        Stream<String[]> stream = Stream.iterate(provider.next(),
                t -> provider.hasNext(), t -> provider.next());
        List<String[]> initialSegments = stream.toList();

        CSVBifurcationsProvider scheduleProvider = new CSVBifurcationsProvider(traces, initialSegments);
        scheduleProvider.getbifurcation();
        this.startStops = scheduleProvider.getStartStops();
        this.segments = scheduleProvider.updateStream();
        this.segmentsByLine = scheduleProvider.getSegmentsByLine();
        this.lineGraphs = scheduleProvider.getLineGraphs();
        this.stopsLatitudeLongitude = scheduleProvider.getStopsLatitudeLongitude();

        StopsScheduleGenerator schedule = new StopsScheduleGenerator(this);
        this.linesSchedules = schedule.createStopScheduleLines();
        this.scheduleMap = schedule.getScheduleMap();
    }
    /**
     * Returns a set of undirected links for a given line ID.
     *
     * @param lineId The ID of the line
     * @return A set of undirected links
     */

    public Set<String> getUndirectedLinks(String lineId) {
        Set<String> allLinks = new HashSet<>();

        if (lineId == null || !lineGraphs.containsKey(lineId)) {
            return allLinks;
        }

        Graph<String, DefaultWeightedEdge> graph = lineGraphs.get(lineId);
        if (graph == null) {
            return allLinks;
        }

        for (DefaultWeightedEdge edge : graph.edgeSet()) {
            String source = graph.getEdgeSource(edge);
            String target = graph.getEdgeTarget(edge);
            if (source == null || target == null) {
                continue;
            }

            // Create normalized link representation
            String link = source.compareTo(target) < 0
                    ? source + "-" + target
                    : target + "-" + source;
            allLinks.add(link);
        }

        return allLinks;
    }
    /**
     * Returns the details of a line in JSON format.
     *
     * @param lineId The ID of the line
     * @return A JSON string containing the details of the line
     */

    public String getDetailsJson(String lineId) {
        if (lineId == null || !traces.containsKey(lineId)) {
            return "{}";
        }

        TraceEntry trace = traces.get(lineId);
        if (trace == null || trace.color == null || trace.lname == null || trace.getType() == null) {
            return "{}";
        }

        // Build stops map
        Map<String, Object> stopsMap = new LinkedHashMap<>();
        Set<StopLatitudeLongitude> stopList = stopsLatitudeLongitude.get(lineId);
        if (stopList != null) {
            for (StopLatitudeLongitude stop : stopList) {
                if (stop != null && stop.name() != null) {
                    Map<String, String> stopInfo = new HashMap<>();
                    stopInfo.put("name", stop.name());
                    stopInfo.put("lat", String.valueOf(stop.getLatitude()));
                    stopInfo.put("long", String.valueOf(stop.getLongitude()));
                    stopsMap.put(stop.name(), stopInfo);
                }
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", trace.lname);
        result.put("color", trace.color);
        result.put("type", trace.getType());
        result.put("stops", stopsMap);
        result.put("graph", new ArrayList<>(getUndirectedLinks(lineId)));

        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT); // pretty print
            return mapper.writeValueAsString(result);
        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }
}