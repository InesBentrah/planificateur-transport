package fr.u_paris.gla.project;

import java.awt.Desktop;
import java.net.URI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;


/**
 * Classe principale de l'application Spring Boot.
 * Cette classe sert de point d'entrée et gère les arguments de la ligne de commande
 *
 * @author Équipe Hydrogene
 * @version 5.0
 */
@SpringBootApplication
public class App {

    /**
     * Point d'entrée principal de l'application.
     * Traite les arguments de la ligne de commande pour déterminer le mode d'exécution :
     * --spring : Démarre l'application Spring Boot
     * --delete-appdata : Supprime les données de l'application
     *
     * @param args Arguments de la ligne de commande passés à l'application
     */
    public static void main(String[] args) {
        if (args.length == 0 || (args.length == 1 && args[0].equals("--spring"))) {
            // Par défaut, lance le mode Spring Boot
            System.out.println("Spring Boot Application (default)");
            ConfigurableApplicationContext app = SpringApplication.run(App.class, args);
            AppProperties appProperties = app.getBean(AppProperties.class);
            openBrowser("http://localhost:" + appProperties.getServerPort());
        } else if (args.length == 1) {
            String arg = args[0];
            switch (arg) {
                case "--help":
                    System.out.println("Usage: java -jar project.jar [option]");
                    System.out.println("Options:");
                    System.out.println("  --spring\tDémarrer l'application Spring Boot");
                    System.out.println("  --delete-appdata\tSupprimer les données de l'application");
                    break;
                case "--delete-appdata":
                    ConfigurableApplicationContext appDelete = new SpringApplicationBuilder(App.class)
                        .web(WebApplicationType.NONE)
                        .profiles("delete-appdata")
                        .run(args);
                    AppDataManager dataManager = appDelete.getBean(AppDataManager.class);
                    boolean deleted = dataManager.deleteAppData(true);
                    if (deleted) {
                        System.out.println("Database directory successfully deleted.");
                    } else {
                        System.err.println("Failed to delete database directory.");
                    }
                    appDelete.close();
                    break;
                default:
                    System.out.println("Argument inconnu : " + arg);
                    System.out.println("Utilisez --help pour afficher les options disponibles");
            }
        } else {
            System.out.println("Un seul argument est accepté.");
            System.out.println("Utilisez --help pour afficher les options disponibles");
        }
    }

    /**
     * Ouvre le navigateur par défaut à l'URL spécifiée.
     * Si le système ne supporte pas l'ouverture de l'URL, affiche un message pour l'indiquer.
     * @param url L'URL à ouvrir dans le navigateur
     */
    private static void openBrowser(String url) {
        String os = System.getProperty("os.name").toLowerCase();

        // Dans Docker, la fonction Desktop.isDesktopSupported() n'existe pas,
        // donc on prévoit un message d'erreur si l'OS est Linux et que DISPLAY est null
        if (os.contains("linux") && System.getenv("DISPLAY") == null) {
            System.out.println("Le mode graphique n'est pas disponible. Impossible d'ouvrir le navigateur.");
            System.out.println("Veuillez ouvrir " + url + " dans votre navigateur.");
            return;
        }

        // Force le mode graphique pour ouvrir le navigateur
        System.setProperty("java.awt.headless", "false");
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                System.out.println("Desktop n'est pas supporté. Impossible d'ouvrir le navigateur.");
                System.out.println("Veuillez ouvrir " + url + " dans votre navigateur.");
            }
        } catch (Exception e) {
            System.err.println("Impossible d'ouvrir le navigateur : " + e.getMessage());
            System.out.println("Veuillez ouvrir " + url + " dans votre navigateur.");
        }
    }
}
