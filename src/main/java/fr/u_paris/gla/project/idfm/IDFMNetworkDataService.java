package fr.u_paris.gla.project.idfm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.Getter;
import org.jgrapht.Graph;
import org.jgrapht.alg.util.Pair;
import java.util.*;
import java.util.stream.Stream;

/**
 * Service pour la gestion des données du réseau IDFM.
 */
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

    /**
     * Constructeur de IDFMNetworkDataService.
     * @param traces Map des traces
     */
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
     * Supprime les arêtes raccourcies d'une ligne.
     * @param lineId Identifiant de la ligne
     * @return Ensemble des arêtes supprimées
     */
    public Set<List<String>> removeShortcutEdges(String lineId) {
        Set<List<String>> removedEdges = new HashSet<>();

        if (lineId == null || !lineGraphs.containsKey(lineId)) {
            return removedEdges;
        }

        Graph<String, CustomWeightedEdge> graph = lineGraphs.get(lineId);
        if (graph == null) {
            return removedEdges;
        }

        // Create a copy of the graph that we can modify
        Set<CustomWeightedEdge> edges = new HashSet<>(graph.edgeSet());

        // For each edge, check if removing it would still allow all nodes to be connected
        for (CustomWeightedEdge edge : edges) {
            String source = graph.getEdgeSource(edge);
            String target = graph.getEdgeTarget(edge);

            // Skip if source or target is null
            if (source == null || target == null) {
                continue;
            }

            // Temporarily remove the edge
            graph.removeEdge(edge);

            // Check if there is still a path from source to target
            List<String> path = findPath(graph, source, target);

            if (path != null && path.size() > 2) {
                // A path exists without this edge and it's longer than a direct connection
                // (path.size() > 2 means there are intermediate nodes)
                List<String> removedEdge = source.compareTo(target) < 0
                        ? Arrays.asList(source, target)
                        : Arrays.asList(target, source);
                removedEdges.add(removedEdge);
            } else {
                // No alternative path exists, so add the edge back
                graph.addEdge(source, target);
                // If we need to restore the edge weight:
                // double weight = edge.getWeight();
                // graph.setEdgeWeight(graph.getEdge(source, target), weight);
            }
        }

        return removedEdges;
    }

    /**
     * Cherche un chemin entre deux noeuds dans le graphe.
     * @param graph Graphe
     * @param start Noeud de départ
     * @param end Noeud d'arrivée
     * @return Liste des noeuds du chemin ou null
     */
    private List<String> findPath(Graph<String, CustomWeightedEdge> graph, String start, String end) {
        if (start.equals(end)) {
            return Arrays.asList(start);
        }

        Queue<String> queue = new LinkedList<>();
        Map<String, String> parentMap = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            for (CustomWeightedEdge edge : graph.edgesOf(current)) {
                String neighbor = graph.getEdgeSource(edge).equals(current)
                        ? graph.getEdgeTarget(edge)
                        : graph.getEdgeSource(edge);

                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.add(neighbor);

                    if (neighbor.equals(end)) {
                        // Found the end, reconstruct path
                        List<String> path = new ArrayList<>();
                        String node = end;

                        while (node != null) {
                            path.add(0, node);
                            node = parentMap.get(node);
                        }

                        return path;
                    }
                }
            }
        }

        // No path found
        return null;
    }

    /**
     * Retourne les liens non orientés sans raccourcis pour une ligne.
     * @param lineId Identifiant de la ligne
     * @return Ensemble des liens
     */
    public Set<List<String>> getUndirectedLinksWithoutShortcuts(String lineId) {
        // First remove the shortcut edges
        removeShortcutEdges(lineId);
        // Then get the remaining edges
        return getUndirectedLinks(lineId);
    }

    /**
     * Retourne tous les liens non orientés pour une ligne.
     * @param lineId Identifiant de la ligne
     * @return Ensemble des liens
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
     * Retourne un objet JSON avec les détails d'une ligne.
     * @param lineId Identifiant de la ligne
     * @return Objet JSON avec les détails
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
        result.put("graph", new ArrayList<>(getUndirectedLinksWithoutShortcuts(lineId)));

        // Convert Map → ObjectNode directly
        return mapper.valueToTree(result);
    }

    /**
     * Retourne un objet JSON avec les lignes groupées par type.
     * @return Objet JSON groupé par type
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