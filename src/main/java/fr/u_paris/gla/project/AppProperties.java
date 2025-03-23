package fr.u_paris.gla.project;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/**
 * Classe de configuration des propriétés de l'application.
 * Cette classe utilise Spring Boot pour gérer les propriétés de configuration
 * avec le préfixe "app" dans le fichier de configuration.
 */
@Component
@ConfigurationProperties(prefix = "app")
@Getter @Setter
public class AppProperties {

    /** Valeur par défaut utilisée lorsqu'une propriété n'est pas spécifiée */
    private static final String UNSPECIFIED = "Unspecified";

    /** Nom de l'application */
    private String name = UNSPECIFIED;

    /** Version de l'application */
    private String version = UNSPECIFIED;

    /** Nom de l'équipe de développement */
    private String team = UNSPECIFIED;
}