package fr.u_paris.gla.project;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import fr.u_paris.gla.project.idfm.IDFMNetworkExtractor;
import jakarta.annotation.PostConstruct;
import lombok.Getter;

@Component
public final class AppDataManager {

    @Getter private Path appDataDirectory;
    @Getter private Path databaseDirectory;
    /** Le fichier CSV utilisé pour l'extraction des données IDFM. Il est créé dans le répertoire de la base de données. */
    @Getter private Path csvExtractPath;
    private Path csvStopsPath;
    private Path csvTracesPath;
    
    private final AppProperties appProperties;

    @Autowired
    public AppDataManager(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    /**
     * On met toute la logique d'initialisation dans un bloc PostConstruct
     * puisqu'elle dépend des valeurs injectées (avec les annotations Value ou Autowired).
     * <p>
     * Une fonction PostConstruct s'execute toujours après les Value et Autowired
     */
    @PostConstruct
    private void init() {
        appDataDirectory = determineAppDataDirectory();

        databaseDirectory = appDataDirectory.resolve(this.appProperties.getDatabaseFolderName());
        csvExtractPath = appDataDirectory.resolve(this.appProperties.getCsvExtractFileName());
        csvStopsPath = appDataDirectory.resolve(this.appProperties.getCsvStopsFileName());
        csvTracesPath = appDataDirectory.resolve(this.appProperties.getCsvTracesFileName());

        try {
            Files.createDirectories(databaseDirectory);
        } catch (IOException e) {
            System.err.println("Failed to create database directory: " + e.getMessage());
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
     * @param overwrite true si on veut écraser le fichier CSV existant, false sinon
     * @return true si l'extraction a réussi, false sinon
     */
    public boolean extract(boolean overwrite) {
        // On vérifie si le fichier CSV existe déjà, si oui, on ne fait rien
        if (Files.exists(csvExtractPath) && !overwrite) {
            System.out.println("CSV extract file already exists: " + csvExtractPath.toAbsolutePath());
            return true;
        }

        // On va essayer d'extraire le fichier CSV
        if(IDFMNetworkExtractor.extract(csvExtractPath.toString())) {
            System.out.println("CSV extract file created: " + csvExtractPath.toAbsolutePath());
            return true;
        } 
        else {
            // Si l'extraction échoue, on va se servir des versions offline des stops et traces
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
                if(IDFMNetworkExtractor.extract(csvExtractPath.toString(), csvTracesPath.toUri().toURL().toString(), csvStopsPath.toUri().toURL().toString())) {
                    System.out.println("CSV extract file created: " + csvExtractPath.toAbsolutePath());
                    return true;
                } else {
                    System.err.println("Failed to extract offline CSV files.");
                    return false;
                }
                
            } catch (URISyntaxException | IOException e) {
                System.err.println("Failed to copy offline CSV files: " + e.getMessage());
                return false;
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