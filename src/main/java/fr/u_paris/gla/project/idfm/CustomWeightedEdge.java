package fr.u_paris.gla.project.idfm;

import lombok.Getter;
import org.jgrapht.graph.DefaultEdge;

/**
 * Classe représentant une arête pondérée personnalisée pour un graphe.
 */
@Getter
public class CustomWeightedEdge extends DefaultEdge {

    /** Poids du temps associé à l'arête.*/
    private double timeWeight;

    /** Poids de bifurcation associé à l'arête.*/
    private double bifurcationWeight;

    /**
     * Constructeur par défaut.
     */
    public CustomWeightedEdge() {
        super();
    }

    /**
     * Constructeur avec poids.
     * @param timeWeight Poids du temps
     * @param bifurcationWeight Poids de bifurcation
     */
    public CustomWeightedEdge(double timeWeight, double bifurcationWeight) {
        this.timeWeight = timeWeight;
        this.bifurcationWeight = bifurcationWeight;
    }

    /**
     * Retourne le poids de bifurcation.
     * @return Poids de bifurcation
     */
    public double getBifurcation() {
        return bifurcationWeight;
    }

    /**
     * Définit le poids de bifurcation.
     * @param bifurcationWeight Poids de bifurcation
     */
    public void setBifurcation(double bifurcationWeight) {
        this.bifurcationWeight = bifurcationWeight;
    }

    /**
     * Définit le poids du temps.
     * @param timeWeight Poids du temps
     */
    public void setTime(double timeWeight) {
        this.timeWeight = timeWeight;
    }

    /**
     * Retourne une représentation textuelle de l'arête.
     * @return Chaîne de caractères
     */
    @Override
    public String toString() {
        return "(" + timeWeight + ", " + bifurcationWeight + ")";
    }
}