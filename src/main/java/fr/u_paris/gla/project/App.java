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
                if("--parcours-djk".equals(string)){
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
                    StopServices stopServices = app.getBean(StopServices.class);

                    // à partir de là, on peut utiliser le bean embeddedNeo4j pour faire ce qu'on veut
                    Parcours_Dijkstra recherche = new Parcours_Dijkstra(embeddedNeo4j,stopServices);
                    recherche.parcours();

                    // Ferme le contexte pour fermer proprement l'application et libérer les ressources
                    app.close();
                }
                if("--parcours-a-star".equals(string)){
                    System.out.println("Parcours Application");
                    ConfigurableApplicationContext app = new SpringApplicationBuilder(App.class)
                    .web(WebApplicationType.NONE)
                    .profiles("database")
                    .run(args);

                    EmbeddedNeo4j embeddedNeo4j = app.getBean(EmbeddedNeo4j.class);
                    StopServices stopServices = app.getBean(StopServices.class);
                    Parcours_A_Star recherche = new Parcours_A_Star(embeddedNeo4j,stopServices);
                    recherche.parcours();
                    app.close();
                }

                if("--c".equals(string)){
                    IDFMNetworkExtractor.extract("output.csv","scheduleMaker.csv", AppDataManager.TRACE_FILE_URL, AppDataManager.STOPS_FILE_URL);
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
                    boolean deleted = dataManager.deleteAppData(true);
                    
                    if (deleted) {
                        System.out.println("Database directory successfully deleted.");
                    } else {
                        System.err.println("Failed to delete database directory.");
                    }
                    
                    app.close();
                }
                if("--findclosest".equals(string)){
                    System.out.println("Closest Node");
                    ConfigurableApplicationContext app = new SpringApplicationBuilder(App.class)
                    .web(WebApplicationType.NONE)
                    .profiles("database")
                    .run(args);
                
                    StopServices stopService = app.getBean(StopServices.class);

                    // Test avec plusieurs emplacements
                    //testPerformance(stopService, 48.8566, 2.3522, "Hôtel de Ville (Paris)");
                    //testPerformance(stopService, 48.858712120757964, 2.294478686597816, "Tour Eiffel");
                    //testPerformance(stopService, 48.831139705167736, 2.4392275259633136, "Bois de Vincennes");
                    
                    app.close();
                }
            }
        }
    }

    /**
     * Méthode utilitaire améliorée pour tester la performance de findClosestNode
     */
   /* private static void testPerformance(StopServices stopService, double lat, double lon, String locationName) {
        System.out.println("\n--- Test avec " + locationName + " ---");
        
        int iterations = 5;  // Nombre d'itérations pour chaque méthode
        boolean startWithV1 = true;  // Alterne entre v1 et v2 pour équilibrer les effets de JIT
        
        double totalTimeV1 = 0;
        double totalTimeV2 = 0;
        
        // Phase d'échauffement (warm-up) - non mesurée
        System.out.println("Échauffement...");
        stopService.findClosestNode(lat, lon);
        stopService.findClosestNode2(lat, lon);
        
        System.out.println("Benchmark en cours...");
        for (int i = 0; i < iterations; i++) {
            long startTime, endTime;
            
            // Alterne l'ordre d'exécution pour chaque itération
            if ((i % 2 == 0 && startWithV1) || (i % 2 != 0 && !startWithV1)) {
                // Exécute v1 puis v2
                startTime = System.nanoTime();
                stopService.findClosestNode(lat, lon);
                endTime = System.nanoTime();
                totalTimeV1 += (endTime - startTime) / 1_000_000.0;
                
                startTime = System.nanoTime();
                stopService.findClosestNode2(lat, lon);
                endTime = System.nanoTime();
                totalTimeV2 += (endTime - startTime) / 1_000_000.0;
            } else {
                // Exécute v2 puis v1
                startTime = System.nanoTime();
                stopService.findClosestNode2(lat, lon);
                endTime = System.nanoTime();
                totalTimeV2 += (endTime - startTime) / 1_000_000.0;
                
                startTime = System.nanoTime();
                stopService.findClosestNode(lat, lon);
                endTime = System.nanoTime();
                totalTimeV1 += (endTime - startTime) / 1_000_000.0;
            }
        }
        
        // Affichage du nœud le plus proche (une seule fois)
        System.out.println("Closest Node: " + stopService.findClosestNode(lat, lon));
        
        // Affichage des performances moyennes
        System.out.println("Temps d'exécution moyen findClosestNode_v1 : " + (totalTimeV1 / iterations) + " ms");
        System.out.println("Temps d'exécution moyen findClosestNode_v2 : " + (totalTimeV2 / iterations) + " ms");
        System.out.println("v2 est " + (totalTimeV1 / totalTimeV2) + "x plus rapide que v1");
    }
*/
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
