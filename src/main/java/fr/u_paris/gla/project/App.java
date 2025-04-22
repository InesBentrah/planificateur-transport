package fr.u_paris.gla.project;

import java.awt.Desktop;
import java.net.URI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import fr.u_paris.gla.project.graph.EmbeddedNeo4j;
import fr.u_paris.gla.project.graph.Parcours;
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
        if(args.length == 0){
            System.out.println("Aucun argument spécifié");
            System.out.println("Utilisez --help pour afficher les options disponibles");
        }
        else {
            for (String string : args) {
                if("--help".equals(string)){
                    System.out.println("Usage: java -jar project.jar [options]");
                    System.out.println("Options:");
                    System.out.println("  --info\tAffiche les informations de l'application");
                    System.out.println("  --spring\tDémarrer l'application Spring Boot");
                    System.out.println("  --c\tExtraction des données IDFM");
                }
                if("--spring".equals(string)){
                    System.out.println("Spring Boot Application");
                    // Démarre l'application Spring Boot
                    ConfigurableApplicationContext app = SpringApplication.run(App.class, args);

                    // Une fois que l'application est lancée et que toutes nos classes sont chargées
                    // on peut récupérer le bean AppProperties pour accéder à ses propriétés
                    // et faire ce qu'on veut avec. Par exemple, on peut récupérer le port du serveur
                    // puis ouvrir le navigateur sur l'URL de l'application
                    AppProperties appProperties = app.getBean(AppProperties.class);
                    openBrowser("http://localhost:" + appProperties.getServerPort());
                }
                if("--parcours".equals(string)){
                    System.out.println("Parcours Application");
                    ConfigurableApplicationContext app = new SpringApplicationBuilder(App.class)
                    // Désactive le démarrage du serveur web
                    .web(WebApplicationType.NONE)
                    // Active le profile "database"
                    .profiles("database")
                    // Démarre l'application. Seuls les beans qui n'ont pas de profile ou qui ont le profile "database" seront chargés.
                    .run(args);

                    // Récupère le bean EmbeddedNeo4j
                    EmbeddedNeo4j embeddedNeo4j = app.getBean(EmbeddedNeo4j.class);

                    // à partir de là, on peut utiliser le bean embeddedNeo4j pour faire ce qu'on veut
                    Parcours recherche = new Parcours(embeddedNeo4j.getGraphDb());
                    recherche.parcours();

                    // Ferme le contexte pour fermer proprement l'application et libérer les ressources
                    app.close();
                }

                if("--c".equals(string)){
                    if(IDFMNetworkExtractor.extract("output.csv")){
                        System.out.println("Extraction reussie");
                    }
                    else{
                        System.out.println("Echec de l'extraction");
                    }
                }
                if("--db".equals(string)){
                    System.out.println("Database Application");
                    new SpringApplicationBuilder(App.class)
                    .web(WebApplicationType.NONE)
                    .profiles("database")
                    .run(args);
                    // On ne coupe pas le contexte ici, car on veut garder la base de données ouverte
                }
                if("--delete-appdata".equals(string)){
                    ConfigurableApplicationContext app = new SpringApplicationBuilder(App.class)
                    .web(WebApplicationType.NONE)
                    .profiles("delete-appdata")
                    .run(args);

                    AppDataManager dataManager = app.getBean(AppDataManager.class);
                    boolean deleted = dataManager.deleteAppData();
                    
                    if (deleted) {
                        System.out.println("Database directory successfully deleted.");
                    } else {
                        System.err.println("Failed to delete database directory.");
                    }
                    
                    app.close();
                }
            }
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
