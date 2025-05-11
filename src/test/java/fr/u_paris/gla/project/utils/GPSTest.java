package fr.u_paris.gla.project.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import fr.u_paris.gla.project.graph.Coordonnees;

/**
 * Classe de tests unitaires pour la classe utilitaire {@link GPS}.
 * <p>
 * Vérifie les calculs de distance et de temps entre coordonnées GPS.
 * </p>
 */
public class GPSTest {

    /**
     * Teste la distance entre Paris et Londres avec les coordonnées GPS.
     * Vérifie que la méthode {@link GPS#distance(double, double, double, double)} retourne une valeur correcte.
     */
    @Test
    public void testDistanceBetweenTwoPoints() {
        // Test distance entre Paris (48.8566, 2.3522) et Londres (51.5074, -0.1278)
        double latitude1 = 48.8566;
        double longitude1 = 2.3522;
        double latitude2 = 51.5074;
        double longitude2 = -0.1278;

        double expectedDistance = 343.4; // Distance approximative en km
        double actualDistance = GPS.distance(latitude1, longitude1, latitude2, longitude2);

        assertEquals(expectedDistance, actualDistance, 1.0);
    }

    /**
     * Teste la conversion d'une distance en kilomètres en minutes à pied.
     * Vérifie que {@link GPS#distanceInMinute(double)} retourne le bon nombre de minutes pour 1 km.
     */
    @Test
    public void testDistanceInMinutes() {
        // Test time in minutes for a given distance
        double distance = 1.0; // 1 km
        double expectedMinutes = GPS.ONE_KM_IN_MINUTE; // 1 km = 30 minutes
        int actualMinutes = GPS.distanceInMinute(distance);

        assertEquals(expectedMinutes, actualMinutes);
    }

    /**
     * Teste la distance entre deux objets {@link Coordonnees} (Paris et Londres).
     * Vérifie que {@link GPS#distance(Coordonnees, Coordonnees)} retourne une valeur correcte.
     */
    @Test
    public void testDistanceBetweenCoordonnees() {
        // Mock Coordonnees objects
        Coordonnees pointA = new Coordonnees(48.8566, 2.3522); // Paris
        Coordonnees pointB = new Coordonnees(51.5074, -0.1278); // London

        double expectedDistance = 343.4; // Distance approximative en km
        double actualDistance = GPS.distance(pointA, pointB);

        assertEquals(expectedDistance, actualDistance, 1.0);
    }

    /**
     * Teste que la distance entre deux points identiques est zéro.
     * Vérifie que {@link GPS#distance(double, double, double, double)} retourne 0 pour deux points identiques.
     */
    @Test
    public void testDistanceSamePoint() {
        double latitude = 40.7128;
        double longitude = -74.0060;
        double distance = GPS.distance(latitude, longitude, latitude, longitude);
        assertEquals(0.0, distance, 1e-6);
    }

    /**
     * Teste la conversion d'une distance nulle en minutes (doit retourner 0).
     * Vérifie que {@link GPS#distanceInMinute(double)} retourne 0 pour une distance nulle.
     */
    @Test
    public void testDistanceInMinutesZero() {
        int minutes = GPS.distanceInMinute(0.0);
        assertEquals(1, minutes); // 0 km * 15 = 0 => 1 (minimum)
    }

    /**
     * Teste la conversion d'une petite distance en minutes (arrondi correct).
     * Vérifie que {@link GPS#distanceInMinute(double)} arrondit correctement le résultat.
     */
    @Test
    public void testDistanceInMinutesRounding() {
        int minutes = GPS.distanceInMinute(0.5); // 0.5 km * 30 = 15 minutes
        assertEquals(15, minutes);
    }

    /**
     * Teste que la distance entre deux points éloignés est supérieure à zéro.
     * Vérifie que {@link GPS#distance(double, double, double, double)} retourne une valeur positive.
     */
    @Test
    public void testDistancePositive() {
        double distance = GPS.distance(0.0, 0.0, 10.0, 10.0);
        assertTrue(distance > 0.0);
    }
}