package fr.u_paris.gla.project.idfm;
import fr.u_paris.gla.project.io.NetworkFormat;

import java.util.*;
import java.util.stream.Collectors;

import fr.u_paris.gla.project.io.ScheduleFormat;
import lombok.Getter;
import org.jgrapht.*;
import org.jgrapht.alg.util.Pair;
import org.jgrapht.graph.*;


/**
 * Classe utilitaire pour gérer les bifurcations et graphes à partir de données CSV.
 */
@Getter
public final class CSVBifurcationsProvider {
    /** Map des traces par identifiant de ligne.*/
    private final Map<String, TraceEntry> traces;

    /** Liste des segments du réseau.*/
    private final List<String[]> segments;

    /** Map des arrêts de départ par ligne.*/
    private final Map<String, List<LineStartStop>> startStops;

    /** Map des segments groupés par ligne.*/
    private final Map<String, List<String[]>> segmentsByLine;

    /** Map des graphes par ligne.*/
    private final Map<String, Graph<String, CustomWeightedEdge>> lineGraphs;

    /** Map des arrêts (nom et coordonnées) par ligne.*/
    private final Map<String, Set<StopLatitudeLongitude>> stopsLatitudeLongitude;

    /** Map des bifurcations par ligne.*/
    private final Map<String, List<Pair<List<Integer>, Path>>> bifurcations;

    /** Map des couples (départ, arrivée) par ligne.*/
    private final Map<String, List<Pair<String, String>>> startsendsByLine;


    /**
     * Constructeur de CSVBifurcationsProvider.
     * @param traces Map des traces
     * @param segments Liste des segments
     */
    public CSVBifurcationsProvider(Map<String, TraceEntry> traces , List<String[]> segments) {
        this.startsendsByLine = new HashMap<>();
        this.stopsLatitudeLongitude = new HashMap<>();
        this.bifurcations = new HashMap<>();
        this.traces = traces;
        this.segments = segments;
        this.segmentsByLine = createSegmentsByLine();
        this.lineGraphs = createLineGraphs();
        this.startStops = new HashMap<>();

        generateStartStops();

    }


