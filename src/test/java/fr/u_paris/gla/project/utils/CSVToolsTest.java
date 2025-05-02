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


class CSVToolsTest {

    private File tempFile;

    @BeforeEach
    void setUp() throws IOException {
        tempFile = File.createTempFile("test", ".csv");
    }

    @AfterEach
    void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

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

    @Test
    void testReadCSVFromURLWithInvalidFile() {
        String invalidUrl = "https://localhost:0/test.csv";

        assertThrows(IOException.class, () -> CSVTools.readCSVFromURL(invalidUrl, line -> {}));
    }

    @Test
    void testWriteCSVToFileWithEmptyStream() throws IOException {
        Stream<String[]> emptyStream = Stream.empty();

        CSVTools.writeCSVToFile(tempFile.getAbsolutePath(), emptyStream);

        List<String> lines = Files.readAllLines(tempFile.toPath());
        assertTrue(lines.isEmpty());
    }
}