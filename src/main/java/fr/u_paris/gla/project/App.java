package fr.u_paris.gla.project;

import java.io.PrintStream;
import java.io.IOException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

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
                if ("--info".equals(string)) {
                    SpringApplication app = new SpringApplication(App.class);
                    // Désactive le démarrage du serveur web
                    app.setWebApplicationType(WebApplicationType.NONE);
                    ConfigurableApplicationContext context = app.run(args);
                    AppProperties props = context.getBean(AppProperties.class);
                    printAppInfos(System.out, props);
                    context.close(); // Ferme proprement le contexte après utilisation
                }
                if("--spring".equals(string)){
                    System.out.println("Spring Boot Application");
                    SpringApplication.run(App.class, args);
                }

                if("--db".equals(string)){
                    System.out.println("Database Application");
                    try {
                        fr.u_paris.gla.project.graph.EmbeddedNeo4j.runDB();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                
                if("--parcours".equals(string)){
                    fr.u_paris.gla.project.graph.Parcours.parcours();
                }

                if("--c".equals(string)){
                    IDFMNetworkExtractor.extract("output.csv");
                }

            }
        }
    }

    /**
     * Affiche les informations de l'application dans le flux de sortie spécifié.
     * Cela inclut le nom de l'application, la version et les informations de l'équipe.
     *
     * @param out Le flux de sortie (PrintStream) vers lequel les informations seront écrites
     * @param appProperties Les propriétés de l'application contenant les informations à afficher
     */
    public static void printAppInfos(PrintStream out, AppProperties appProperties) {
        System.out.println("Application: " + appProperties.getName());
        System.out.println("Version: " + appProperties.getVersion());
        System.out.println("Team: " + appProperties.getTeam());
    }
}
