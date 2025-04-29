package fr.u_paris.gla.project;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import fr.u_paris.gla.project.idfm.IDFMNetworkDataService;
import fr.u_paris.gla.project.idfm.IDFMNetworkExtractor;
import lombok.Getter;

@Component
public final class AppDataManager {

    /** URL de l'API IDFM pour les traces des lignes */
    public static final String TRACE_FILE_URL = "https://data.iledefrance-mobilites.fr/api/explore/v2.1/catalog/datasets/traces-des-lignes-de-transport-en-commun-idfm/exports/csv?lang=fr&timezone=Europe%2FBerlin&use_labels=true&delimiter=%3B";
    /** URL de l'API IDFM pour les arrêts */
    public static final String STOPS_FILE_URL = "https://data.iledefrance-mobilites.fr/api/explore/v2.1/catalog/datasets/arrets-lignes/exports/csv?lang=fr&timezone=Europe%2FBerlin&use_labels=true&delimiter=%3B";

    @Getter private final Path appDataDirectory;
    @Getter private final Path databaseDirectory;
    /** Le fichier CSV utilisé pour l'extraction des données IDFM. Il est créé dans le répertoire de la base de données. */
    @Getter private final Path csvExtractPath;
    private final Path csvStopsPath;
    private final Path csvTracesPath;
    private final Path csvSchedulePath;
    
    private final AppProperties appProperties;

    @Getter private final IDFMNetworkDataService idfmNetworkDataService;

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

        this.idfmNetworkDataService = extract();
    }

    /**
     * Fonction qui va permettre d'extraire via IDFMNetworkExtractor dans le fichier CSV situé dans {@link #csvExtractPath}
     * <ul>
     * <li> Etape 1 : Vérifier si le fichier CSV existe déjà, si oui, on ne fait rien </li>
     * <li> Etape 2 : Si le fichier n'existe pas, on va appeler IDFMNetworkExtractor.extract() pour l'extraire </li>
     * <li> Etape 3 : Si l'extraction échoue, cela veut dire que la machine n'a pas accès à Internet, on va donc se servir des versions offline des stops et traces </li>
     * <li> Etape 4 : On va copier les fichiers CSV offline dans le répertoire de l'application puis s'en servir </li>
     * </ul>
     * @return true si l'extraction a réussi, false sinon
     */
    public IDFMNetworkDataService extract() {
        IDFMNetworkDataService idfmNetworkDataService = IDFMNetworkExtractor.extract(csvExtractPath.toString(), csvSchedulePath.toString(), AppDataManager.TRACE_FILE_URL, AppDataManager.STOPS_FILE_URL);
        // On va essayer d'extraire le fichier CSV
        if(idfmNetworkDataService != null) {
            System.out.println("CSV extract file created: " + csvExtractPath.toAbsolutePath());
            return idfmNetworkDataService;
        } 
        else {
            // Si l'extraction échoue (sûrement à cause du fait que la machine n'est pas connectée à Internet),
            // on va se servir des versions offline des stops et traces
            System.out.println("Failed to extract CSV. Using offline versions.");
            try {
                // Copier les fichiers CSV qui sont dans le JAR (qui sont dans le dossier static) vers le répertoire de l'application
                Path offlineStopsPath = Path.of(getClass().getResource("/static/" + this.appProperties.getCsvOfflineStopsFileName()).toURI());
                Path offlineTracesPath = Path.of(getClass().getResource("/static/" + this.appProperties.getCsvOfflineTracesFileName()).toURI());
                Files.copy(offlineStopsPath, csvStopsPath);
                Files.copy(offlineTracesPath, csvTracesPath);
                System.out.println("Offline CSV files copied to: " + appDataDirectory.toAbsolutePath());
                System.out.println("CSV stops file: " + csvStopsPath.toAbsolutePath());
                System.out.println("CSV traces file: " + csvTracesPath.toAbsolutePath());

                System.out.println("Begining the extraction of the offline CSV files...");
                idfmNetworkDataService = IDFMNetworkExtractor.extract(csvExtractPath.toString(), csvSchedulePath.toUri().toURL().toString(), csvTracesPath.toUri().toURL().toString(), csvStopsPath.toUri().toURL().toString());
                if(idfmNetworkDataService != null) {
                    System.out.println("CSV extract file created: " + csvExtractPath.toAbsolutePath());
                    return idfmNetworkDataService;
                } else {
                    System.err.println("Failed to extract offline CSV files.");
                    return null;
                }
                
            } catch (URISyntaxException | IOException e) {
                System.err.println("Failed to copy offline CSV files: " + e.getMessage());
                return null;
            }
        }
    }
    
    /**
     * Returns an appropriate application data directory based on OS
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
     * @return true si la suppression a réussi, false sinon
     */
    public boolean deleteAppData() {
        System.out.println("Deleting all contents of application data directory: " + appDataDirectory.toAbsolutePath());
        System.out.println("Are you sure? (y/n)");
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