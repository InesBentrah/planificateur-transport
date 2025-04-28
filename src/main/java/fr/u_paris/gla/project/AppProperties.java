package fr.u_paris.gla.project;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.Getter;

import org.springframework.beans.factory.annotation.Value;

/**
 * Classe de configuration des propriétés de l'application.
 * Cette classe utilise Spring Boot pour gérer les propriétés de configuration
 * avec le préfixe "app" dans le fichier de configuration.
 */
@Configuration
@PropertySource("classpath:application.properties")
@Getter
public class AppProperties {

    @Value("${app.name}")
    private String appName;

    @Value("${app.database.folder}")
    private String databaseFolderName;

    @Value("${app.csv.extract.file}")
    private String csvExtractFileName;
    @Value("${app.csv.stops.file}")
    private String csvStopsFileName;
    @Value("${app.csv.traces.file}")
    private String csvTracesFileName;
    @Value("${app.csv.schedule.file}")
    private String csvScheduleFileName;

    @Value("${app.csv.offline.stops.file}")
    private String csvOfflineStopsFileName;
    @Value("${app.csv.offline.traces.file}")
    private String csvOfflineTracesFileName;

    @Value("${server.port}")
    private int serverPort;
}