package fr.u_paris.gla.project.idfm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour vérifier les fonctionnalités de UnidentifiedStopEntry.
 * Ces tests valident la création, l'ajout de candidats et la résolution des arrêts non identifiés.
 */
class UnidentifiedStopEntryTest {

    /**
     * Teste que le constructeur initialise correctement les champs.
     * Vérifie que le nom est défini comme "Unidentified" et que les coordonnées sont correctement assignées.
     */
    @Test
    void testConstructorSetsFields() {
        UnidentifiedStopEntry entry = new UnidentifiedStopEntry(2.0, 48.0);
        assertEquals("Unidentified", entry.lname);
        assertEquals(2.0, entry.longitude);
        assertEquals(48.0, entry.latitude);
    }

    /**
     * Teste l'ajout d'un candidat et la méthode toString.
     * Vérifie que les informations du candidat sont incluses dans la représentation en chaîne de caractères.
     */
    @Test
    void testAddCandidateAndToString() {
        UnidentifiedStopEntry entry = new UnidentifiedStopEntry(2.0, 48.0);
        StopEntry candidate = new StopEntry("Test", 2.1, 48.1);
        entry.addCandidate(candidate);
        assertTrue(entry.toString().contains("Test"));
    }

    /**
     * Teste la résolution sans candidats.
     * Vérifie que la méthode resolve() retourne null lorsqu'aucun candidat n'est disponible.
     */
    @Test
    void testResolveNoCandidates() {
        UnidentifiedStopEntry entry = new UnidentifiedStopEntry(2.0, 48.0);
        assertNull(entry.resolve());
    }

    /**
     * Teste la résolution avec un seul candidat.
     * Vérifie que la méthode resolve() retourne ce candidat unique.
     */
    @Test
    void testResolveOneCandidate() {
        UnidentifiedStopEntry entry = new UnidentifiedStopEntry(2.0, 48.0);
        StopEntry candidate = new StopEntry("A", 2.1, 48.1);
        entry.addCandidate(candidate);
        assertEquals(candidate, entry.resolve());
    }

    /**
     * Teste la résolution avec plusieurs candidats.
     * Vérifie que la méthode resolve() retourne le candidat le plus proche géographiquement.
     */
    @Test
    void testResolveMultipleCandidatesReturnsClosest() {
        UnidentifiedStopEntry entry = new UnidentifiedStopEntry(2.0, 48.0);
        StopEntry far = new StopEntry("Far", 3.0, 49.0);
        StopEntry close = new StopEntry("Close", 2.01, 48.01);
        entry.addCandidate(far);
        entry.addCandidate(close);
        assertEquals(close, entry.resolve());
    }

    /**
     * Teste l'égalité entre deux entrées avec les mêmes champs et candidats.
     * Vérifie que deux objets ayant les mêmes propriétés sont considérés comme égaux.
     */
    @Test
    void testEqualsSameFieldsAndCandidates() {
        UnidentifiedStopEntry entry1 = new UnidentifiedStopEntry(2.0, 48.0);
        UnidentifiedStopEntry entry2 = new UnidentifiedStopEntry(2.0, 48.0);
        StopEntry candidate = new StopEntry("A", 2.1, 48.1);
        entry1.addCandidate(candidate);
        entry2.addCandidate(candidate);
        assertEquals(entry1, entry2);
    }

    /**
     * Teste l'inégalité entre deux entrées avec des candidats différents.
     * Vérifie que deux objets ayant des candidats différents sont considérés comme inégaux.
     */
    @Test
    void testEqualsDifferentCandidates() {
        UnidentifiedStopEntry entry1 = new UnidentifiedStopEntry(2.0, 48.0);
        UnidentifiedStopEntry entry2 = new UnidentifiedStopEntry(2.0, 48.0);
        entry1.addCandidate(new StopEntry("A", 2.1, 48.1));
        entry2.addCandidate(new StopEntry("B", 2.2, 48.2));
        assertNotEquals(entry1, entry2);
    }

    /**
     * Teste l'inégalité entre deux entrées avec des coordonnées différentes.
     * Vérifie que deux objets ayant des positions géographiques différentes sont considérés comme inégaux.
     */
    @Test
    void testEqualsDifferentCoordinates() {
        UnidentifiedStopEntry entry1 = new UnidentifiedStopEntry(2.0, 48.0);
        UnidentifiedStopEntry entry2 = new UnidentifiedStopEntry(3.0, 49.0);
        assertNotEquals(entry1, entry2);
    }
}