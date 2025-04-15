package fr.u_paris.gla.project.idfm;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class LineStartStop {
    private  String lineName;
    private Set<List<Integer>> bifurcations;
    private  String startStopName;
    private  String type;
    private  String LineId;

    public LineStartStop(String lineName, String LineId, Set<List<Integer>> bifurcations, String startStopName, String type) {
        this.lineName = lineName;
        this.bifurcations = bifurcations;
        this.startStopName = startStopName;
        this.type = type;
        this.LineId = LineId;
    }

    // Getters
    public String getLineName() {
        return lineName;
    }
    public String getLineId() {
        return LineId;
    }

    public Set<List<Integer>> getBifurcations() {
        return bifurcations;
    }

    public String getStartStopName() {
        return startStopName;
    }

    public String getType() {
        return type;
    }
    public void addBifurcation(List<Integer> bifurcation) {
        bifurcation = normaliseBifurcations(bifurcation);
        this.bifurcations.add(bifurcation);
    }
    public List<Integer> normaliseBifurcations(List<Integer> bifurcations) {
        List<Integer> normalised = new ArrayList<>();
        for (Integer weight :bifurcations){
            if (!weight.equals(0)) {
                normalised.add(weight);
            }
        }
        return normalised;
    }
}