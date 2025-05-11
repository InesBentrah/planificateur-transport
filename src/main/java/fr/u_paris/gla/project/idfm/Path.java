package fr.u_paris.gla.project.idfm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Représente un chemin dans une ligne de transport.
 * Cette classe encapsule une séquence ordonnée d'arrêts.
 */
public class Path implements Iterable<StopEntry> {
    /** Liste des arrêts du chemin */
    private final List<StopEntry> stops;

    /**
     * Crée un nouveau chemin à partir d'une liste d'arrêts.
     * 
     * @param stops La liste des arrêts constituant le chemin
     */
    public Path(List<StopEntry> stops) {
        this.stops = new ArrayList<>(stops);
    }

    /**
     * Retourne l'arrêt de départ de ce chemin.
     * 
     * @return L'arrêt de départ
     */
    public StopEntry getStart() {
        return stops.get(0);
    }


    /**
     * Retourne l'arrêt d'arrivée de ce chemin.
     * 
     * @return L'arrêt d'arrivée
     */
    public StopEntry getEnd() {
        return stops.get(stops.size() - 1);
    }

    /**
     * Retourne l'arrêt à la position spécifiée.
     * 
     * @param index l'index de l'arrêt
     * @return l'arrêt à la position donnée
     * @throws IndexOutOfBoundsException si l'index est hors limites
     */
    public StopEntry get(int index) {
        return stops.get(index);
    }

    /**
     * Ajoute un arrêt à la fin de ce chemin.
     * 
     * @param stop l'arrêt à ajouter
     */
    public void add(StopEntry stop) {
        stops.add(stop);
    }

    /**
     * Remplace l'arrêt à la position spécifiée.
     * 
     * @param index l'index de l'arrêt à remplacer
     * @param stop le nouvel arrêt
     * @return l'ancien arrêt
     */
    public StopEntry set(int index, StopEntry stop) {
        return stops.set(index, stop);
    }

    /**
     * Retourne la liste des arrêts de ce chemin.
     * 
     * @return Une vue non modifiable des arrêts
     */
    public List<StopEntry> getStops() {
        return Collections.unmodifiableList(stops);
    }

    /**
     * Retourne un itérateur sur les arrêts de ce chemin.
     * 
     * @return Un itérateur sur les arrêts
     */
    @Override
    public Iterator<StopEntry> iterator() {
        return stops.iterator();
    }

    /**
     * Retourne le nombre d'arrêts dans ce chemin.
     * 
     * @return Le nombre d'arrêts
     */
    public int size() {
        return stops.size();
    }

    /**
     * Retourne une représentation textuelle de ce chemin.
     * 
     * @return Une chaîne de caractères représentant le chemin
     */
    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Path[");
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                builder.append(" -> ");
            }
            builder.append(stops.get(i));
        }
        builder.append("]");
        return builder.toString();
    }
}