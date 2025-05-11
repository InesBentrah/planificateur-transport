package fr.u_paris.gla.project.utils;

import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Classe de test pour vérifier les fonctionnalités de CSVTools.
 * Ces tests valident la lecture et l'écriture de fichiers CSV.
 */
class CSVToolsTest {

    private File tempFile;

    /**
     * Configure l'environnement de test avant chaque méthode de test.
     * Crée un fichier temporaire qui sera utilisé pour les tests.
     * 
     * @throws IOException Si la création du fichier temporaire échoue
     */
    @BeforeEach
    void setUp() throws IOException {
        tempFile = File.createTempFile("test", ".csv");
    }

    /**
     * Nettoie l'environnement après chaque test.
     * Supprime le fichier temporaire s'il existe.
     */
    @AfterEach
    void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Teste la lecture d'un fichier CSV à partir d'une URL.
     * Vérifie que les données sont correctement chargées et que le format est respecté.
     * 
     * @throws IOException Si une erreur survient pendant la lecture du fichier
     */
    @Test
    void testReadCSVFromURL() throws IOException {
        URL testUrl = getClass().getClassLoader().getResource("templates/stopsTemplate.csv");
        assertNotNull(testUrl, "Test CSV file not found in resources");
        List<String[]> result = new ArrayList<>();

        CSVTools.readCSVFromURL(testUrl.toString(), result::add);

        assertTrue(result.size() > 0, "No data read from CSV file");
        assertArrayEquals(
            new String[] {
                "IDFM:C00632",
                "2234",
                "IDFM:15659",
                "Hôtel de Ville",
                "2.784460671980215",
                "48.85629536980551",
                "Transdev Marne-la-Vallée",
                "2234",
                "Bus",
                "48.85629536980551, 2.784460671980215",
                "Serris",
                "77449"
            }, result.get(0));
    }

    /**
     * Teste l'écriture de données dans un fichier CSV.
     * Vérifie que les données sont correctement formatées et écrites.
     * 
     * @throws IOException Si une erreur survient pendant l'écriture dans le fichier
     */
    @Test
    void testWriteCSVToFile() throws IOException {
        List<String[]> data = List.of(
            new String[] { "Name", "Age", "City" },
            new String[] { "John", "30", "Paris" }
        );
        Stream<String[]> dataStream = data.stream();

        CSVTools.writeCSVToFile(tempFile.getAbsolutePath(), dataStream);

        List<String> lines = Files.readAllLines(tempFile.toPath());
        assertEquals(2, lines.size());
        assertEquals("\"Name\";\"Age\";\"City\"", lines.get(0));
        assertEquals("\"John\";\"30\";\"Paris\"", lines.get(1));
    }

    /**
     * Teste la gestion des erreurs lors de la lecture depuis une URL invalide.
     * Vérifie qu'une exception IOException est bien levée.
     */
    @Test
    void testReadCSVFromURLWithInvalidFile() {
        String invalidUrl = "https://localhost:0/test.csv";

        assertThrows(IOException.class, () -> CSVTools.readCSVFromURL(invalidUrl, line -> {}));
    }

    /**
     * Teste l'écriture d'un flux de données vide dans un fichier CSV.
     * Vérifie que le fichier résultant est vide.
     * 
     * @throws IOException Si une erreur survient pendant l'écriture dans le fichier
     */
    @Test
    void testWriteCSVToFileWithEmptyStream() throws IOException {
        Stream<String[]> emptyStream = Stream.empty();

        CSVTools.writeCSVToFile(tempFile.getAbsolutePath(), emptyStream);

        List<String> lines = Files.readAllLines(tempFile.toPath());
        assertTrue(lines.isEmpty());
    }
}