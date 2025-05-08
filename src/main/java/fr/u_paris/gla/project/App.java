package fr.u_paris.gla.project;

import java.awt.Desktop;
import java.net.URI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import fr.u_paris.gla.project.graph.EmbeddedNeo4j;
import fr.u_paris.gla.project.graph.Parcours_Dijkstra;
import fr.u_paris.gla.project.graph.StopServices;
import fr.u_paris.gla.project.graph.Parcours_A_Star;
import fr.u_paris.gla.project.idfm.IDFMNetworkExtractor;


/**
 * Classe principale de l'application Spring Boot.
 * Cette classe sert de point d'entrée et gère les arguments de la ligne de commande
 * pour soit afficher les informations de l'application, soit démarrer l'application Spring Boot.
 *
 * @author Équipe Hydrogene
 * @version 1.0
 */
@SpringBootApplication
public class App {

    /**
     * Point d'entrée principal de l'application.
     * Traite les arguments de la ligne de commande pour déterminer le mode d'exécution :
     * --info : Affiche les informations de l'application
     * --spring : Démarre l'application Spring Boot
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
                    System.out.println("  --c\tExtraction des données IDFM");
                    System.out.println("  --parcours-djk\tLancer le parcours Dijkstra");
                    System.out.println("  --parcours-a-star\tLancer le parcours A*");
                    System.out.println("  --db\tLancer la base de données");
                    System.out.println("  --delete-appdata\tSupprimer les données de l'application");
                    break;
                case "--parcours-djk":
                    System.out.println("Parcours Application");
                    ConfigurableApplicationContext appDJK = new SpringApplicationBuilder(App.class)
                        .web(WebApplicationType.NONE)
                        .profiles("database")
                        .run(args);
                    EmbeddedNeo4j embeddedNeo4j = appDJK.getBean(EmbeddedNeo4j.class);
                    StopServices stopServices = appDJK.getBean(StopServices.class);
                    Parcours_Dijkstra recherche = new Parcours_Dijkstra(embeddedNeo4j, stopServices);
                    recherche.parcours();
                    appDJK.close();
                    break;
                case "--parcours-a-star":
                    System.out.println("Parcours Application");
                    ConfigurableApplicationContext appAStar = new SpringApplicationBuilder(App.class)
                        .web(WebApplicationType.NONE)
                        .profiles("database")
                        .run(args);
                    EmbeddedNeo4j embeddedNeo4jA = appAStar.getBean(EmbeddedNeo4j.class);
                    StopServices stopServicesA = appAStar.getBean(StopServices.class);
                    Parcours_A_Star rechercheA = new Parcours_A_Star(embeddedNeo4jA, stopServicesA);
                    rechercheA.parcours();
                    appAStar.close();
                    break;
                case "--c":
                    IDFMNetworkExtractor.extract("output.csv", "scheduleMaker.csv", AppDataManager.TRACE_FILE_URL, AppDataManager.STOPS_FILE_URL);
                    break;
                case "--db":
                    System.out.println("Database Application");
                    new SpringApplicationBuilder(App.class)
                        .web(WebApplicationType.NONE)
                        .profiles("database")
                        .run(args);
                    // On ne coupe pas le contexte ici, car on veut garder la base de données ouverte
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
