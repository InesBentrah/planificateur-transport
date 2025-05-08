package fr.u_paris.gla.project.graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour vérifier les fonctionnalités de Stop.
 * Ces tests valident l'accès aux propriétés des arrêts.
 */
class StopTest {

    /**
     * Teste la méthode getNomArret().
     * Vérifie que le nom d'arrêt retourné correspond à celui défini lors de la création.
     */
    @Test
    void testGetNomArret() {
        Coordonnees coord = new Coordonnees(48.8566, 2.3522);
        Stop stop = new Stop("Chatelet", coord);

        assertEquals("Chatelet", stop.getNomArret());
    }

    /**
     * Teste la méthode getCoordonnees().
     * Vérifie que les coordonnées retournées correspondent à celles définies lors de la création.
     */
    @Test
    void testGetCoordonnees() {
        Coordonnees coord = new Coordonnees(48.8566, 2.3522);
        Stop stop = new Stop("Chatelet", coord);

        assertEquals(coord, stop.getCoordonnees());
    }
}