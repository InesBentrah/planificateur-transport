package fr.u_paris.gla.project;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import fr.u_paris.gla.project.idfm.IDFMNetworkDataService;
import fr.u_paris.gla.project.idfm.IDFMNetworkExtractor;
import jakarta.annotation.PostConstruct;
import lombok.Getter;

/**
 * Classe de gestion des données de l'application (fichiers, dossiers, extraction IDFM, etc.).
 */
@Component
public final class AppDataManager {

    /** URL de l'API IDFM pour les traces des lignes */
    public static final String TRACE_FILE_URL = "https://data.iledefrance-mobilites.fr/api/explore/v2.1/catalog/datasets/traces-des-lignes-de-transport-en-commun-idfm/exports/csv?lang=fr&timezone=Europe%2FBerlin&use_labels=true&delimiter=%3B";
    /** URL de l'API IDFM pour les arrêts */
    public static final String STOPS_FILE_URL = "https://data.iledefrance-mobilites.fr/api/explore/v2.1/catalog/datasets/arrets-lignes/exports/csv?lang=fr&timezone=Europe%2FBerlin&use_labels=true&delimiter=%3B";

    /** Répertoire principal des données de l'application.*/
    @Getter private final Path appDataDirectory;

    /** Répertoire de la base de données.*/
    @Getter private final Path databaseDirectory;

    /** Fichier CSV d'extraction des données IDFM.*/
    @Getter private final Path csvExtractPath;

    /** Fichier CSV des arrêts.*/
    private final Path csvStopsPath;

    /** Fichier CSV des traces.*/
    private final Path csvTracesPath;

    /** Fichier CSV des horaires.*/
    private final Path csvSchedulePath;

    /** Propriétés de l'application.*/
    private final AppProperties appProperties;

    /** Service de données réseau IDFM.*/
    @Getter private IDFMNetworkDataService idfmNetworkDataService;

