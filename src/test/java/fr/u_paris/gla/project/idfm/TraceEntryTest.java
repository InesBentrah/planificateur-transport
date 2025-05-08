package fr.u_paris.gla.project.idfm;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour vérifier les fonctionnalités de TraceEntry.
 * Ces tests valident la création, la gestion des chemins et les propriétés des traces de lignes.
 */
class TraceEntryTest {

    /**
     * Teste que le constructeur initialise correctement les champs.
     * Vérifie que le nom de ligne, le type et l'identifiant sont correctement assignés.
     */
    @Test
    void testConstructorAndGetters() {
        TraceEntry traceEntry = new TraceEntry("Line A", "Metro", "ID123");
        assertEquals("Line A", traceEntry.lname);
        assertEquals("Metro", traceEntry.getType());
        assertEquals("ID123", traceEntry.id);
    }

    /**
     * Teste l'ajout de chemins et leur récupération.
     * Vérifie que les chemins ajoutés sont bien stockés et accessibles.
     */
    @Test
    void testAddPathAndGetPaths() {
        TraceEntry traceEntry = new TraceEntry("Line A", "Metro", "ID123");
        Path path1 = new Path(List.of(new StopEntry("Stop 1", 0.0, 0.0)));
        Path path2 = new Path(List.of(new StopEntry("Stop 2", 0.0, 0.0)));

        traceEntry.addPath(path1);
        traceEntry.addPath(path2);

        List<Path> paths = traceEntry.getPaths();
        assertEquals(2, paths.size());
        assertTrue(paths.contains(path1));
        assertTrue(paths.contains(path2));
    }

    /**
     * Teste que la liste des chemins retournée est non modifiable.
     * Vérifie qu'une exception est levée lors d'une tentative de modification de la liste.
     */
    @Test
    void testGetPathsReturnsUnmodifiableList() {
        TraceEntry traceEntry = new TraceEntry("Line A", "Metro", "ID123");
        Path path = new Path(List.of(new StopEntry("Stop 1", 0.0, 0.0)));
        traceEntry.addPath(path);

        List<Path> paths = traceEntry.getPaths();
        assertThrows(UnsupportedOperationException.class, () -> paths.add(new Path(List.of(new StopEntry("Stop 2", 0.0, 0.0)))));
    }

    /**
     * Teste la définition de la couleur d'une trace.
     * Vérifie que la valeur de couleur est correctement assignée.
     */
    @Test
    void testSetColor() {
        TraceEntry traceEntry = new TraceEntry("Line A", "Metro", "ID123");
        traceEntry.setColor("#FF5733");
        assertEquals("#FF5733", traceEntry.color);
    }
}