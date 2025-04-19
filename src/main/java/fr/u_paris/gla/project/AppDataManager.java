package fr.u_paris.gla.project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import lombok.Getter;

@Component
public final class AppDataManager {

    @Getter private Path appDataDirectory;
    @Getter private Path databaseDirectory;
    /** Le fichier CSV utilisé pour l'extraction des données IDFM. Il est créé dans le répertoire de la base de données. */
    @Getter private Path csvPath;
    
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
    public void init() {
        appDataDirectory = determineAppDataDirectory();
        databaseDirectory = appDataDirectory.resolve(this.appProperties.getDatabaseFolderName());
        csvPath = databaseDirectory.resolve(this.appProperties.getCsvFileName());

        try {
            Files.createDirectories(databaseDirectory);
        } catch (IOException e) {
            System.err.println("Failed to create database directory: " + e.getMessage());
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
     * Deletes the database directory and all its contents
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteDatabase() {
        Path dbDir = getDatabaseDirectory();
        String dbDirPath = dbDir.toAbsolutePath().toString();
        System.out.println("Deleting database directory : " + dbDirPath);
        System.out.println("Are you sure ? (y/n)");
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
        // Proceed with deletion if user confirmed
        if (Files.exists(dbDir)) {
            try {
                Files.walk(dbDir)
                    .sorted(java.util.Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(java.io.File::delete);
                return true;
            } catch (IOException e) {
                System.err.println("Failed to delete database directory: " + e.getMessage());
                return false;
            }
        }
        return true; // Directory doesn't exist, so consider it successfully deleted
    }
}