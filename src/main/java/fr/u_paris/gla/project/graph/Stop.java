package fr.u_paris.gla.project.graph;

public class Stop {
    private String nom_arret;
    private final double longitude;
    private final double latitude;

    public Stop(String s, double lon, double lat) {
        this.nom_arret = s;
        this.longitude = lon;
        this.latitude = lat;
    }

    public String getNom(){ return this.nom_arret; }
}