    /**
     * Crée les segments groupés par ligne.
     * @return Map des segments par ligne
     */
    private Map<String, List<String[]>> createSegmentsByLine() {
        return segments.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        segment -> segment[NetworkFormat.LINE_ID]
                ));
    }

    /**
     * Crée les graphes pour chaque ligne.
     * @return Map des graphes par ligne
     */
    private Map<String, Graph<String, CustomWeightedEdge>> createLineGraphs() {
        Map<String, Graph<String, CustomWeightedEdge>> graphs = new HashMap<>();

        segmentsByLine.forEach((lineId, lineSegments) -> {
            stopsLatitudeLongitude.put(lineId, new HashSet<>());
            Graph<String, CustomWeightedEdge> lineGraph = new DefaultDirectedWeightedGraph<>(CustomWeightedEdge.class);

            lineSegments.stream()
                    .filter(segment -> segment.length > NetworkFormat.STOP_INDEX + 1)
                    .forEach(segment -> {
                        String startStop = segment[NetworkFormat.START_INDEX];
                        String startStopLatLong = segment[NetworkFormat.START_INDEX+1];
                        StopLatitudeLongitude start = new StopLatitudeLongitude(startStop, startStopLatLong);

                        String endStop = segment[NetworkFormat.STOP_INDEX];
                        String endStopLatLong = segment[NetworkFormat.STOP_INDEX+1];
                        StopLatitudeLongitude end = new StopLatitudeLongitude(endStop, endStopLatLong);

                        stopsLatitudeLongitude.get(lineId).add(start);
                        stopsLatitudeLongitude.get(lineId).add(end);

                        lineGraph.addVertex(startStop);
                        lineGraph.addVertex(endStop);

                        double time = ScheduleFormat.convertToSeconds(segment[NetworkFormat.DURATION_INDEX]);
                        CustomWeightedEdge edge = lineGraph.addEdge(startStop, endStop);
                        if (edge != null) {
                            edge.setTime(time);
                            edge.setBifurcation(0);
                            // Also set the graph's edge weight if needed
                            lineGraph.setEdgeWeight(edge, 0);
                        }
                    });

            graphs.put(lineId, lineGraph);
        });

        return graphs;
    }

    /**
     * Met à jour les segments avec les variantes.
     * @return Liste des segments mise à jour
     */
    public List<String[]> updateStream(){
        for(String[] segment : segments){
            String lineId = segment[NetworkFormat.LINE_ID];
            String startStop = segment[NetworkFormat.START_INDEX];
            String endStop = segment[NetworkFormat.STOP_INDEX];

            // Add vertices
            Graph<String, CustomWeightedEdge> graph = lineGraphs.get(lineId);
            if(graph!=null){
                segment[NetworkFormat.VARIANT_INDEX]= (int) graph.getEdgeWeight(graph.getEdge(startStop,endStop)) + "";
            }

        }
        return this.segments;
    }

    /**
     * Calcule les bifurcations pour chaque ligne.
     */
    public void getbifurcation(){
        for(String LineID :traces.keySet()){
            TraceEntry traceEntry = traces.get(LineID);
            List<Path> paths = traceEntry.getPaths();
            List<Pair<List<Integer> ,Path>> bifurcation_lazy = new ArrayList<>();
            for (Path path : paths) {
                if(this.startsendsByLine.get(LineID) != null)
                    if(this.startsendsByLine.get(LineID).contains(new Pair<>(path.getStart().lname, path.getEnd().lname))){
                        for (LineStartStop lineStartStop : this.startStops.get(LineID) ) {
                            if(lineStartStop.getStartStopName().equals(path.getStart().lname)){
                                List<Integer> edgeWeights = markBifurcations(LineID, path);
                                edgeWeights = lineStartStop.normaliseBifurcations(edgeWeights);
                                lineStartStop.addBifurcation(edgeWeights);
                                bifurcation_lazy.add(new Pair<>(edgeWeights, path));

                            }
                        }
                    }
            }
            this.bifurcations.put(LineID, bifurcation_lazy);
        }
    }

    /**
     * Marque les bifurcations sur un chemin donné.
     * @param LineID Identifiant de la ligne
     * @param path Chemin
     * @return Liste des poids de bifurcation
     */
    public List<Integer> markBifurcations(String LineID, Path path) {
        // 1. Get the graph for this line
        // add so that the path has the first and the last stop as a startends by line
        List<Integer> edgeWeights = new ArrayList<>();
        Graph<String, CustomWeightedEdge> graph = lineGraphs.get(LineID);
        if (graph == null) return edgeWeights;
//        System.out.println(LineID + " " + path);

        // 2. Go through each stop in the path
        for (int i = 0; i < path.getStops().size(); i++) {

            String currentStop = path.getStops().get(i).lname;

            // 3. Get previous stop (if exists)
            String previousStop = (i > 0) ? path.getStops().get(i-1).lname : null;

            // 4. Get all outgoing edges
            Set<CustomWeightedEdge> edges = new HashSet<>(graph.outgoingEdgesOf(currentStop));

            // 5. Skip if no bifurcation (only 1 or 0 edges)
            if (edges.size() <= 1) continue;

            // 6. Find the highest existing weight
            int maxWeight = 0;
            Set<CustomWeightedEdge> edgesToRemove = new HashSet<>();
            for (CustomWeightedEdge edge : edges) {
                double weight = graph.getEdgeWeight(edge);
                String nextStop = graph.getEdgeTarget(edge);
                if (weight > maxWeight) {
                    maxWeight = (int) weight;
                }
                if (nextStop.equals(previousStop) && previousStop != null) {
                    edgesToRemove.add(edge);
                }
            }
            edges.removeAll(edgesToRemove);

            // 7. Start numbering from max+1
            int nextWeight = maxWeight + 1;
            if(edges.size()>=2){
                // 8. Assign weights to unweighted edges
                for (CustomWeightedEdge edge : edges) {
                        if (graph.getEdgeWeight(edge) == 0) {
                            graph.setEdgeWeight(edge, nextWeight);
                            edge.setBifurcation(nextWeight);
                            nextWeight++;
                        }
                }
            }
        }
        for (int i = 0; i < path.getStops().size() - 1; i++) {
            String currentStop = path.getStops().get(i).lname;
            String nextStop = path.getStops().get(i + 1).lname;

            CustomWeightedEdge edge = graph.getEdge(currentStop, nextStop);
            if (edge != null) {
                double weight = graph.getEdgeWeight(edge);
                edgeWeights.add((int) weight);
            } else {
                edgeWeights.add(-1);
            }
        }

        return edgeWeights;
    }

    /**
     * Génère les arrêts de départ pour chaque ligne.
     */
    public void generateStartStops() {
        for (TraceEntry traceEntry : traces.values()) {
            List<Path> paths = traceEntry.getPaths();
            Set<Path> fullPaths = new HashSet<>(paths);

            // Filter out sub-paths
            for (Path currentPath : paths) {
                for (Path otherPath : paths) {
                    if (!currentPath.equals(otherPath)  && isSubPath(currentPath, otherPath) ) {
                        if(fullPaths.size() > 1){
                            fullPaths.remove(currentPath);
                        }
                        break;
                    }
                }
            }
            for (Path currentPath : fullPaths) {
                if(!this.startsendsByLine.containsKey(traceEntry.id)){
                    this.startsendsByLine.put(traceEntry.id, new ArrayList<>());
                }
                Pair<String,String> current_case = new Pair<>(currentPath.getStart().lname, currentPath.getEnd().lname);
                if(!this.startsendsByLine.get(traceEntry.id).contains(current_case)){
                    this.startsendsByLine.get(traceEntry.id).add(current_case);
                }

            }
            // Collect unique start stops
            Set<StopEntry> startStops = fullPaths.stream()
                    .map(Path::getStart)
                    .collect(Collectors.toSet());

            List<LineStartStop> list = new ArrayList<>();

            for (StopEntry stopEntry : startStops) {
                list.add(new LineStartStop(
                        traceEntry.lname,
                        traceEntry.id,
                        new HashSet<>(),
                        stopEntry.lname,
                        traceEntry.getType()
                ));
            }
            this.startStops.put(traceEntry.id, list);
        }
    }

    /**
     * Vérifie si un chemin est un sous-chemin d'un autre.
     * @param path1 Chemin 1
     * @param path2 Chemin 2
     * @return true si path1 est un sous-chemin de path2
     */
    private static boolean isSubPath(Path path1, Path path2) {
        List<StopEntry> stops1 = path1.getStops();
        List<StopEntry> stops2 = path2.getStops();

        // A path can't be a sub-path of a shorter path
        if (stops1.size() > stops2.size()) {
            return false;
        }

        // Check all possible starting positions in path2
        for (int i = 0; i <= stops2.size() - stops1.size(); i++) {
            boolean match = true;
            for (int j = 0; j < stops1.size(); j++) {
                if (!stops1.get(j).equals(stops2.get(i + j))) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return true;
            }
        }
        return false;
    }

}
