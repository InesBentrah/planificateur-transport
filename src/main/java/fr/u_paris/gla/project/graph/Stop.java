package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

/**
 * Classe représentant un arrêt avec un nom et des coordonnées.
 */
@JsonSerialize
public class Stop {
    /**
     * Nom de l'arrêt.
     */
    private String nomArret;

    /**
     * Coordonnées de l'arrêt.
     */
    private final Coordonnees coord;

    /**
     * Constructeur de Stop.
     * @param s Nom de l'arrêt
     * @param c Coordonnées de l'arrêt
     */
    public Stop(String s, Coordonnees c) {
        this.nomArret = s;
        this.coord = c;
    }

    /**
     * Retourne le nom de l'arrêt.
     * @return Nom de l'arrêt
     */
    public String getNomArret(){ return this.nomArret; }

    /**
     * Retourne les coordonnées de l'arrêt.
     * @return Coordonnées
     */
    public Coordonnees getCoordonnees(){ return this.coord;}
}