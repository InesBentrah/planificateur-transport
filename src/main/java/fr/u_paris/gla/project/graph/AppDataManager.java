package fr.u_paris.gla.project.graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import fr.u_paris.gla.project.AppProperties;
import jakarta.annotation.PostConstruct;

@Component
public final class AppDataManager {

    private Path databaseDirectory;
    
    @Autowired
    private AppProperties appProperties;

    @PostConstruct
    public void init() {
        databaseDirectory = getAppDataDirectory();
    }
    
    /**
     * Returns an appropriate application data directory based on OS
     */
    private Path getAppDataDirectory() {
        String appName = appProperties.getConfigValue("app.name");
        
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
            appData = Path.of(System.getProperty("user.home"), "." + appName);
            try {
                Files.createDirectories(appData);
            } catch (IOException ex) {
                System.err.println("Failed to create application data directory: " + ex.getMessage());
            }
        }
        
        return appData.resolve("graph-db");
    }
    
    public Path getDatabaseDirectory() {
        return databaseDirectory;
    }
}