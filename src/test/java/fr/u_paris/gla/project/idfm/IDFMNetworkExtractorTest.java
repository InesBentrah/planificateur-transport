package fr.u_paris.gla.project.idfm;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.io.TempDir;

import fr.u_paris.gla.project.AppDataManager;

/**
 * Tests unitaires pour la classe IDFMNetworkExtractor.
 * Vérifie l'extraction et le traitement des données du réseau IDFM.
 */
class IDFMNetworkExtractorTest {

    /** Délai d'attente pour la vérification de la connexion internet */
    private static final int INTERNET_TIMEOUT = 5000;

    /** Dossier de test pour les fichiers de données */
    private static final String TEST_DIR = "src/test/resources/idfm";

    /** Dossier temporaire pour les fichiers de test */
    @TempDir
    private static File tempDir;
    
    /** Fichier de sortie pour les tests de template */
    private static File outputFileTemplate;
    /** Fichier de sortie pour les tests de l'API */
    private static File outputFileAPI;
    /** Fichier de sortie pour le planificateur d'horaires */
    private static File scheduleMakerFile;

    @BeforeAll
    static void setUp() {
        // Créer le dossier de test s'il n'existe pas
        new File(TEST_DIR).mkdirs();

        // Initialiser les fichiers de sortie
        outputFileTemplate = new File(TEST_DIR, "test-output-template.csv");
        outputFileAPI = new File(TEST_DIR, "test-output-api.csv");
        scheduleMakerFile = new File(TEST_DIR, "scheduleMaker.csv");

        // Supprimer les fichiers de sortie s'ils existent déjà
        if (outputFileTemplate.exists()) {
            outputFileTemplate.delete();
        }
        if (outputFileAPI.exists()) {
            outputFileAPI.delete();
        }
    }
    
    /**
     * Vérifie que la méthode extract crée bien le fichier de sortie.
     * On ne se sert pas directement des fichiers template pour éviter tout problème de modification des templates.
     * Pour cela, on copie leur contenu dans des fichiers de test, dans le dossier temporaire.
     */
    @Test
    void testExtract_CreatesOutputFile_Templates() throws IOException {
        // Given
        File tracesFile = new File(tempDir, "traces.csv");
        File stopsFile = new File(tempDir, "stops.csv");
        
        // Copier le contenu des fichiers template
        String tracesContent = Files.readString(java.nio.file.Path.of("src/test/resources/templates/tracesTemplate.csv"));
        String stopsContent = Files.readString(java.nio.file.Path.of("src/test/resources/templates/stopsTemplate.csv"));
        
        // Créer les fichiers de test avec les données réelles
        Files.writeString(tracesFile.toPath(), tracesContent);
        Files.writeString(stopsFile.toPath(), stopsContent);
    
        // When
        String tracesUrl = tracesFile.toURI().toURL().toString();
        String stopsUrl = stopsFile.toURI().toURL().toString();
        IDFMNetworkExtractor.extract(outputFileTemplate.getAbsolutePath(), scheduleMakerFile.getAbsolutePath(), tracesUrl, stopsUrl);

        // Then
        assertTrue(outputFileTemplate.exists(), "Le fichier de sortie devrait être créé");
        List<String> lines = Files.readAllLines(outputFileTemplate.toPath());
        assertFalse(lines.isEmpty(), "Le fichier de sortie ne devrait pas être vide");
    }

    /**
     * Vérifie que la méthode extract crée bien le fichier de sortie.
     */
    @Test
    void testExtract_CreatesOutputFile_API() throws IOException {
        if(!isInternetAvailable()) {
            System.out.println("Internet is not available, skipping test");
            return;
        }
        // When
        IDFMNetworkExtractor.extract(outputFileAPI.getAbsolutePath(), scheduleMakerFile.getAbsolutePath(), AppDataManager.TRACE_FILE_URL, AppDataManager.STOPS_FILE_URL);

        // Then
        assertTrue(outputFileAPI.exists(), "Le fichier de sortie devrait être créé");
        List<String> lines = Files.readAllLines(outputFileAPI.toPath());
        assertFalse(lines.isEmpty(), "Le fichier de sortie ne devrait pas être vide");
    }

