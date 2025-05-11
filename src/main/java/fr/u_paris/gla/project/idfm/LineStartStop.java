package fr.u_paris.gla.project.idfm;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import lombok.Getter;

/**
 * Classe représentant un départ de ligne avec ses bifurcations.
 */
@Getter
public class LineStartStop {
    /** Nom de la ligne.*/
    private String lineName;

    /** Ensemble des bifurcations associées.*/
    private Set<List<Integer>> bifurcations;

    /** Nom de l'arrêt de départ.*/
    private String startStopName;

    /** Type de la ligne.*/
    private String type;

    /** Identifiant de la ligne.*/
    private String LineId;

    /**
     * Constructeur de LineStartStop.
     * @param lineName Nom de la ligne
     * @param LineId Identifiant de la ligne
     * @param bifurcations Bifurcations
     * @param startStopName Nom de l'arrêt de départ
     * @param type Type de la ligne
     */
    public LineStartStop(String lineName, String LineId, Set<List<Integer>> bifurcations, String startStopName, String type) {
        this.lineName = lineName;
        this.bifurcations = bifurcations;
        this.startStopName = startStopName;
        this.type = type;
        this.LineId = LineId;
    }

    /**
     * Ajoute une bifurcation.
     * @param bifurcation Bifurcation à ajouter
     */
    public void addBifurcation(List<Integer> bifurcation) {
        this.bifurcations.add(bifurcation);
    }

    /**
     * Normalise une liste de bifurcations (retire les zéros).
     * @param bifurcations Liste à normaliser
     * @return Liste normalisée
     */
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