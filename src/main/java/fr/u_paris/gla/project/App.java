package fr.u_paris.gla.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import fr.u_paris.gla.project.graph.EmbeddedNeo4j;
import fr.u_paris.gla.project.graph.Parcours_Dijkstra;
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
                    SpringApplication.run(App.class, args);
                }
                if("--parcours-djk".equals(string)){
                    System.out.println("Parcours Application");
                    SpringApplication app = new SpringApplication(App.class);
                    // Désactive le démarrage du serveur web
                    app.setWebApplicationType(WebApplicationType.NONE);
                    app.setAdditionalProfiles("database");
                    ConfigurableApplicationContext context = app.run(args);
                    EmbeddedNeo4j embeddedNeo4j = context.getBean(EmbeddedNeo4j.class);
                    Parcours_Dijkstra recherche = new Parcours_Dijkstra(embeddedNeo4j.getGraphDb());
                    recherche.parcours();
                    context.close();
                }
                if("--parcours-a-star".equals(string)){
                    System.out.println("Parcours Application");
                    SpringApplication app = new SpringApplication(App.class);
                    // Désactive le démarrage du serveur web
                    app.setWebApplicationType(WebApplicationType.NONE);
                    app.setAdditionalProfiles("database");
                    ConfigurableApplicationContext context = app.run(args);
                    EmbeddedNeo4j embeddedNeo4j = context.getBean(EmbeddedNeo4j.class);
                    Parcours_A_Star recherche = new Parcours_A_Star(embeddedNeo4j.getGraphDb());
                    recherche.parcours();
                    context.close();
                }

                if("--c".equals(string)){
                    IDFMNetworkExtractor.extract("output.csv","scheduleMaker.csv");
                }
                if("--db".equals(string)){
                    System.out.println("Database Application");
                    SpringApplication app = new SpringApplication(App.class);
                    // Désactive le démarrage du serveur web
                    app.setWebApplicationType(WebApplicationType.NONE);
                    app.setAdditionalProfiles("database");
                    app.run(args);
                    // On ne coupe pas le contexte ici, car on veut garder la base de données ouverte
                }
                if("--delete-db".equals(string)){
                    SpringApplication app = new SpringApplication(App.class);
                    // Désactive le démarrage du serveur web
                    app.setWebApplicationType(WebApplicationType.NONE);
                    app.setAdditionalProfiles("delete-database");
                    ConfigurableApplicationContext context = app.run(args);

                    AppDataManager dataManager = context.getBean(AppDataManager.class);
                    boolean deleted = dataManager.deleteDatabase();
                    
                    if (deleted) {
                        System.out.println("Database directory successfully deleted.");
                    } else {
                        System.err.println("Failed to delete database directory.");
                    }
                    
                    context.close();
                }
            }
        }
    }
}