    private boolean isInternetAvailable() {
        try {
            // Test les deux URLs de l'API
            System.out.println("Vérification de l'accès aux APIs IDFM...");
            
            // Test l'URL des traces
            java.net.URL traceUrl = new java.net.URL(AppDataManager.TRACE_FILE_URL);
            java.net.HttpURLConnection traceConnection = (java.net.HttpURLConnection) traceUrl.openConnection();
            traceConnection.setRequestMethod("HEAD");
            traceConnection.setConnectTimeout(INTERNET_TIMEOUT);
            int traceResponseCode = traceConnection.getResponseCode();
            System.out.println("Code réponse API traces: " + traceResponseCode);
            
            // Test l'URL des arrêts
            java.net.URL stopsUrl = new java.net.URL(AppDataManager.STOPS_FILE_URL);
            java.net.HttpURLConnection stopsConnection = (java.net.HttpURLConnection) stopsUrl.openConnection();
            stopsConnection.setRequestMethod("HEAD");
            stopsConnection.setConnectTimeout(INTERNET_TIMEOUT);
            int stopsResponseCode = stopsConnection.getResponseCode();
            System.out.println("Code réponse API arrêts: " + stopsResponseCode);
            
            return (traceResponseCode == 200 && stopsResponseCode == 200);
            
        } catch (IOException e) {
            System.err.println("Erreur lors du test des APIs: " + e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie le traitement d'un JSON valide contenant des coordonnées.
     */
    @Test
    void testBuildPaths_WithValidJSON() {
        // Given
        String json = """
            {
                "coordinates": [
                    [
                        [2.3522, 48.8566],
                        [2.3508, 48.8582]
                    ]
                ]
            }""";
        
        // When
        List<Path> paths = IDFMNetworkExtractor.buildPaths(json);
        
        // Then
        assertNotNull(paths, "La liste des chemins ne devrait pas être null");
        assertEquals(1, paths.size(), "Il devrait y avoir un seul chemin");
        assertEquals(2, paths.get(0).size(), "Le chemin devrait contenir deux arrêts");
        
        StopEntry firstStop = paths.get(0).get(0);
        assertTrue(firstStop instanceof UnidentifiedStopEntry, "Le premier arrêt devrait être non identifié");
        assertEquals(2.3522, firstStop.longitude, "La longitude devrait correspondre");
        assertEquals(48.8566, firstStop.latitude, "La latitude devrait correspondre");

        StopEntry secondStop = paths.get(0).get(1);
        assertTrue(secondStop instanceof UnidentifiedStopEntry, "Le deuxième arrêt devrait être non identifié");
        assertEquals(2.3508, secondStop.longitude, "La longitude devrait correspondre");
        assertEquals(48.8582, secondStop.latitude, "La latitude devrait correspondre");
    }

    /**
     * Vérifie que le JSON invalide est géré correctement.
     */
    @Test
    void testBuildPaths_WithInvalidJSON() {
        // Given
        String invalidJson = "invalid json";
        
        // When
        List<Path> paths = IDFMNetworkExtractor.buildPaths(invalidJson);
        
        // Then
        assertTrue(paths.isEmpty(), "La liste devrait être vide pour un JSON invalide");
    }

    /**
     * Vérifie que les traces avec des arrêts non identifiés sont supprimées.
     */
    @Test
    void testCleanTraces_WithUnidentifiedStops() {
        // Given
        Map<String, TraceEntry> traces = new HashMap<>();
        TraceEntry trace = new TraceEntry("Line1", "type", "1");
        Path stops = new Path(
            List.of(
            new UnidentifiedStopEntry(2.3522, 48.8566),
            new StopEntry("Stop2", 2.3508, 48.8582)
        ));
        trace.addPath(stops);
        traces.put("1", trace);

        // When
        IDFMNetworkExtractor.cleanTraces(traces);

        // Then
        assertTrue(traces.isEmpty(), "Les traces avec des arrêts non résolus devraient être supprimées");
    }

    /**
     * Vérifie que les traces avec tous les arrêts identifiés sont conservées.
     */
    @Test
    void testCleanTraces_WithIdentifiedStops() {
        // Given
        Map<String, TraceEntry> traces = new HashMap<>();
        TraceEntry trace = new TraceEntry("Line1", "type", "1");
        Path stops = new Path(
            List.of(
            new StopEntry("Stop1", 2.3522, 48.8566),
            new StopEntry("Stop2", 2.3508, 48.8582)
        ));
        trace.addPath(stops);
        traces.put("1", trace);

        // When
        IDFMNetworkExtractor.cleanTraces(traces);

        // Then
        assertFalse(traces.isEmpty(), "Les traces avec tous les arrêts identifiés devraient être conservées");
        assertEquals(1, traces.size(), "Il devrait rester une trace");
    }
}