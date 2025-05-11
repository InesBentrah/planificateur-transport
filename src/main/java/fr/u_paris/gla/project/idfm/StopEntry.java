package fr.u_paris.gla.project.idfm;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * Représente un arrêt de transport en commun.
 * Cette classe stocke les informations essentielles d'un arrêt :
 * son nom et ses coordonnées GPS.
 * Elle implémente Comparable pour permettre le tri des arrêts
 * selon leurs coordonnées géographiques.
 */
public class StopEntry implements Comparable<StopEntry> {

    /** Nom de l'arrêt */
    public final String lname;
    /** Longitude de l'arrêt en degrés */
    public final double longitude;
    /** Latitude de l'arrêt en degrés */
    public final double latitude;

    /**
     * Crée un nouvel arrêt avec les informations fournies.
     * 
     * @param lname Nom de l'arrêt
     * @param longitude Longitude en degrés (positif vers l'est)
     * @param latitude Latitude en degrés (positif vers le nord)
     */
    public StopEntry(String lname, double longitude, double latitude) {
        super();
        this.lname = lname;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    /**
     * Retourne une représentation textuelle de l'arrêt.
     * Format : "nom [longitude, latitude]"
     *
     * @return La chaîne formatée représentant l'arrêt
     */
    @Override
    public String toString() {
        return new MessageFormat("{0} [{1}, {2}]", Locale.US)
        .format(new Object[]{this.lname, this.longitude, this.latitude});
    }

    /**
     * Compare cet arrêt avec un autre.
     * La comparaison se fait d'abord sur la latitude,
     * puis sur la longitude, et enfin sur le nom.
     *
     * @param o L'autre arrêt à comparer
     * @return -1 si cet arrêt est avant, 1 s'il est après, 0 s'ils sont égaux
     */
    @Override
    public int compareTo(StopEntry o) {
        if (latitude < o.latitude) {
            return -1;
        }
        if (latitude > o.latitude) {
            return 1;
        }
        if (longitude < o.longitude) {
            return -1;
        }
        if (longitude > o.longitude) {
            return 1;
        }
        return lname.compareTo(o.lname);
    }

    /**
     * Calcule le code de hachage de l'arrêt.
     * Prend en compte le nom et les coordonnées.
     *
     * @return Le code de hachage
     */
    @Override
    public int hashCode() {
        return Objects.hash(latitude, lname, longitude);
    }

    /**
     * Vérifie si cet arrêt est égal à un autre objet.
     * Deux arrêts sont égaux s'ils ont le même nom et
     * exactement les mêmes coordonnées.
     *
     * @param obj L'objet à comparer
     * @return true si les objets sont égaux, false sinon
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        StopEntry other = (StopEntry) obj;
        return Double.doubleToLongBits(latitude) == Double
                .doubleToLongBits(other.latitude) && Objects.equals(lname, other.lname)
                && Double.doubleToLongBits(longitude) == Double
                        .doubleToLongBits(other.longitude);
    }
}
