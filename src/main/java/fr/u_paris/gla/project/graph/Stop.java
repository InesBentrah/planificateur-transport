package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize
public class Stop /*extends StopEntry*/{
    private String nomArret;
    private final Coordonnees coord;

    public Stop(String s, Coordonnees c) {
        this.nomArret = s;
        this.coord = c;
        // super(s, c.getLongitude(), c.getLatitude())
    }

    public String getNomArret(){ return this.nomArret; }

    public Coordonnees getCoordonnees(){ return this.coord;}
}