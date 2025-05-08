package fr.u_paris.gla.project.graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;

/**
 * Classe de test pour vérifier les fonctionnalités de Trajet.
 * Ces tests valident la création, l'ajout de transports et les propriétés des trajets.
 */
class TrajetTest {

    /**
     * Teste que le constructeur initialise correctement les champs.
     * Vérifie que le trajet est vide et que la distance et la durée sont à zéro.
     */
    @Test
    void testConstructor() {
        Trajet trajet = new Trajet();
        assertTrue(trajet.isEmpty(), "Après le constructeur, le trajet doit être vide");
        assertEquals(0, trajet.getDistance(), "La distance initiale doit être 0");
        assertEquals(0, trajet.getDuree(), "La durée initiale doit être 0");
    }

    /**
     * Teste l'ajout d'un transport à la fin du trajet.
     * Vérifie que les informations du transport sont correctement enregistrées.
     */
    @Test
    void testAddTransport() {
        Trajet trajet = new Trajet();
        Stop stop1 = new Stop("Stop1", new Coordonnees(0.0, 0.0));
        String ligne = "Ligne1";
        double distance = 5.0;
        int duree = 10;
        String color = "Red";
        String nextscheduletime = "12:00";
        String time = "11:30";

        trajet.addTransport(stop1, ligne, distance, duree, color, nextscheduletime, time);

        assertFalse(trajet.isEmpty(), "Le trajet ne doit pas être vide après l'ajout d'un transport");
        assertEquals(1, trajet.length(), "Le trajet doit contenir un arrêt");
        assertEquals(distance, trajet.getDistance(), "La distance doit correspondre au transport ajouté");
        assertEquals(duree, trajet.getDuree(), "La durée doit correspondre au transport ajouté");

        Map<String, String> expectedInfo = new HashMap<>();
        expectedInfo.put("ligne", ligne);
        expectedInfo.put("color", color);
        expectedInfo.put("nextscheduletime", nextscheduletime);
        expectedInfo.put("time", time);

        assertTrue(trajet.deroulement.containsKey(stop1), "Le trajet doit contenir l'arrêt ajouté");
    }

    /**
     * Teste la méthode length().
     * Vérifie que la longueur du trajet correspond au nombre d'arrêts ajoutés.
     */
    @Test
    void testLength() {
        Trajet trajet = new Trajet();
        assertEquals(0, trajet.length(), "La longueur doit être 0 pour un trajet vide");

        Stop stop1 = new Stop("Stop1", new Coordonnees(0.0, 0.0));
        trajet.addTransport(stop1, "Ligne1", 5.0, 10, "Red", "12:00", "11:30");
        assertEquals(1, trajet.length(), "La longueur doit être 1 après l'ajout d'un arrêt");

        Stop stop2 = new Stop("Stop2", new Coordonnees(1.0, 1.0));
        trajet.addTransport(stop2, "Ligne2", 3.0, 5, "Blue", "12:00", "11:30");
        assertEquals(2, trajet.length(), "La longueur doit être 2 après l'ajout de deux arrêts");
    }

    /**
     * Teste la méthode isEmpty().
     * Vérifie que le trajet est vide initialement et non vide après l'ajout d'un arrêt.
     */
    @Test
    void testIsEmpty() {
        Trajet trajet = new Trajet();
        assertTrue(trajet.isEmpty(), "Le trajet doit être vide initialement");

        Stop stop1 = new Stop("Stop1", new Coordonnees(0.0, 0.0));
        trajet.addTransport(stop1, "Ligne1", 5.0, 10, "Red", "12:00", "11:30");
        assertFalse(trajet.isEmpty(), "Le trajet ne doit pas être vide après l'ajout d'un arrêt");
    }

    /**
     * Teste les méthodes getDistance() et getDuree().
     * Vérifie que les valeurs retournées correspondent à la somme des distances et durées ajoutées.
     */
    @Test
    void testGetDistanceAndDuree() {
        Trajet trajet = new Trajet();
        assertEquals(0, trajet.getDistance(), "La distance initiale doit être 0");
        assertEquals(0, trajet.getDuree(), "La durée initiale doit être 0");

        trajet.addTransport(new Stop("Stop1", new Coordonnees(0.0, 0.0)), "Ligne1", 5.0, 10, "Red", "12:00", "11:30");
        trajet.addTransport(new Stop("Stop2", new Coordonnees(1.0, 1.0)), "Ligne2", 3.0, 5, "Blue", "12:00", "11:30");

        assertEquals(8.0, trajet.getDistance(), "La distance totale doit être la somme de toutes les distances ajoutées");
        assertEquals(15, trajet.getDuree(), "La durée totale doit être la somme de toutes les durées ajoutées");
    }
}