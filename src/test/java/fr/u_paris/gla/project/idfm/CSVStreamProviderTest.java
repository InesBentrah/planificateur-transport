package fr.u_paris.gla.project.idfm;

import org.junit.jupiter.api.Test;

import fr.u_paris.gla.project.io.NetworkFormat;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour vérifier les fonctionnalités de CSVStreamProvider.
 * Ces tests valident le comportement du fournisseur de flux CSV pour les traces de réseau.
 */
class CSVStreamProviderTest {

    /**
     * Teste le comportement de hasNext avec une trace vide.
     * Vérifie que la méthode hasNext retourne false lorsqu'aucune donnée n'est disponible.
     */
    @Test
    void testHasNextWithEmptyTrace() {
        Iterator<TraceEntry> emptyTrace = Collections.emptyIterator();
        CSVStreamProvider provider = new CSVStreamProvider(emptyTrace);

        assertFalse(provider.hasNext(), "hasNext should return false for an empty trace");
    }

    /**
     * Teste la conversion d'une distance nulle en temps.
     * Vérifie que la méthode distanceToTime retourne zéro pour une distance nulle.
     */
    @Test
    void testDistanceToTimeZero() {
        double distance1 = 0.0;
        double actualTime1 = CSVStreamProvider.distanceToTime(distance1, "Subway");
        assertEquals(0.0, actualTime1);
    }

    /**
     * Teste la génération de données CSV à partir de traces simulées.
     * Vérifie que les noms des arrêts de départ et d'arrivée sont correctement intégrés dans le tableau CSV.
     */
    @Test
    void testNextWithMockData() {
        StopEntry stop1 = new StopEntry("Stop1", 48.8566, 2.3522);
        StopEntry stop2 = new StopEntry("Stop2", 48.8570, 2.3530);

        Path path = new Path(Arrays.asList(stop1, stop2));
        TraceEntry trace = new TraceEntry("Line1", "Bus", "1");
        trace.setColor("Red");
        trace.addPath(path);

        Iterator<TraceEntry> traceIterator = Collections.singletonList(trace).iterator();
        CSVStreamProvider provider = new CSVStreamProvider(traceIterator);

        assertTrue(provider.hasNext(), "hasNext should return true for valid trace data");

        String[] nextLine = provider.next();
        assertNotNull(nextLine, "next should return a non-null array");
        assertEquals("Stop1", nextLine[NetworkFormat.START_INDEX], "Start stop name is incorrect");
        assertEquals("Stop2", nextLine[NetworkFormat.STOP_INDEX], "End stop name is incorrect");
    }

    /**
     * Teste le formatage du temps en minutes et secondes.
     * Vérifie que la méthode formatTime produit la chaîne de caractères attendue au format "MM:SS".
     */
    @Test
    void testFormatTime() {
        long timeInSeconds = 125; // 2 minutes et 5 secondes
        String expectedFormattedTime = "02:05";

        assertEquals(expectedFormattedTime, CSVStreamProvider.formatTime(timeInSeconds),
                "Formatted time is incorrect");
    }
}