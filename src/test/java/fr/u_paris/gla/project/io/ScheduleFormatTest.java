package fr.u_paris.gla.project.io;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour vérifier les fonctionnalités de ScheduleFormat.
 * Ces tests valident la conversion des chaînes de caractères en séquences de trajets.
 */
class ScheduleFormatTest {

    /**
     * Teste la conversion d'une chaîne de caractères valide en une liste d'entiers.
     * Vérifie que la méthode analyse correctement une entrée simple.
     */
    @Test
    void testGetTripSequence_ValidInput() {
        String input = "[2,1,3]";
        List<Integer> expected = List.of(2, 1, 3);
        List<Integer> result = ScheduleFormat.getTripSequence(input);
        assertEquals(expected, result);
    }

    /**
     * Teste la conversion d'une chaîne représentant une liste vide.
     * Vérifie que la méthode renvoie une liste vide.
     */
    @Test
    void testGetTripSequence_EmptyInput() {
        String input = "[]";
        List<Integer> expected = List.of();
        List<Integer> result = ScheduleFormat.getTripSequence(input);
        assertEquals(expected, result);
    }

    /**
     * Teste la conversion d'une chaîne contenant des espaces.
     * Vérifie que la méthode gère correctement les espaces dans l'entrée.
     */
    @Test
    void testGetTripSequence_InputWithSpaces() {
        String input = "[ 4 , 5 , 6 ]";
        List<Integer> expected = List.of(4, 5, 6);
        List<Integer> result = ScheduleFormat.getTripSequence(input);
        assertEquals(expected, result);
    }

    /**
     * Teste la conversion d'une chaîne contenant des caractères non numériques.
     * Vérifie qu'une exception NumberFormatException est bien levée.
     */
    @Test
    void testGetTripSequence_InvalidInput() {
        String input = "[a,b,c]";
        assertThrows(NumberFormatException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    /**
     * Teste la conversion d'une chaîne sans crochets.
     * Vérifie qu'une exception IllegalArgumentException est bien levée.
     */
    @Test
    void testGetTripSequence_WithoutBrackets() {
        String input = "2,3,4";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    /**
     * Teste la conversion d'une chaîne avec uniquement le crochet gauche.
     * Vérifie qu'une exception IllegalArgumentException est bien levée.
     */
    @Test
    void testGetTripSequence_LeftBracketOnly() {
        String input = "[2,3,4";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    /**
     * Teste la conversion d'une chaîne avec uniquement le crochet droit.
     * Vérifie qu'une exception IllegalArgumentException est bien levée.
     */
    @Test
    void testGetTripSequence_RightBracketOnly() {
        String input = "2,3,4]";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    /**
     * Teste la conversion d'une chaîne vide.
     * Vérifie qu'une exception IllegalArgumentException est bien levée.
     */
    @Test
    void testGetTripSequence_EmptyString() {
        String input = "";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    /**
     * Teste la conversion d'une entrée null.
     * Vérifie qu'une exception NullPointerException est bien levée.
     */
    @Test
    void testGetTripSequence_NullInput() {
        String input = null;
        assertThrows(NullPointerException.class, () -> ScheduleFormat.getTripSequence(input));
    }
}