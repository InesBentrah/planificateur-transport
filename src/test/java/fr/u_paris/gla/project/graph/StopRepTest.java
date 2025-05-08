package fr.u_paris.gla.project.graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe de test pour vérifier les fonctionnalités de StopRep.
 * Ces tests valident la gestion des connexions, la détection des doublons et les comparaisons entre arrêts.
 */
public class StopRepTest {

    /**
     * Teste l'ajout d'une connexion de ligne à un arrêt.
     * Vérifie que la ligne est correctement ajoutée à la liste des connexions.
     */
    @Test
    public void testAddConnectionWithLine() {
        StopRep stop = new StopRep("Stop1", 2.3522, 48.8566);
        stop.addConnection("Line1");
        assertTrue(stop.getConnections().contains("Line1"));
    }

    /**
     * Teste l'ajout des connexions d'un arrêt à un autre.
     * Vérifie que les connexions du second arrêt sont correctement ajoutées au premier.
     */
    @Test
    public void testAddConnectionWithStop() {
        StopRep stop1 = new StopRep("Stop1", 2.3522, 48.8566);
        StopRep stop2 = new StopRep("Stop2", 2.3523, 48.8567);
        stop2.addConnection("Line2");

        stop1.addConnection(stop2);
        assertTrue(stop1.getConnections().contains("Line2"));
    }

    /**
     * Teste l'identification d'arrêts identiques par leur nom.
     * Vérifie que deux arrêts avec le même nom sont considérés comme identiques.
     */
    @Test
    public void testIsSameStopTrue() {
        StopRep stop1 = new StopRep("Stop1", 2.3522, 48.8566);
        StopRep stop2 = new StopRep("Stop1", 2.3523, 48.8567);

        assertTrue(stop1.isSameStop(stop2));
    }

    /**
     * Teste la distinction d'arrêts différents par leur nom.
     * Vérifie que deux arrêts avec des noms différents sont considérés comme distincts.
     */
    @Test
    public void testIsSameStopFalseDifferentName() {
        StopRep stop1 = new StopRep("Stop1", 2.3522, 48.8566);
        StopRep stop2 = new StopRep("Stop2", 2.3523, 48.8567);

        assertFalse(stop1.isSameStop(stop2));
    }

    /**
     * Teste l'identification d'arrêts identiques malgré des connexions différentes.
     * Vérifie que deux arrêts avec le même nom mais des connexions différentes sont considérés comme identiques.
     */
    @Test
    public void testIsSameStopTrueDifferentConnections() {
        // Deux arrêts avec le même nom mais pas de la même ligne avec des coordonnées très proches = même stop
        StopRep stop1 = new StopRep("Stop1", 2.3522, 48.8566);
        StopRep stop2 = new StopRep("Stop1", 2.3523, 48.8567);
        stop1.addConnection("Line1");
        stop2.addConnection("Line2");

        assertTrue(stop1.isSameStop(stop2));
    }

    /**
     * Teste l'égalité entre deux arrêts avec le même nom.
     * Vérifie que la méthode equals considère deux arrêts de même nom comme égaux.
     */
    @Test
    public void testEqualsTrue() {
        StopRep stop1 = new StopRep("Stop1", 2.3522, 48.8566);
        StopRep stop2 = new StopRep("Stop1", 2.3523, 48.8567);

        assertEquals(stop1, stop2);
    }

    /**
     * Teste l'inégalité entre deux arrêts avec des noms différents.
     * Vérifie que la méthode equals considère deux arrêts de noms différents comme inégaux.
     */
    @Test
    public void testEqualsFalse() {
        StopRep stop1 = new StopRep("Stop1", 2.3522, 48.8566);
        StopRep stop2 = new StopRep("Stop2", 2.3523, 48.8567);

        assertNotEquals(stop1, stop2);
    }

    /**
     * Teste la suppression des doublons dans une liste d'arrêts.
     * Vérifie que la méthode removeDuplicata élimine correctement les arrêts en double.
     */
    @Test
    public void testRemoveDuplicata() {
        StopRep stop1 = new StopRep("Stop1", 2.3522, 48.8566);
        StopRep stop2 = new StopRep("Stop1", 2.3523, 48.8567);
        StopRep stop3 = new StopRep("Stop2", 2.3524, 48.8568);

        List<StopRep> stops = new ArrayList<>();
        stops.add(stop1);
        stops.add(stop2);
        stops.add(stop3);

        List<StopRep> result = StopRep.removeDuplicata(stops);

        assertEquals(2, result.size());
        assertTrue(result.contains(stop1));
        assertTrue(result.contains(stop3));
    }

    /**
     * Teste la représentation en chaîne de caractères d'un arrêt.
     * Vérifie que la méthode toString génère la chaîne attendue avec le nom, les coordonnées et les connexions.
     */
    @Test
    public void testToString() {
        StopRep stop = new StopRep("Stop1", 2.3522, 48.8566);
        stop.addConnection("Line1");

        String expected = "Stop1, lat: 48.8566 lon: 2.3522[Line1]";
        assertEquals(expected, stop.toString());
    }
}