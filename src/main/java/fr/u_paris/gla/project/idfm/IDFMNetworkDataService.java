package fr.u_paris.gla.project.idfm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.u_paris.gla.project.graph.Stop;
import fr.u_paris.gla.project.io.NetworkFormat;
import lombok.Getter;
import org.jgrapht.Graph;
import org.jgrapht.Graphs;
import org.jgrapht.alg.util.Pair;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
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



//
    public Set<List<String>> getUndirectedLinks(String lineId) {
        Set<List<String>> allLinks = new HashSet<>();

        if (lineId == null || !lineGraphs.containsKey(lineId)) {
            return allLinks;
        }

        Graph<String, CustomWeightedEdge> originalGraph = lineGraphs.get(lineId);
        if (originalGraph == null) {
            return allLinks;
        }
        Graph<String, CustomWeightedEdge> copiedGraph = copyGraph(originalGraph);

        removeDetours(copiedGraph);

        for (CustomWeightedEdge edge : copiedGraph.edgeSet()) {
            String source = copiedGraph.getEdgeSource(edge);
            String target = copiedGraph.getEdgeTarget(edge);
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

    private Graph<String, CustomWeightedEdge> copyGraph(Graph<String, CustomWeightedEdge> originalGraph) {
        Graph<String, CustomWeightedEdge> copiedGraph = new DefaultDirectedWeightedGraph<>(CustomWeightedEdge.class);


        for (String vertex : originalGraph.vertexSet()) {
            copiedGraph.addVertex(vertex);
        }

        for (CustomWeightedEdge edge : originalGraph.edgeSet()) {
            String source = originalGraph.getEdgeSource(edge);
            String target = originalGraph.getEdgeTarget(edge);
            CustomWeightedEdge newEdge = copiedGraph.addEdge(source, target);

            if (newEdge != null) {
                copiedGraph.setEdgeWeight(newEdge, originalGraph.getEdgeWeight(edge));
            }
        }

        return copiedGraph;
    }

    private void removeDetours(Graph<String, CustomWeightedEdge> graph) {
        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();
        Set<CustomWeightedEdge> edgesToRemove = new HashSet<>();


        String startNode = graph.vertexSet().iterator().next();
        dfsRemoveDetours(graph, startNode, visited, parent, edgesToRemove);


        for (CustomWeightedEdge edge : edgesToRemove) {
            graph.removeEdge(edge);
        }
    }

    private void dfsRemoveDetours(Graph<String, CustomWeightedEdge> graph, String current,
                                  Set<String> visited, Map<String, String> parent,
                                  Set<CustomWeightedEdge> edgesToRemove) {
        visited.add(current);

        for (CustomWeightedEdge edge : graph.edgesOf(current)) {
            String neighbor = Graphs.getOppositeVertex(graph, edge, current);

            if (!visited.contains(neighbor)) {
                parent.put(neighbor, current);
                dfsRemoveDetours(graph, neighbor, visited, parent, edgesToRemove);
            } else if (!neighbor.equals(parent.get(current))) {
                // Cycle détecté (raccourci), on marque l’arête à supprimer
                edgesToRemove.add(edge);
            }
        }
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

//    /**
//     * Removes cycles from the graph by identifying and removing shortcut edges.
//     * A shortcut edge is one that creates a cycle while connecting nodes that are
//     * already connected through a longer path.
//     *
//     * @param lineId The ID of the line graph to process
//     * @return Set of edges that were removed from the graph
//     */
//    public Set<List<String>> removeShortcutEdges(String lineId) {
//        Set<List<String>> removedEdges = new HashSet<>();
//
//        if (lineId == null || !lineGraphs.containsKey(lineId)) {
//            return removedEdges;
//        }
//
//        Graph<String, CustomWeightedEdge> graph = lineGraphs.get(lineId);
//        if (graph == null) {
//            return removedEdges;
//        }
//
//        // Create a copy of the graph that we can modify
//        Set<CustomWeightedEdge> edges = new HashSet<>(graph.edgeSet());
//
//        // For each edge, check if removing it would still allow all nodes to be connected
//        for (CustomWeightedEdge edge : edges) {
//            String source = graph.getEdgeSource(edge);
//            String target = graph.getEdgeTarget(edge);
//
//            // Skip if source or target is null
//            if (source == null || target == null) {
//                continue;
//            }
//
//            // Temporarily remove the edge
//            graph.removeEdge(edge);
//
//            // Check if there is still a path from source to target
//            List<String> path = findPath(graph, source, target);
//
//            if (path != null && path.size() > 2) {
//                // A path exists without this edge and it's longer than a direct connection
//                // (path.size() > 2 means there are intermediate nodes)
//                List<String> removedEdge = source.compareTo(target) < 0
//                        ? Arrays.asList(source, target)
//                        : Arrays.asList(target, source);
//                removedEdges.add(removedEdge);
//            } else {
//                // No alternative path exists, so add the edge back
//                graph.addEdge(source, target);
//
//            }
//        }
//
//        return removedEdges;
//    }
//
//    /**
//     * Finds a path between two nodes in the graph using BFS.
//     *
//     * @param graph The graph to search
//     * @param start The starting node
//     * @param end The ending node
//     * @return A list of nodes forming a path from start to end, or null if no path exists
//     */
//    private List<String> findPath(Graph<String, CustomWeightedEdge> graph, String start, String end) {
//        if (start.equals(end)) {
//            return Arrays.asList(start);
//        }
//
//        Queue<String> queue = new LinkedList<>();
//        Map<String, String> parentMap = new HashMap<>();
//        Set<String> visited = new HashSet<>();
//
//        queue.add(start);
//        visited.add(start);
//
//        while (!queue.isEmpty()) {
//            String current = queue.poll();
//
//            for (CustomWeightedEdge edge : graph.edgesOf(current)) {
//                String neighbor = graph.getEdgeSource(edge).equals(current)
//                        ? graph.getEdgeTarget(edge)
//                        : graph.getEdgeSource(edge);
//
//                if (!visited.contains(neighbor)) {
//                    visited.add(neighbor);
//                    parentMap.put(neighbor, current);
//                    queue.add(neighbor);
//
//                    if (neighbor.equals(end)) {
//                        // Found the end, reconstruct path
//                        List<String> path = new ArrayList<>();
//                        String node = end;
//
//                        while (node != null) {
//                            path.add(0, node);
//                            node = parentMap.get(node);
//                        }
//
//                        return path;
//                    }
//                }
//            }
//        }
//
//        // No path found
//        return null;
//    }
//
//    /**
//     * Gets the set of undirected links after removing shortcut edges.
//     *
//     * @param lineId The ID of the line graph to process
//     * @return Set of undirected links with shortcut edges removed
//     */
//    public Set<List<String>> getUndirectedLinksWithoutShortcuts(String lineId) {
//        // First remove the shortcut edges
//        removeShortcutEdges(lineId);
//
//        // Then get the remaining edges
//        return getUndirectedLinks(lineId);
//    }
//
//    public Set<List<String>> getUndirectedLinks(String lineId) {
//        Set<List<String>> allLinks = new HashSet<>();
//
//        if (lineId == null || !lineGraphs.containsKey(lineId)) {
//            return allLinks;
//        }
//
//        Graph<String, CustomWeightedEdge> graph = lineGraphs.get(lineId);
//        if (graph == null) {
//            return allLinks;
//        }
//
//        for (CustomWeightedEdge edge : graph.edgeSet()) {
//            String source = graph.getEdgeSource(edge);
//            String target = graph.getEdgeTarget(edge);
//            if (source == null || target == null) {
//                continue;
//            }
//
//            List<String> link = source.compareTo(target) < 0
//                    ? Arrays.asList(source, target)
//                    : Arrays.asList(target, source);
//
//            allLinks.add(link);
//        }
//
//        return allLinks;
//    }
}