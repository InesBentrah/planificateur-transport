package fr.u_paris.gla.project;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

/**
 * Classe de configuration des propriétés de l'application.
 * Cette classe utilise Spring Boot pour gérer les propriétés de configuration
 * avec le préfixe "app" dans le fichier de configuration.
 */
@Configuration
@PropertySource("classpath:application.properties")
public class AppProperties {

    @Autowired
    private Environment env;

    public String getConfigValue(String configKey){
        return env.getProperty(configKey);
    }
}