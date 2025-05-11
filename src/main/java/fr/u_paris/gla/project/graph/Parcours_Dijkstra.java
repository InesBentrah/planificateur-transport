package fr.u_paris.gla.project.graph;

import java.util.*;

/**
 * Classe pour l'algorithme de parcours Dijkstra sur le graphe.
 */
public class Parcours_Dijkstra extends Parcours {

    /**
     * Constructeur de Parcours_Dijkstra.
     * @param embeddedNeo4j Base de données Neo4j
     * @param stopServices Services des arrêts
     */
    public Parcours_Dijkstra(EmbeddedNeo4j embeddedNeo4j,StopServices stopServices) { super(embeddedNeo4j,stopServices); }

    /**
     * Retourne le comparateur utilisé pour Dijkstra.
     * @param endStop Arrêt d'arrivée
     * @param distance Si vrai, compare par distance
     * @return Comparateur
     */
    @Override
    public Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance) {
        return distance ? Comparator.comparingDouble(distances::get)
                        : Comparator.comparingDouble(duree::get);
    }
}