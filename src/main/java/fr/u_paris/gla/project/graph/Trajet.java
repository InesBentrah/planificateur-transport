package fr.u_paris.gla.project.graph;

import java.util.*;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

/**
 * Classe représentant un trajet avec les arrêts, la distance et la durée.
 */
@JsonSerialize(using = TrajetSerializer.class)
public class Trajet{
    /** Déroulement du trajet : chaque arrêt et ses informations de ligne.*/
    protected LinkedHashMap<Stop, Map<String, String>> deroulement;

    /** Distance totale parcourue (en km).*/
    protected double distance;

    /** Durée totale du trajet (en minutes).*/
    protected int duree;

    /**
     * Constructeur de Trajet
     */
    protected Trajet() {
        this.deroulement = new LinkedHashMap<>();
        this.distance = 0;
        this.duree = 0;
    }

    /**
     * Ajoute un arrêt et sa ligne au trajet.
     * @param s Arrêt
     * @param ligne Ligne
     * @param d Distance ajoutée
     * @param t Durée ajoutée
     * @param color Couleur de la ligne
     * @param nextscheduletime Prochain horaire
     * @param time Heure actuelle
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
     * Corrige le trajet pour retirer les doublons éventuels.
     */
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

    /**
     * Nombre de stops traversés.
     * @return Nombre d'arrêts
     */
    protected int length(){
        return this.deroulement.size();
    }

    /**
     * Indique si le trajet est vide.
     * @return true si vide, false sinon
     */
    protected boolean isEmpty(){
        return (this.length() == 0);
    }

    /**
     * Retourne la distance totale.
     * @return Distance
     */
    protected double getDistance(){
        return this.distance;
    }

    /**
     * Retourne la durée totale.
     * @return Durée
     */
    protected int getDuree(){
        return this.duree;
    }
}