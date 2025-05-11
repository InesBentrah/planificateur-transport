package fr.u_paris.gla.project.graph;

import java.util.Objects;

import lombok.Getter;

/**
 * Classe utilitaire servant à créer des objets refermant les coordonnées d'un point
 */
public class Coordonnees {
    
    /**
     * Latitude du point.
     */
    @Getter
    protected final double latitude;

    /**
     * Longitude du point.
     */
    @Getter
    protected final double longitude;

    /**
     * Constructeur de Coordonnees.
     * @param lat Latitude
     * @param lon Longitude
     */
    public Coordonnees(double lat, double lon) {
        this.latitude = lat;
        this.longitude = lon;
    }

    /**
     * Vérifie l'égalité entre deux objets Coordonnees.
     * @param o Objet à comparer
     * @return true si égal, false sinon
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coordonnees that = (Coordonnees) o;
        return Double.compare(that.latitude, latitude) == 0 &&
            Double.compare(that.longitude, longitude) == 0;
    }

    /**
     * Retourne le hashcode des coordonnées.
     * @return hashcode
     */
    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude);
    }

}
