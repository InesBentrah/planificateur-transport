package fr.u_paris.gla.project.graph;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Classe de test pour vérifier les fonctionnalités de Coordonnees.
 * Ces tests valident la création, la comparaison et les propriétés des coordonnées géographiques.
 */
class CoordonneesTest {

    /**
     * Teste que le constructeur initialise correctement les champs.
     * Vérifie que les getters retournent les valeurs attendues pour la latitude et la longitude.
     */
    @Test
    void testConstructorAndGetters() {
        double latitude = 48.8566;
        double longitude = 2.3522;
        Coordonnees coord = new Coordonnees(latitude, longitude);

        assertEquals(latitude, coord.getLatitude());
        assertEquals(longitude, coord.getLongitude());
    }

    /**
     * Teste l'égalité d'un objet avec lui-même.
     * Vérifie que la méthode equals retourne true lorsqu'un objet est comparé à lui-même.
     */
    @Test
    void testEqualsSameObject() {
        Coordonnees coord = new Coordonnees(48.8566, 2.3522);
        assertTrue(coord.equals(coord));
    }

    /**
     * Teste l'égalité entre deux objets distincts mais ayant les mêmes valeurs.
     * Vérifie que deux coordonnées avec les mêmes latitude et longitude sont considérées comme égales.
     */
    @Test
    void testEqualsDifferentObjectSameValues() {
        Coordonnees coord1 = new Coordonnees(48.8566, 2.3522);
        Coordonnees coord2 = new Coordonnees(48.8566, 2.3522);
        assertTrue(coord1.equals(coord2));
    }

    /**
     * Teste l'inégalité entre deux objets ayant des valeurs différentes.
     * Vérifie que deux coordonnées avec des valeurs différentes sont considérées comme inégales.
     */
    @Test
    void testEqualsDifferentObjectDifferentValues() {
        Coordonnees coord1 = new Coordonnees(48.8566, 2.3522);
        Coordonnees coord2 = new Coordonnees(40.7128, -74.0060);
        assertFalse(coord1.equals(coord2));
    }

    /**
     * Teste le comportement de equals avec une référence null.
     * Vérifie que la méthode equals retourne false lorsque comparée à null.
     */
    @Test
    void testEqualsNullObject() {
        Coordonnees coord = new Coordonnees(48.8566, 2.3522);
        assertFalse(coord.equals(null));
    }

    /**
     * Teste le comportement de equals avec un objet d'une autre classe.
     * Vérifie que la méthode equals retourne false lorsque comparée à un objet qui n'est pas une Coordonnees.
     */
    @SuppressWarnings("unlikely-arg-type")
    @Test
    void testEqualsDifferentClass() {
        Coordonnees coord = new Coordonnees(48.8566, 2.3522);
        String other = "Not a Coordonnees object";
        assertFalse(coord.equals(other));
    }

    /**
     * Teste la cohérence du hashCode pour des objets égaux.
     * Vérifie que deux coordonnées égales produisent le même hashCode.
     */
    @Test
    void testHashCodeSameValues() {
        Coordonnees coord1 = new Coordonnees(48.8566, 2.3522);
        Coordonnees coord2 = new Coordonnees(48.8566, 2.3522);
        assertEquals(coord1.hashCode(), coord2.hashCode());
    }

    /**
     * Teste la différence de hashCode pour des objets différents.
     * Vérifie que deux coordonnées différentes produisent des hashCodes différents.
     */
    @Test
    void testHashCodeDifferentValues() {
        Coordonnees coord1 = new Coordonnees(48.8566, 2.3522);
        Coordonnees coord2 = new Coordonnees(40.7128, -74.0060);
        assertNotEquals(coord1.hashCode(), coord2.hashCode());
    }
}