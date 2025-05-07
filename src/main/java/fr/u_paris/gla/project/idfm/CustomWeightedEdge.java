package fr.u_paris.gla.project.idfm;

import lombok.Getter;
import org.jgrapht.graph.DefaultEdge;
@Getter
public class CustomWeightedEdge extends DefaultEdge {

    private double timeWeight;
    private double bifurcationWeight;

    public CustomWeightedEdge() {
        super();  // optional, but clear
    }


    public CustomWeightedEdge(double timeWeight, double bifurcationWeight) {
        this.timeWeight = timeWeight;
        this.bifurcationWeight = bifurcationWeight;
    }

    public double getBifurcation() {
        return bifurcationWeight;
    }
    public void setBifurcation(double bifurcationWeight) {
        this.bifurcationWeight = bifurcationWeight;
    }

    public void setTime(double timeWeight) {
        this.timeWeight = timeWeight;
    }

    @Override
    public String toString() {
        return "(" + timeWeight + ", " + bifurcationWeight + ")";
    }
}