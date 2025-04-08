package fr.u_paris.gla.project.graph;

import java.util.Objects;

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
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coordonnees that = (Coordonnees) o;
        return Double.compare(that.latitude, latitude) == 0 &&
            Double.compare(that.longitude, longitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

}
