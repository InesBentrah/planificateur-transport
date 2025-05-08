package fr.u_paris.gla.project.graph;

import java.util.*;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = TrajetSerializer.class)
public class Trajet{
    /* Le stop sera un objet stop et la chaine de caractère sera la ligne emprunté dans le stop */
    protected LinkedHashMap<Stop, Map<String, String>> deroulement;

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
        this.deroulement = new LinkedHashMap<>();
        this.distance = 0;
        this.duree = 0;
    }

    /*
     * Ajout d'un Stop et sa ligne à la fin du trajet
     */
    protected void addTransport(Stop s, String ligne, double d, int t, String color, String nextscheduletime, String time) {
        LinkedHashMap<Stop, Map<String, String>> nouvelle = new LinkedHashMap<>();
        Map<String, String> info = new HashMap<>();

        info.put("ligne", ligne);
        info.put("color", color);
        info.put("nextscheduletime",nextscheduletime);
        info.put("time",time);
        nouvelle.put(s, info);
        nouvelle.putAll(this.deroulement);

        this.deroulement = nouvelle;
        this.distance += d;
        this.duree   += t;
    }

    /**
     * passage final sur le trajet pour retirer les doublons qui peuvent être présent au début / à la fin
     **/
    protected void correctsRoute(){
        List<Map.Entry<Stop, Map<String, String>>> entries = new ArrayList<>(deroulement.entrySet());

        if (entries.size() >= 2) {
            Stop stop0 = entries.get(0).getKey();
            Stop stop1 = entries.get(1).getKey();

            if (stop0 != null && stop1 != null && stop0.getNomArret().equals(stop1.getNomArret())) {
                deroulement.remove(stop1);
            }
        }

        if (entries.size() >= 4) {
            Stop stoplast = entries.get(entries.size()-1).getKey();
            Stop stopbeforelast = entries.get(entries.size()-2).getKey();

            if (stoplast != null && stopbeforelast != null && stoplast.getNomArret().equals(stopbeforelast.getNomArret())) {
                deroulement.remove(stoplast);
            }
        }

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