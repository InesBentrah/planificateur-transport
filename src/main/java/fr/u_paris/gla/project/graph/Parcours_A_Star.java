package fr.u_paris.gla.project.graph;

import java.util.*;

import fr.u_paris.gla.project.utils.GPS;

/**
 * Classe pour l'algorithme de parcours A* sur le graphe.
 */
public class Parcours_A_Star extends Parcours {

    /**
     * Constructeur de Parcours_A_Star.
     * @param embeddedNeo4j Base de données Neo4j
     * @param stopServices Services des arrêts
     */
    public Parcours_A_Star(EmbeddedNeo4j embeddedNeo4j, StopServices stopServices) { super(embeddedNeo4j, stopServices); }
    
    /**
     * Retourne le comparateur utilisé pour l'A*.
     * @param endStop Arrêt d'arrivée
     * @param distance Si vrai, compare par distance
     * @return Comparateur
     */
    @Override
    public Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance) {
        return distance
            /* Mise en place de l'heuristique avec g(n) = distances.get(n) et h(n) = distance(n, endStop) */
            ? Comparator.comparingDouble(n -> distances.get(n) + GPS.distance(n, endStop))
            /* Mise en place de l'heuristique avec g(n) = duree.get(n) et h(n) = distanceInMinute(distance(n, endStop)) */
            : Comparator.comparingDouble(n -> duree.get(n) + GPS.distanceInMinute(GPS.distance(n, endStop)));
    }
}
