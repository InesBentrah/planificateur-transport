package fr.u_paris.gla.project;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.core.io.Resource;

import fr.u_paris.gla.project.idfm.IDFMNetworkDataService;
import fr.u_paris.gla.project.idfm.IDFMNetworkExtractor;

class AppDataManagerTest {

    private static AppProperties appProperties;
    private static AppDataManager appDataManager;

    @BeforeAll
    static void setUp() throws IOException {
        appProperties = mock(AppProperties.class);
        when(appProperties.getAppName()).thenReturn("HydrogeneGPSTest");
        when(appProperties.getDatabaseFolderName()).thenReturn("database");
        when(appProperties.getCsvExtractFileName()).thenReturn("extract.csv");
        when(appProperties.getCsvStopsFileName()).thenReturn("stops.csv");
        when(appProperties.getCsvTracesFileName()).thenReturn("traces.csv");
        when(appProperties.getCsvScheduleFileName()).thenReturn("schedule.csv");
        when(appProperties.getCsvOfflineTracesFileName()).thenReturn("../templates/tracesTemplate.csv");
        when(appProperties.getCsvOfflineStopsFileName()).thenReturn("../templates/stopsTemplate.csv");
    }

    @BeforeEach
    void init() {
        appDataManager = new AppDataManager(appProperties);
    }

    @Test
    void testDetermineAppDataDirectory() {
        Path appDataDirectory = appDataManager.getAppDataDirectory();
        assertNotNull(appDataDirectory);
        assertTrue(Files.exists(appDataDirectory));
    }

    @Test
    void testExtract() {
        try (MockedStatic<IDFMNetworkExtractor> mockedExtractor = Mockito.mockStatic(IDFMNetworkExtractor.class)) {
            IDFMNetworkDataService mockService = mock(IDFMNetworkDataService.class);
            mockedExtractor.when(() -> IDFMNetworkExtractor.extract(anyString(), anyString(), anyString(), anyString()))
                    .thenReturn(mockService);

            IDFMNetworkDataService result = appDataManager.extract();
            assertNotNull(result);
            mockedExtractor.verify(() -> IDFMNetworkExtractor.extract(anyString(), anyString(), anyString(), anyString()), times(1));
        }
    }

    @Test
    void testDeleteAppData() throws IOException {
        Path appDataDirectory = appDataManager.getAppDataDirectory();
        Files.createDirectories(appDataDirectory.resolve("testDir"));

        boolean result = appDataManager.deleteAppData(false);
        assertTrue(result);
        assertFalse(Files.exists(appDataDirectory.resolve("testDir")));
    }

    @Test
    void testGetTileResource() throws IOException {
        Resource resource = appDataManager.getTileResource(10, 517, 351);
        assertNotNull(resource);
        assertTrue(resource.exists());
    }

    @Test
    void testGetTileResourceNonValid() throws IOException {
        Resource resource = appDataManager.getTileResource(0, 0, 0);
        assertNotNull(resource);
        assertTrue(resource.exists());
    }

    @AfterAll
    static void tearDown() throws IOException {
        // Supprimer le dossier appDataManager.getAppDataDirectory() après les tests
        Path appDataDirectory = appDataManager.getAppDataDirectory();
        if (Files.exists(appDataDirectory)) {
            Files.walk(appDataDirectory)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
        }
    }
}