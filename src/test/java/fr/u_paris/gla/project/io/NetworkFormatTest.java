package fr.u_paris.gla.project.io;

import static org.junit.jupiter.api.Assertions.*;
import java.text.NumberFormat;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/**
 * Classe de test unitaire pour la classe {@link NetworkFormat}.
 * <p>
 * Cette classe vérifie le bon fonctionnement des méthodes de parsing et de formatage
 * de durées, ainsi que la configuration du formateur GPS.
 * </p>
 */
class NetworkFormatTest {

    /**
     * Teste la méthode {@link NetworkFormat#parseDuration(String)} avec une durée classique.
     */
    @Test
    void testParseDuration() {
        String durationString = "12:34:56";
        Duration expectedDuration = Duration.ofHours(12).plusMinutes(34).plusSeconds(56);
        assertEquals(expectedDuration, NetworkFormat.parseDuration(durationString));
    }

    /**
     * Teste la méthode {@link NetworkFormat#parseDuration(String)} avec une durée nulle.
     */
    @Test
    void testParseDurationZero() {
        String zeroDurationString = "00:00:00";
        Duration zeroDuration = Duration.ZERO;
        assertEquals(zeroDuration, NetworkFormat.parseDuration(zeroDurationString));
    }

    /**
     * Teste la méthode {@link NetworkFormat#formatDuration(Duration)} pour formater une durée.
     */
    @Test
    void testFormatDuration() {
        Duration duration = Duration.ofHours(1).plusMinutes(2).plusSeconds(3);
        String expectedFormattedDuration = "62:03";
        assertEquals(expectedFormattedDuration, NetworkFormat.formatDuration(duration));

        Duration zeroDuration = Duration.ZERO;
        String expectedZeroFormattedDuration = "0:00";
        assertEquals(expectedZeroFormattedDuration, NetworkFormat.formatDuration(zeroDuration));
    }

    /**
     * Teste la méthode {@link NetworkFormat#getGPSFormatter()} pour vérifier la configuration du formateur GPS.
     */
    @Test
    void testGetGPSFormatter() {
        NumberFormat gpsFormatter = NetworkFormat.getGPSFormatter();
        assertNotNull(gpsFormatter);
        assertEquals(NetworkFormat.GPS_PRECISION, gpsFormatter.getMaximumFractionDigits());
    }
}