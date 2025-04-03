package fr.u_paris.gla.project.graph;

/**
 * Classe utilitaire servant à créer des objets refermant les coordonnées d'un point
 */
public class Coordonnees {
    protected final double latitude;
    protected final double longitude;

    public Coordonnees(double lat, double lon) {
        this.latitude = lat;
        this.longitude = lon;
    }

    /* Retourne la latitude d'une coordonnée */
    public double getLatitude(){ return this.latitude;}

    /* Retourne la longitude d'une coordonnée */
    public double getLongitude(){ return this.longitude;}

    /* Fonction d'égalité entre deux coordonnees */
    public boolean equals(Coordonnees c1, Coordonnees c2){ return (c1.longitude == c2.longitude) && (c1.latitude == c2.latitude);}
}
