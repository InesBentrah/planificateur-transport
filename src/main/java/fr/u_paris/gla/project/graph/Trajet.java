package fr.u_paris.gla.project.graph;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = TrajetSerializer.class)
public class Trajet {
    /* Liste ordonnée des stops avec leurs informations associées */
    protected LinkedList<StopInfo> deroulement;

    /* Valeur contenant la distance totale (en km) parcouru lors du trajet */
    protected double distance;

    /* Valeur contenant la durée totale (en minutes) du trajet */
    protected int duree;

    /* Classe interne pour stocker un arrêt et ses informations associées */
    protected static class StopInfo {
        public Stop stop;
        public Map<String, String> info;
        
        public StopInfo(Stop stop, Map<String, String> info) {
            this.stop = stop;
            this.info = info;
        }
    }

    /*
     * Constructeur de l'objet Trajet
     */
    protected Trajet() {
        this.deroulement = new LinkedList<>();
        this.distance = 0;
        this.duree = 0;
    }

    /*
     * Ajout d'un Stop et sa ligne à la fin du trajet
     */
    protected void addTransportLast(Stop s, String ligne, double d, int t, String color) {
        Map<String, String> info = new HashMap<>();
        info.put("ligne", ligne);
        info.put("color", color);
        
        this.deroulement.addLast(new StopInfo(s, info));
        this.distance += d;
        this.duree += t;
    }
    
    /*
     * Ajout d'un Stop et sa ligne au début du trajet
     */
    protected void addTransportFirst(Stop s, String ligne, double d, int t, String color) {
        Map<String, String> info = new HashMap<>();
        info.put("ligne", ligne);
        info.put("color", color);
        
        this.deroulement.addFirst(new StopInfo(s, info));
        this.distance += d;
        this.duree += t;
    }

    /*
     * Nombre de stops traversés
     */
    protected int length() {
        return this.deroulement.size();
    }

    /*
     * Renvoie si le trajet est vide
     */
    protected boolean isEmpty() {
        return (this.length() == 0);
    }

    /*
     * Getter afin d'obtenir la valeur distance
     */
    protected double getDistance() {
        return this.distance;
    }

    /*
     * Getter afin d'obtenir la valeur duree
     */
    protected int getDuree() {
        return this.duree;
    }
    
    // Ajoutez des méthodes supplémentaires pour accéder aux données si nécessaire
    // par exemple, pour la sérialisation
}