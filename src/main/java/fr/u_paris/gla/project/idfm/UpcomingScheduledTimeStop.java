package fr.u_paris.gla.project.idfm;

import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class UpcomingScheduledTimeStop {
    public static void calculateUpcomingScheduledTimeStop(String lineId, String stopName, Date date){
        Map<String, Graph<String, DefaultWeightedEdge>> lineGraphs = ScheduleDataProvider.getInstance().getLineGraphs();
        Map<String, List<String[]>> segmentsByLine = ScheduleDataProvider.getInstance().getSegmentsByLine();
        Map<String, List<LineStartStop>> startStops = ScheduleDataProvider.getInstance().getStartStops();
        // for each of the linestartstops start the g
        Graph<String, DefaultWeightedEdge> lineGraph = lineGraphs.get(lineId);

        // return stopName for every bifurcation List<date>


    }
    public static void calculateTimeFromStartToStop(String startStopName , String stopName){
        //generate the lines from the graph with the bifurcation and stops names starting from the startStopName and ending with stopname
        //from the lines generated earlier get the matching time by stopsnames and bifurcations and add them together andth
    }


}
