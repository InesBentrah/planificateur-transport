package fr.u_paris.gla.project.idfm;
import fr.u_paris.gla.project.io.NetworkFormat;
import fr.u_paris.gla.project.io.ScheduleFormat;
import fr.u_paris.gla.project.utils.CSVTools;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jgrapht.*;
import org.jgrapht.alg.util.Pair;
import org.jgrapht.graph.*;


public final class CSVScheduleProvider {
    private final Map<String, TraceEntry> traces;
    private final List<String[]> segments;
    private final List<LineStartStop> startStops;
    private final Map<String, List<String[]>> segmentsByLine;
    private final Map<String, Graph<String, DefaultWeightedEdge>> lineGraphs;
    private final Map<String, List<Pair<String,String>>> startsendsByLine;




    public CSVScheduleProvider( Map<String, TraceEntry> traces , List<String[]> segments) {
        this.startsendsByLine = new HashMap<>();
        this.traces = traces;
        this.segments = segments;
        this.startStops = getStartStops();
        this.segmentsByLine = createSegmentsByLine();
        this.lineGraphs = createLineGraphs();

    }


//creation
    private Map<String, List<String[]>> createSegmentsByLine() {
        return segments.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        segment -> segment[NetworkFormat.LINE_INDEX]
                ));
    }

    //creation du graph pour chaque ligne

    private Map<String, Graph<String, DefaultWeightedEdge>> createLineGraphs() {
        Map<String, Graph<String, DefaultWeightedEdge>> graphs = new HashMap<>();

        segmentsByLine.forEach((lineId, lineSegments) -> {
            // Create weighted graph
            Graph<String, DefaultWeightedEdge> lineGraph =
                    new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);

            lineSegments.stream()
                    .filter(segment -> segment.length > NetworkFormat.STOP_INDEX + 1)
                    .forEach(segment -> {
                        String startStop = segment[NetworkFormat.START_INDEX];
                        String endStop = segment[NetworkFormat.STOP_INDEX];

                        // Add vertices
                        lineGraph.addVertex(startStop);
                        lineGraph.addVertex(endStop);

                        // Add edge and set weight to 0
                        DefaultWeightedEdge edge = lineGraph.addEdge(startStop, endStop);
                        if (edge != null) { // Edge was successfully added
                            lineGraph.setEdgeWeight(edge, 0.0);
                        }
                    });

            graphs.put(lineId, lineGraph);
        });

        return graphs;
    }

    public void getbifurcation(){
        for(String LineName :traces.keySet()){
            TraceEntry traceEntry = traces.get(LineName);
            List<Path> paths = traceEntry.getPaths();
            for (Path path : paths) {
                markBifurcations(traceEntry.lname, path);
            }
        }
    }
    public void printWeightedGraph(String lineName) {
        // Get the graph for the requested line
        Graph<String, DefaultWeightedEdge> graph = lineGraphs.get(lineName);
        if (graph == null) {
            System.out.println("No graph found for line: " + lineName);
            return;
        }

        System.out.println("\n--- Weighted Graph for Line " + lineName + " ---");

        // Print all vertices
        System.out.println("Stops (" + graph.vertexSet().size() + "):");
        for (String stop : graph.vertexSet()) {
            System.out.println("- " + stop);
        }

        // Print all edges with weights
        System.out.println("\nConnections (" + graph.edgeSet().size() + "):");
        for (DefaultWeightedEdge edge : graph.edgeSet()) {
            String from = graph.getEdgeSource(edge);
            String to = graph.getEdgeTarget(edge);
            double weight = graph.getEdgeWeight(edge);
            System.out.printf("%s -> %s (weight: %.0f)\n", from, to, weight);
        }

        System.out.println("----------------------------\n");
    }

    public void markBifurcations(String lineName, Path path) {
        // 1. Get the graph for this line
//        System.out.println(path.toString());
//        printWeightedGraph(lineName);
        Graph<String, DefaultWeightedEdge> graph = lineGraphs.get(lineName);
        if (graph == null) return;

        // 2. Go through each stop in the path
        for (int i = 0; i < path.getStops().size(); i++) {
            String currentStop = path.getStops().get(i).lname;

            // 3. Get previous stop (if exists)
            String previousStop = (i > 0) ? path.getStops().get(i-1).lname : null;

            // 4. Get all outgoing edges
            Set<DefaultWeightedEdge> edges = graph.outgoingEdgesOf(currentStop);

            // 5. Skip if no bifurcation (only 1 or 0 edges)
            if (edges.size() <= 1) continue;

            // 6. Find the highest existing weight
            int maxWeight = 0;
            for (DefaultWeightedEdge edge : edges) {
                double weight = graph.getEdgeWeight(edge);
                if (weight > maxWeight) {
                    maxWeight = (int) weight;
                }
            }

            // 7. Start numbering from max+1
            int nextWeight = maxWeight + 1;

            // 8. Assign weights to unweighted edges
            for (DefaultWeightedEdge edge : edges) {
                String nextStop = graph.getEdgeTarget(edge);

                // Skip backward edge
                if (previousStop != null && nextStop.equals(previousStop)) {
                    continue;
                }

                // Only assign if weight is 0
                if (graph.getEdgeWeight(edge) == 0) {
                    graph.setEdgeWeight(edge, nextWeight);
                    nextWeight++;
                }
            }
        }
    }


        public List<LineStartStop> getStartStops() {
        List<LineStartStop> result = new ArrayList<>();

        for (TraceEntry traceEntry : traces.values()) {
            List<Path> paths = traceEntry.getPaths();
            Set<Path> fullPaths = new HashSet<>(paths);

            // Filter out sub-paths
            for (Path currentPath : paths) {
                for (Path otherPath : paths) {
                    if (currentPath != otherPath && isSubPath(currentPath, otherPath)) {
                        fullPaths.remove(currentPath);
                        break;
                    }
                }
            }
//            if(traceEntry.lname.equals("7")){
//                System.out.println("Full paths for line " + traceEntry.lname + ": " + fullPaths);
//            }
            for (Path currentPath : fullPaths) {
                if(!this.startsendsByLine.containsKey(traceEntry.lname)){
                    this.startsendsByLine.put(traceEntry.lname, new ArrayList<>());
                }
                Pair<String,String> current_case = new Pair<>(currentPath.getStart().lname, currentPath.getEnd().lname);
                if(this.startsendsByLine.get(traceEntry.lname).equals(current_case)){
                    System.out.println("Found a case for " + current_case);
                }
            }


            // Collect unique start stops
            Set<StopEntry> startStops = fullPaths.stream()
                    .map(Path::getStart)
                    .collect(Collectors.toSet());

            // Convert to our structured format
            for (StopEntry stopEntry : startStops) {
                result.add(new LineStartStop(
                        traceEntry.lname,
                        stopEntry.lname,
                        traceEntry.getPaths().toString()
                ));
            }
        }

        return result;
    }



    // Helper method to check if path1 is a sub-path of path2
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

    public List<String[]> writeStartStopsToCSV() {
        List<LineStartStop> data = getStartStops();
        List<String[]> csvData = new ArrayList<>();
        csvData.add(new String[]{"Line Name", "Start Stop Name", "Type"});

        data.forEach(stop ->
                csvData.add(new String[]{stop.lineName(), stop.startStopName(), stop.type()})
        );

        return csvData;
    }

}
