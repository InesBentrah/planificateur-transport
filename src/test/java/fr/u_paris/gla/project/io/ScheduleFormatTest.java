package fr.u_paris.gla.project.io;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleFormatTest {

    @Test
    void testGetTripSequence_ValidInput() {
        String input = "[2,1,3]";
        List<Integer> expected = List.of(2, 1, 3);
        List<Integer> result = ScheduleFormat.getTripSequence(input);
        assertEquals(expected, result);
    }

    @Test
    void testGetTripSequence_EmptyInput() {
        String input = "[]";
        List<Integer> expected = List.of();
        List<Integer> result = ScheduleFormat.getTripSequence(input);
        assertEquals(expected, result);
    }

    @Test
    void testGetTripSequence_InputWithSpaces() {
        String input = "[ 4 , 5 , 6 ]";
        List<Integer> expected = List.of(4, 5, 6);
        List<Integer> result = ScheduleFormat.getTripSequence(input);
        assertEquals(expected, result);
    }

    @Test
    void testGetTripSequence_InvalidInput() {
        String input = "[a,b,c]";
        assertThrows(NumberFormatException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    @Test
    void testGetTripSequence_WithoutBrackets() {
        String input = "2,3,4";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    @Test
    void testGetTripSequence_LeftBracketOnly() {
        String input = "[2,3,4";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    @Test
    void testGetTripSequence_RightBracketOnly() {
        String input = "2,3,4]";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    @Test
    void testGetTripSequence_EmptyString() {
        String input = "";
        assertThrows(IllegalArgumentException.class, () -> ScheduleFormat.getTripSequence(input));
    }

    @Test
    void testGetTripSequence_NullInput() {
        String input = null;
        assertThrows(NullPointerException.class, () -> ScheduleFormat.getTripSequence(input));
    }
}