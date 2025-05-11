package fr.u_paris.gla.project.idfm;

/**
 * Classe représentant un arrêt avec son nom et ses coordonnées (latitude, longitude).
 */
public record StopLatitudeLongitude(String name , String latitudeAndLongitude) {
    /**
     * Retourne la latitude de l'arrêt.
     * @return Latitude
     */
    public String getLatitude() {
        return latitudeAndLongitude.split(",")[0];
    }

    /**
     * Retourne la longitude de l'arrêt.
     * @return Longitude
     */
    public String getLongitude() {
        return latitudeAndLongitude.split(",")[1];
    }

    /**
     * Retourne le nom de l'arrêt.
     * @return Nom de l'arrêt
     */
    public String getName() {
        return name;
    }
}