package fr.u_paris.gla.project.graph;

public class Stop /*extends StopEntry*/{
    private String nom_arret;
    private final Coordonnees coord;

    public Stop(String s, Coordonnees c) {
        this.nom_arret = s;
        this.coord = c;
        // super(s, c.getLongitude(), c.getLatitude())
    }

    public String getNom(){ return this.nom_arret; }

    public Coordonnees getCoordonnees(){ return this.coord;}
}