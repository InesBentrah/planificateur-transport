package fr.u_paris.gla.project.idfm;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Classe de tests unitaires pour la classe {@link Path}.
 * <p>
 * Vérifie le comportement des principales méthodes de la classe Path,
 * telles que l'accès aux arrêts, l'ajout, la modification, l'itération et la représentation textuelle.
 * </p>
 */
class PathTest {

    /**
     * Teste que la méthode {@link Path#getStart()} retourne le premier arrêt du chemin.
     */
    @Test
    void testGetStart() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        Path path = new Path(Arrays.asList(stop1, stop2));

        assertEquals(stop1, path.getStart());
    }

    /**
     * Teste que la méthode {@link Path#getEnd()} retourne le dernier arrêt du chemin.
     */
    @Test
    void testGetEnd() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        Path path = new Path(Arrays.asList(stop1, stop2));

        assertEquals(stop2, path.getEnd());
    }

    /**
     * Teste l'accès aux arrêts par indice avec {@link Path#get(int)}.
     */
    @Test
    void testGet() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        Path path = new Path(Arrays.asList(stop1, stop2));

        assertEquals(stop1, path.get(0));
        assertEquals(stop2, path.get(1));
    }

    /**
     * Teste l'ajout d'un arrêt avec {@link Path#add(StopEntry)}.
     */
    @Test
    void testAdd() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        Path path = new Path(Collections.singletonList(stop1));

        path.add(stop2);

        assertEquals(2, path.size());
        assertEquals(stop2, path.get(1));
    }

    /**
     * Teste la modification d'un arrêt avec {@link Path#set(int, StopEntry)}.
     */
    @Test
    void testSet() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        StopEntry stop3 = mock(StopEntry.class);
        Path path = new Path(Arrays.asList(stop1, stop2));

        StopEntry replaced = path.set(1, stop3);

        assertEquals(stop2, replaced);
        assertEquals(stop3, path.get(1));
    }

    /**
     * Teste la récupération de la liste des arrêts avec {@link Path#getStops()}.
     * Vérifie également que la liste retournée est non modifiable.
     */
    @Test
    void testGetStops() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        Path path = new Path(Arrays.asList(stop1, stop2));

        List<StopEntry> stops = path.getStops();

        assertEquals(2, stops.size());
        assertEquals(stop1, stops.get(0));
        assertEquals(stop2, stops.get(1));
        assertThrows(UnsupportedOperationException.class, () -> stops.add(mock(StopEntry.class)));
    }

    /**
     * Teste l'itération sur les arrêts du chemin avec {@link Path#iterator()}.
     */
    @Test
    void testIterator() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        Path path = new Path(Arrays.asList(stop1, stop2));

        Iterator<StopEntry> iterator = path.iterator();

        assertTrue(iterator.hasNext());
        assertEquals(stop1, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(stop2, iterator.next());
        assertFalse(iterator.hasNext());
    }

    /**
     * Teste la taille du chemin avec {@link Path#size()}.
     */
    @Test
    void testSize() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        Path path = new Path(Arrays.asList(stop1, stop2));

        assertEquals(2, path.size());
    }

    /**
     * Teste la représentation textuelle du chemin avec {@link Path#toString()}.
     */
    @Test
    void testToString() {
        StopEntry stop1 = mock(StopEntry.class);
        StopEntry stop2 = mock(StopEntry.class);
        when(stop1.toString()).thenReturn("Stop1");
        when(stop2.toString()).thenReturn("Stop2");
        Path path = new Path(Arrays.asList(stop1, stop2));

        assertEquals("Path[Stop1 -> Stop2]", path.toString());
    }
}