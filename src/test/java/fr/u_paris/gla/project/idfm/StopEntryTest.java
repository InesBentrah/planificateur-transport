package fr.u_paris.gla.project.idfm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour vérifier les fonctionnalités de StopEntry.
 * Ces tests valident la création, la comparaison et les représentations des arrêts.
 */
public class StopEntryTest {

    /**
     * Teste que le constructeur initialise correctement les champs.
     * Vérifie que le nom et les coordonnées sont correctement assignés.
     */
    @Test
    public void testConstructorAndFields() {
        StopEntry stop = new StopEntry("Chatelet", 2.347, 48.858);
        assertEquals("Chatelet", stop.lname);
        assertEquals(2.347, stop.longitude, 0.000001);
        assertEquals(48.858, stop.latitude, 0.000001);
    }

    /**
     * Teste le format de la représentation en chaîne de caractères.
     * Vérifie que la méthode toString() génère la chaîne attendue avec le nom et les coordonnées.
     */
    @Test
    public void testToStringFormat() {
        StopEntry stop = new StopEntry("Gare du Nord", 2.355, 48.880);
        String expected = "Gare du Nord [2.355, 48.88]";
        assertEquals(expected, stop.toString());
    }

    /**
     * Teste l'égalité entre deux arrêts avec les mêmes valeurs.
     * Vérifie que deux objets ayant les mêmes propriétés sont considérés comme égaux
     * et génèrent le même hashCode.
     */
    @Test
    public void testEqualsAndHashCode_SameValues() {
        StopEntry stop1 = new StopEntry("Bastille", 2.369, 48.853);
        StopEntry stop2 = new StopEntry("Bastille", 2.369, 48.853);
        assertEquals(stop1, stop2);
        assertEquals(stop1.hashCode(), stop2.hashCode());
    }

    /**
     * Teste l'inégalité entre deux arrêts avec des noms différents.
     * Vérifie que deux objets différant par leur nom sont considérés comme inégaux.
     */
    @Test
    public void testEquals_DifferentName() {
        StopEntry stop1 = new StopEntry("A", 2.0, 48.0);
        StopEntry stop2 = new StopEntry("B", 2.0, 48.0);
        assertNotEquals(stop1, stop2);
    }

    /**
     * Teste l'inégalité entre deux arrêts avec des longitudes différentes.
     * Vérifie que deux objets différant par leur longitude sont considérés comme inégaux.
     */
    @Test
    public void testEquals_DifferentLongitude() {
        StopEntry stop1 = new StopEntry("A", 2.0, 48.0);
        StopEntry stop2 = new StopEntry("A", 2.1, 48.0);
        assertNotEquals(stop1, stop2);
    }

    /**
     * Teste l'inégalité entre deux arrêts avec des latitudes différentes.
     * Vérifie que deux objets différant par leur latitude sont considérés comme inégaux.
     */
    @Test
    public void testEquals_DifferentLatitude() {
        StopEntry stop1 = new StopEntry("A", 2.0, 48.0);
        StopEntry stop2 = new StopEntry("A", 2.0, 48.1);
        assertNotEquals(stop1, stop2);
    }

    /**
     * Teste l'inégalité avec null et avec un objet d'une autre classe.
     * Vérifie que la méthode equals gère correctement ces cas particuliers.
     */
    @Test
    public void testEquals_NullAndOtherClass() {
        StopEntry stop = new StopEntry("A", 2.0, 48.0);
        assertNotEquals(stop, null);
        assertNotEquals(stop, "not a StopEntry");
    }

    /**
     * Teste la comparaison par latitude entre deux arrêts.
     * Vérifie le comportement de compareTo lorsque les latitudes diffèrent.
     */
    @Test
    public void testCompareTo_Latitude() {
        StopEntry stop1 = new StopEntry("A", 2.0, 48.0);
        StopEntry stop2 = new StopEntry("B", 2.0, 49.0);
        assertTrue(stop1.compareTo(stop2) < 0);
        assertTrue(stop2.compareTo(stop1) > 0);
    }

    /**
     * Teste la comparaison par longitude entre deux arrêts.
     * Vérifie le comportement de compareTo lorsque les longitudes diffèrent.
     */
    @Test
    public void testCompareTo_Longitude() {
        StopEntry stop1 = new StopEntry("A", 2.0, 48.0);
        StopEntry stop2 = new StopEntry("B", 3.0, 48.0);
        assertTrue(stop1.compareTo(stop2) < 0);
        assertTrue(stop2.compareTo(stop1) > 0);
    }

    /**
     * Teste la comparaison par nom entre deux arrêts.
     * Vérifie le comportement de compareTo lorsque les noms diffèrent.
     */
    @Test
    public void testCompareTo_Name() {
        StopEntry stop1 = new StopEntry("A", 2.0, 48.0);
        StopEntry stop2 = new StopEntry("B", 2.0, 48.0);
        assertTrue(stop1.compareTo(stop2) < 0);
        assertTrue(stop2.compareTo(stop1) > 0);
    }

    /**
     * Teste la comparaison entre deux arrêts identiques.
     * Vérifie que compareTo retourne 0 pour des objets égaux.
     */
    @Test
    public void testCompareTo_Equal() {
        StopEntry stop1 = new StopEntry("A", 2.0, 48.0);
        StopEntry stop2 = new StopEntry("A", 2.0, 48.0);
        assertEquals(0, stop1.compareTo(stop2));
    }
}