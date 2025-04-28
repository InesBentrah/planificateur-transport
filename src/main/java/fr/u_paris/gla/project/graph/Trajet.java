package fr.u_paris.gla.project.graph;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize(using = TrajetSerializer.class)
public class Trajet{
    /* Le stop sera un objet stop et la chaine de cractère sera la ligne emprunté dans le stop */
    protected LinkedHashMap<Stop, Map<String, String>> deroulement;

    /* Valeur contenant la distance totale (en km) parcouru lors du trajet */
    protected double distance;

    /* Valeur contenant la durée totale (en minutes) du trajet */
    protected int duree;

    /*
     * Constructeur de l'objet Trajet
     */
    protected Trajet(){
        this.deroulement = new LinkedHashMap<>();
        this.distance = 0;
        this.duree = 0;
    }

    /*
     *  Ajout d'un Stop et sa ligne à emprunter dans la liste du trajet
     */
    protected void addTransport(Stop s, String ligne, double d, int t, String color) {
        LinkedHashMap<Stop, Map<String, String>> nouvelle = new LinkedHashMap<>();
        Map<String, String> info = new HashMap<>();
       
        info.put("ligne", ligne);
        info.put("color", color);
        nouvelle.put(s, info);
        nouvelle.putAll(this.deroulement);

        this.deroulement = nouvelle;
        this.distance += d;
        this.duree   += t;
    }

    /*
     * Nombre de stops traversés
     */
    protected int length(){
        return this.deroulement.size();
    }

    /*
     * Renvoie si le trajet est vide
     */
    protected boolean isEmpty(){
        return (this.length() == 0);
    }

    /*
     * Getter afin d'obtenir la valeur distance
     */
    protected double getDistance(){
        return this.distance;
    }

    /*
     * Getter afin d'obtenir la valeur duree
     */
    protected int getDuree(){
        return this.duree;
    }
}