package fr.u_paris.gla.project.utils;

import fr.u_paris.gla.project.graph.Coordonnees;

/**
 * Classe utilitaire pour les calculs liés aux coordonnées GPS.
 * Permet notamment de calculer la distance à vol d'oiseau entre deux points.
 */
public final class GPS {

    /** Rayon terrestre approximatif en kilomètres */
    protected static final double EARTH_RADIUS      = 6_370.0;
    /** Coefficient de conversion pour la distance à pied (1 km = 30 min) */
    protected static final double ONE_KM_IN_MINUTE      = 30.0;

    /** Constructeur privé pour classe utilitaire */
    private GPS() {
        // Classe utilitaire
    }

    /**
     * Calcule la distance à vol d'oiseau entre deux positions GPS.
     * Utilise la formule de Haversine pour calculer la distance sur une sphère.
     * 
     * @param latitude1 La latitude du premier point
     * @param longitude1 La longitude du premier point
     * @param latitude2 La latitude du deuxième point
     * @param longitude2 La longitude du deuxième point
     * @return La distance en kilomètres entre les deux points
     */
    public static double distance(double latitude1, double longitude1, double latitude2, double longitude2) {
        double lat1 = Math.toRadians(latitude1);
        double lon1 = Math.toRadians(longitude1);
        double lat2 = Math.toRadians(latitude2);
        double lon2 = Math.toRadians(longitude2);

        double deltaLat = lat2 - lat1;
        double deltaLon = lon2 - lon1;

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                    Math.cos(lat1) * Math.cos(lat2) *
                    Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }

    /**
     * Calcule la distance à vol d'oiseau entre deux objets Coordonnees.
     * 
     * @param a Le premier point de coordonnées
     * @param b Le deuxième point de coordonnées
     * @return La distance en kilomètres entre les deux points
     */
    public static double distance(Coordonnees a, Coordonnees b) {
        return distance(a.getLatitude(), a.getLongitude(), b.getLatitude(), b.getLongitude());
    }

    /**
     * Calcule le temps que prendrait une distance donnée en km à faire à pied (en partant de la moyenne 1km = 15 min)
     *
     * @param distance une distance en km
     * @return une durée en minute que prendrait la distance à pied
     */
    public static int distanceInMinute(double distance){
        int res = (int) Math.round(distance*ONE_KM_IN_MINUTE);
        return res == 0 ? 1 : res; //pas possible de prendre moins d'1min
    }
}