    /**
     * Constructeur de AppDataManager.
     * @param appProperties Propriétés de l'application
     */
    @Autowired
    public AppDataManager(AppProperties appProperties) {
        this.appProperties = appProperties;
        appDataDirectory = determineAppDataDirectory();

        databaseDirectory = appDataDirectory.resolve(this.appProperties.getDatabaseFolderName());
        csvExtractPath = appDataDirectory.resolve(this.appProperties.getCsvExtractFileName());
        csvStopsPath = appDataDirectory.resolve(this.appProperties.getCsvStopsFileName());
        csvTracesPath = appDataDirectory.resolve(this.appProperties.getCsvTracesFileName());
        csvSchedulePath = appDataDirectory.resolve(this.appProperties.getCsvScheduleFileName());

        try {
            Files.createDirectories(databaseDirectory);
            System.out.println("Database directory created: " + databaseDirectory.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to create database directory: " + e.getMessage());
        }
    }

    /**
     * Initialise le service de données réseau IDFM.
     */
    @PostConstruct
    public void initialize() {
        this.idfmNetworkDataService = extract();
    }

    /**
     * Met à jour les fichiers de traces et de stops :
     * - Tente de télécharger les deux fichiers depuis l'API et les place dans les chemins cibles (remplace toujours).
     * - Si le téléchargement échoue, vérifie si chaque fichier existe déjà, sinon copie la version offline.
     */
    private void updateTracesAndStopsFiles() {
        boolean tracesOk = false;
        boolean stopsOk = false;

        // Essayer de télécharger les fichiers depuis l'API
        try {
            try (var in = new URL(TRACE_FILE_URL).openStream()) {
                Files.copy(in, csvTracesPath, StandardCopyOption.REPLACE_EXISTING);
                tracesOk = true;
                System.out.println("Traces file downloaded and updated: " + csvTracesPath.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Failed to download traces file: " + e.getMessage());
        }

        try {
            try (var in = new URL(STOPS_FILE_URL).openStream()) {
                Files.copy(in, csvStopsPath, StandardCopyOption.REPLACE_EXISTING);
                stopsOk = true;
                System.out.println("Stops file downloaded and updated: " + csvStopsPath.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Failed to download stops file: " + e.getMessage());
        }

        // Si le téléchargement a échoué pour l'un ou l'autre, vérifier et copier la version offline si besoin
        if (!tracesOk) {
            if (!Files.exists(csvTracesPath)) {
                try {
                    Path offlineTracesPath = Path.of(getClass().getResource("/static/" + this.appProperties.getCsvOfflineTracesFileName()).toURI());
                    Files.copy(offlineTracesPath, csvTracesPath, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("Offline traces file copied to: " + csvTracesPath.toAbsolutePath());
                } catch (Exception ex) {
                    System.err.println("Failed to copy offline traces file: " + ex.getMessage());
                }
            } else {
                System.out.println("Traces file already exists, no offline copy needed.");
            }
        }

        if (!stopsOk) {
            if (!Files.exists(csvStopsPath)) {
                try {
                    Path offlineStopsPath = Path.of(getClass().getResource("/static/" + this.appProperties.getCsvOfflineStopsFileName()).toURI());
                    Files.copy(offlineStopsPath, csvStopsPath, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("Offline stops file copied to: " + csvStopsPath.toAbsolutePath());
                } catch (Exception ex) {
                    System.err.println("Failed to copy offline stops file: " + ex.getMessage());
                }
            } else {
                System.out.println("Stops file already exists, no offline copy needed.");
            }
        }
    }

    /**
     * Fonction qui va permettre d'extraire via IDFMNetworkExtractor dans le fichier CSV situé dans {@link #csvExtractPath}
     * <ul>
     * <li> Etape 1 : Vérifier si le fichier CSV existe déjà, si oui, on ne fait rien </li>
     * <li> Etape 2 : Si le fichier n'existe pas, on va appeler IDFMNetworkExtractor.extract() pour l'extraire </li>
     * <li> Etape 3 : Si l'extraction échoue, cela veut dire que la machine n'a pas accès à Internet, on va donc se servir des versions offline des stops et traces </li>
     * <li> Etape 4 : On va copier les fichiers CSV offline dans le répertoire de l'application puis s'en servir </li>
     * </ul>
     * @return IDFMNetworkDataService si l'extraction a réussi, null sinon
     */
    public IDFMNetworkDataService extract() {
        // Mettre à jour les fichiers de traces et de stops
        updateTracesAndStopsFiles();

        // On tente d'extraire avec les fichiers (qu'ils soient nouveaux ou déjà présents)
        IDFMNetworkDataService idfmNetworkDataService = IDFMNetworkExtractor.extract(
            csvExtractPath.toString(),
            csvSchedulePath.toString(),
            csvTracesPath.toUri().toString(),
            csvStopsPath.toUri().toString()
        );
        if (idfmNetworkDataService != null) {
            System.out.println("CSV extract file created: " + csvExtractPath.toAbsolutePath());
            return idfmNetworkDataService;
        }
        System.err.println("Failed to extract offline CSV files.");
        return null;
    }
    
    /**
     * Détermine le répertoire de données de l'application selon l'OS.
     * @return Chemin du dossier de données
     */
    private Path determineAppDataDirectory() {
        String appName = this.appProperties.getAppName();
        
        // Get OS-specific app data location
        Path appData;
        String os = System.getProperty("os.name").toLowerCase();
        
        if (os.contains("win")) {
            // Windows: AppData\Local
            appData = Path.of(System.getenv("LOCALAPPDATA"), appName);
        } else if (os.contains("mac")) {
            // macOS: ~/Library/Application Support
            appData = Path.of(System.getProperty("user.home"), "Library", "Application Support", appName);
        } else {
            // Linux/Unix: ~/.local/share
            appData = Path.of(System.getProperty("user.home"), ".local", "share", appName);
        }
        
        try {
            Files.createDirectories(appData);
        } catch (IOException e) {
            // Fallback to user home directory
            appData = Path.of(System.getProperty("user.dir"), appName);
            try {
                Files.createDirectories(appData);
            } catch (IOException ex) {
                System.err.println("Failed to create application data directory: " + ex.getMessage());
            }
        }
        
        return appData;
    }

    /**
     * Supprime tout le contenu du dossier appDataDirectory (y compris sous-dossiers et fichiers)
     * @param requireConfirmation true si une confirmation est requise avant la suppression, false sinon
     * @return true si la suppression a réussi, false sinon
     */
    public boolean deleteAppData(boolean requireConfirmation) {
        System.out.println("Deleting all contents of application data directory: " + appDataDirectory.toAbsolutePath());
        if(requireConfirmation){
            System.out.println("This action is irreversible. Do you want to proceed ? (y/n)");
            try {
                int response = System.in.read();
                if (response != 'y' && response != 'Y') {
                    System.out.println("Deletion cancelled.");
                    return false;
                }
            } catch (IOException e) {
                System.err.println("Failed to read input: " + e.getMessage());
                return false;
            }
        }
        if (Files.exists(appDataDirectory)) {
            try {
                Files.list(appDataDirectory).forEach(path -> {
                    try {
                        Files.walk(path)
                            .sorted(java.util.Comparator.reverseOrder())
                            .map(Path::toFile)
                            .forEach(java.io.File::delete);
                    } catch (IOException e) {
                        System.err.println("Failed to delete: " + path + " - " + e.getMessage());
                    }
                });
                System.out.println("All contents of application data directory deleted.");
            } catch (IOException e) {
                System.err.println("Failed to delete contents of application data directory: " + e.getMessage());
                return false;
            }
        } else {
            System.out.println("Application data directory does not exist.");
        }
        return true;
    }

    /**
     * Retourne la tuile demandée sous forme de Resource.
     * @param z le niveau de zoom
     * @param x la coordonnée x de la tuile
     * @param y la coordonnée y de la tuile
     * @return la tuile demandée sous forme de Resource
     * 
     * @throws IOException si la tuile n'existe pas ou si une erreur d'entrée/sortie se produit
     */
    public Resource getTileResource(int z, int x, int y) throws IOException {
        String tilePath = String.format("static/tiles/%d/%d/%d.png", z, x, y);
        Resource resource = new ClassPathResource(tilePath);
        
        // Vérifier si la tuile existe
        if (resource.exists()) {
            return resource;
        } else {
            // Retourner une tuile vide ou par défaut si la tuile demandée n'existe pas
            Resource emptyTile = new ClassPathResource("static/empty.png");
            if (emptyTile.exists()) {
                return emptyTile;
            } else {
                System.err.println("Empty tile not found: " + emptyTile.getFilename());
                throw new IOException("Empty tile not found: " + emptyTile.getFilename());
            }
        }        
    }
}