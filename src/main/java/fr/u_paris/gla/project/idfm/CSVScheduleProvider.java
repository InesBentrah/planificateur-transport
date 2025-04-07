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
    private String currentLine;
    private String currentStopName;



    public CSVScheduleProvider( Map<String, TraceEntry> traces , List<String[]> segments) {
        this.startsendsByLine = new HashMap<>();
        this.currentLine = "";
        this.currentStopName = "";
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

    public List<List<String>> bifurcation(String lineName, Path path) {
        currentStopName= path.getStart().toString();
        currentLine = lineName;
        Graph<String, DefaultWeightedEdge> lineGraph = lineGraphs.get(lineName);
        if (lineGraph == null || !lineGraph.containsVertex(currentStopName)) {
            return Collections.emptyList();
        }


        //currentPath
        Set<String> visited = new HashSet<>();

        search(lineGraph, path, currentStopName, visited);

        return Collections.emptyList();
    }

    private void search(Graph<String, DefaultWeightedEdge> graph,
                     Path path,
                     String currentStop,
                     Set<String> visited) {
        visited.add(currentStop);
        for (int i =0; i< path.size(); i++){
            if(path.get(i).toString().equals(currentStop)){
                if (graph.outgoingEdgesOf(currentStop).size() > 2) {
                    int count = 1;
                    for (DefaultWeightedEdge edge : graph.outgoingEdgesOf(currentStop)) {
                        if (!currentStop.equals(graph.getEdgeTarget(edge)) && graph.getEdgeWeight(edge) == 0.0) {
                            graph.setEdgeWeight(edge, count);
                            count++;
                        }
                        if(graph.getEdgeTarget(edge).equals(path.get(i+1).toString()) && i<path.size()){
                            currentStop = graph.getEdgeTarget(edge);
                        }
                    }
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
