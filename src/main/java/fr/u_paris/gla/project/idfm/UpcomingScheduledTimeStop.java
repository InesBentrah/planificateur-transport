package fr.u_paris.gla.project.idfm;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;

import javax.sound.sampled.Line;
import java.nio.file.LinkOption;
import java.util.*;

public class UpcomingScheduledTimeStop {
    public static void calculateUpcomingScheduledTimeStop(IDFMNetworkDataService provider,String lineId, String originalStop,String nextStop, Date date){
        Map<String, Graph<String, DefaultWeightedEdge>> lineGraphs = provider.getLineGraphs();
        Graph<String, DefaultWeightedEdge> lineGraph = lineGraphs.get(lineId);

        Map<String, Set<Path>> pathsByLine = provider.getPathsByLine();
        Set<Path> paths = pathsByLine.get(lineId);


        Map<String, List<LineStartStop>> startStops = provider.getStartStops();
        List<LineStartStop> startStopList = startStops.get(lineId);
        List<LineStartStop> usefulStartstops = new ArrayList<>();
        for (LineStartStop startStop : startStopList){
            for (List<Integer> bifurcation : startStop.getBifurcations()){
                List bifurcationList = new ArrayList<>(bifurcation);

            }
            for(DefaultWeightedEdge edge : lineGraph.outgoingEdgesOf(startStop.getStartStopName())){
                String target = lineGraph.getEdgeTarget(edge);
                if (target.equals(originalStop)){
                    usefulStartstops.add(startStop);
                }
            }
            // loop threw the graph or somehting better idk starting with startstop
            // if originalStop for the firs occurence of original stop the next stop is nextStop add the stratstop to the list and break the loop
            startStop.getStartStopName();
        }

    }



}
