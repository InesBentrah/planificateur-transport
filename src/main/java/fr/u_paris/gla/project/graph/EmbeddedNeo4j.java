package fr.u_paris.gla.project.graph;

import static java.lang.Integer.parseInt;
import static org.neo4j.configuration.GraphDatabaseSettings.DEFAULT_DATABASE_NAME;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.neo4j.configuration.connectors.BoltConnector;
import org.neo4j.configuration.helpers.SocketAddress;
import org.neo4j.dbms.api.DatabaseManagementService;
import org.neo4j.dbms.api.DatabaseManagementServiceBuilder;
import org.neo4j.graphdb.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import fr.u_paris.gla.project.idfm.IDFMNetworkExtractor;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public final class EmbeddedNeo4j {

    // TODO : à virer
    private static final String EXTRACTED_FILE_NAME = "tmp.csv";
    private static GraphDatabaseService graphDb = null;
    private static DatabaseManagementService managementService;

    public GraphDatabaseService getGraphDb() {return graphDb;}


    @Autowired
    private AppDataManager appDataManager;

    private enum RelTypes implements RelationshipType {
        NEXT
    }

    private boolean databaseExists() {
        return Files.exists(appDataManager.getDatabaseDirectory()) && 
               Files.isDirectory(appDataManager.getDatabaseDirectory());
    }

    @PostConstruct
    public void initialize() {
        try {
            // Extract CSV if needed
            if(Files.notExists(Path.of(EXTRACTED_FILE_NAME))) {
                IDFMNetworkExtractor.extract(EXTRACTED_FILE_NAME);
                System.out.println("CSV extracted");
            }
            
            // Initialize database
            createDb();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize Neo4j database", e);
        }
    }

    /**
     * Instancie la base de donnée et la rempli avec une fonction interne
     */
    private void createDb() throws IOException {
        boolean db = databaseExists();

        System.out.println("Database path: " + appDataManager.getDatabaseDirectory().toAbsolutePath());

        managementService = new DatabaseManagementServiceBuilder(appDataManager.getDatabaseDirectory())
                .setConfig(BoltConnector.enabled, true)
                .setConfig(BoltConnector.listen_address, new SocketAddress("0.0.0.0", 7687)) 
                .setConfig(BoltConnector.advertised_address, new SocketAddress("localhost", 7687)) 
                .build();

        graphDb = managementService.database(DEFAULT_DATABASE_NAME);

        if(!db) {
            try (Transaction tx = graphDb.beginTx()) {
                loadDataFromCSV(EXTRACTED_FILE_NAME, tx);
                tx.commit();
                System.out.println("fin de la création de la bd");
            }
        }
    }

    /**
     * Initialise la db à partir d'un csv dans le bon format du projet
     * @param filePath chemin vers le csv
     * @param tx Transaction qui manipule actuellement la db
     */
    private void loadDataFromCSV(String filePath, Transaction tx) throws FileNotFoundException {
        String line;
        Map<String, Node> stops = new HashMap<>();

        try(BufferedReader buff = new BufferedReader(new FileReader(filePath))){
            while((line = buff.readLine()) != null){
                String[] parsed = line.replace("\"", "").split(";");
                String lineName = parsed[0];
                int direction = parseInt(parsed[1]);
                String startStop = parsed[2];
                String  startCoordUnparsed = parsed[3];
                String[] startCoord = parsed[3].split(",");
                String endStop = parsed[4];
                String  endCoordUnparsed = parsed[5];
                String[] endCoord = parsed[5].split(",");
                String time = parsed[6];
                double distance = Double.parseDouble(parsed[7]);

                Node startNode = stops.computeIfAbsent(startCoordUnparsed, coord -> createStopNode(coord,startCoord,startStop, tx));
                Node endNode = stops.computeIfAbsent(endCoordUnparsed, coord -> createStopNode(coord, endCoord,endStop,tx));

                Relationship rel = startNode.createRelationshipTo(endNode, RelTypes.NEXT);
                rel.setProperty("line", lineName);
                rel.setProperty("direction", direction);
                rel.setProperty("time", time);
                rel.setProperty("distance", distance);

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    /**
     * Permet la création d'un noeud d'arrêt, usage interne à la classe embeddedNeo4j
     * @param coord sert à rien
     * @param coords coordonnées de l'arrêt
     * @param name nom de l'arrêt
     * @param tx Transaction qui manipule actuellement la base de donnée
     */
    private static Node createStopNode(String coord, String[] coords,String name, Transaction tx){
        Node node = tx.createNode(Label.label("Stop"));
        node.setProperty("name",name);
        node.setProperty("lat", Double.parseDouble(coords[0].trim()));
        node.setProperty("lon", Double.parseDouble(coords[1].trim()));
        return node;
    }

    /**
     * Permet de shutdown la base de donnée
     */
    @PreDestroy
    public void shutDown() {
        System.out.println("Shutting down database...");
        if (managementService != null) {
            managementService.shutdown();
        }
        System.out.println("Database shut down.");
    }

    /**
     * Fonction pour afficher le contenu du graphe
     * @param limitOfPrintedNodes nombre de noeuds à afficher
     */
    public static void printGraphStats(int limitOfPrintedNodes) {
        try (Transaction tx = graphDb.beginTx()) {
            // Count nodes
            long nodeCount = tx.getAllNodes().stream().count();
            System.out.println("Number of nodes: " + nodeCount);

            // Print some sample nodes and their relationships
            System.out.println("\nSample of nodes and relationships:");
            tx.getAllNodes().stream().limit(limitOfPrintedNodes).forEach(node -> {
                System.out.println("\nStop: " + node.getProperty("name"));
                System.out.println("Location: " + node.getProperty("lat") + ", " + node.getProperty("lon"));
                
                node.getRelationships(Direction.OUTGOING).forEach(rel -> {
                    Node endNode = rel.getEndNode();
                    System.out.println("-> Connected to: " + endNode.getProperty("name"));
                    System.out.println("   Line: " + rel.getProperty("line"));
                    System.out.println("   Time: " + rel.getProperty("time"));
                });
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

