package fr.u_paris.gla.project.idfm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.Getter;
import org.jgrapht.Graph;
import org.jgrapht.alg.util.Pair;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;
import java.util.stream.Stream;

@Getter
public class IDFMNetworkDataService {
    private final Map<String, TraceEntry> traces;
    private final List<String[]> segments;
    private final Map<String, List<LineStartStop>> startStops;
    private final Map<String, Map<String, List<StopScheduleInfo>>> scheduleMap;
    private final Map<String, Set<StopLatitudeLongitude>> stopsLatitudeLongitude;
    private final Map<String, List<String[]>> segmentsByLine;
    private final Map<String, Graph<String, CustomWeightedEdge>> lineGraphs;
    private final List<String[]> linesSchedules;
    private final Map<String, List<Pair<List<Integer> ,Path>>> bifurcations;

    public IDFMNetworkDataService(Map<String, TraceEntry> traces) {
        this.traces = traces;
        CSVStreamProvider provider = new CSVStreamProvider(traces.values().iterator());
        Stream<String[]> stream = Stream.iterate(provider.next(),
                t -> provider.hasNext(), t -> provider.next());
        List<String[]> initialSegments = stream.toList();


        CSVBifurcationsProvider bifurcationsProvider = new CSVBifurcationsProvider(traces, initialSegments);
        bifurcationsProvider.getbifurcation();
        this.startStops = bifurcationsProvider.getStartStops();
        this.segments = bifurcationsProvider.updateStream();
        this.segmentsByLine = bifurcationsProvider.getSegmentsByLine();
        this.lineGraphs = bifurcationsProvider.getLineGraphs();
        this.stopsLatitudeLongitude = bifurcationsProvider.getStopsLatitudeLongitude();
        this.bifurcations = bifurcationsProvider.getBifurcations();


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

    public Set<List<String>> getUndirectedLinks(String lineId) {
        Set<List<String>> allLinks = new HashSet<>();

        if (lineId == null || !lineGraphs.containsKey(lineId)) {
            return allLinks;
        }

        Graph<String, CustomWeightedEdge> graph = lineGraphs.get(lineId);
        if (graph == null) {
            return allLinks;
        }

        for (CustomWeightedEdge edge : graph.edgeSet()) {
            String source = graph.getEdgeSource(edge);
            String target = graph.getEdgeTarget(edge);
            if (source == null || target == null) {
                continue;
            }

            List<String> link = source.compareTo(target) < 0
                    ? Arrays.asList(source, target)
                    : Arrays.asList(target, source);

            allLinks.add(link);
        }

        return allLinks;
    }
    /**
     * Returns a JSON object containing details of a specific line.
     *
     * @param lineId The ID of the line
     * @return A JSON object with line details
     */


    public ObjectNode getDetailsJson(String lineId) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        ObjectNode emptyObject = mapper.createObjectNode();

        if (lineId == null || !traces.containsKey(lineId)) {
            return emptyObject;
        }

        TraceEntry trace = traces.get(lineId);
        if (trace == null || trace.color == null || trace.lname == null || trace.getType() == null) {
            return emptyObject;
        }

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

        // Convert Map → ObjectNode directly
        return mapper.valueToTree(result);
    }
    /**
     * Returns a JSON object containing lines grouped by their type.
     *
     * @return A JSON object with lines grouped by type
     */
    public ObjectNode getLinesGroupedByType() {
        ObjectMapper mapper = new ObjectMapper();

        // This map will hold: type → (lineId → {name, color})
        Map<String, Map<String, Map<String, String>>> grouped = new HashMap<>();

        for (Map.Entry<String, TraceEntry> entry : traces.entrySet()) {
            String lineId = entry.getKey();
            TraceEntry trace = entry.getValue();
            if (trace != null) {
                String type = trace.getType();
                String name = trace.lname;
                String color = trace.color;

                Map<String, String> lineInfo = new HashMap<>();
                lineInfo.put("name", name);
                lineInfo.put("color", color);

                grouped.computeIfAbsent(type, k -> new HashMap<>());
                grouped.get(type).put(lineId, lineInfo);
            }
        }

        // Convert to ObjectNode JSON
        return mapper.valueToTree(grouped);
    }
}