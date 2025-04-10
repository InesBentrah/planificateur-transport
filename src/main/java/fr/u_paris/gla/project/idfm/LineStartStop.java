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

    public LineStartStop(String lineName, Set<List<Integer>> bifurcations, String startStopName, String type) {
        this.lineName = lineName;
        this.bifurcations = bifurcations;
        this.startStopName = startStopName;
        this.type = type;
    }

    // Getters
    public String getLineName() {
        return lineName;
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