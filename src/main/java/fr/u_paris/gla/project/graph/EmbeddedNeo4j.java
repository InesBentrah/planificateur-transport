package fr.u_paris.gla.project.graph;

import static java.lang.Integer.parseInt;
import static org.neo4j.configuration.GraphDatabaseSettings.DEFAULT_DATABASE_NAME;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fr.u_paris.gla.project.utils.GPS;
import org.neo4j.configuration.connectors.BoltConnector;
import org.neo4j.configuration.helpers.SocketAddress;
import org.neo4j.dbms.api.DatabaseManagementService;
import org.neo4j.dbms.api.DatabaseManagementServiceBuilder;
import org.neo4j.graphdb.*;
import org.neo4j.io.fs.FileUtils;

import fr.u_paris.gla.project.idfm.IDFMNetworkExtractor;

public final class EmbeddedNeo4j {
    private static final Path databaseDirectory = Path.of("target/network-db");
    private static final String EXTRACTED_FILE_NAME = "tmp.csv";
    private static GraphDatabaseService graphDb = null;
    private static DatabaseManagementService managementService;

    //derniere version dans pom.xml (java 21) 2025.02.0



    private enum RelTypes implements RelationshipType {
        NEXT
    }

    private static boolean databaseExists() {
        return Files.exists(databaseDirectory) && Files.isDirectory(databaseDirectory);
    }


    /**
     * Fonction temporaire qui lance la db et laisse tourner l'application afin de pouvoir la visualiser
     */
    public static void runDB() throws IOException {
        // On test si le csv existe ou non
        if(Files.notExists(Path.of(EXTRACTED_FILE_NAME))) {
            IDFMNetworkExtractor.extract(EXTRACTED_FILE_NAME);
            System.out.println("CSV extracted");
        }

        // Ensuite on crée la base de données
        EmbeddedNeo4j hello = new EmbeddedNeo4j();
        hello.createDb();


        StopServices test = new StopServices();
        //test de la fonction qui retourne les arrêts correspondant à un string
        //test.possibleStop("Cen",5);
        //test de la fonction qui retourne l'arrêt le plus proche
        //48.81030740528015, 2.206125255766135
        //System.out.println(test.findClosestNode(48.81030740528015, 2.206125255766135));
        //System.out.println("test debut");

        //test.getSimilarStop(350.0,new StopRep("Châtelet",2.3457609541847755,48.85922471342816));

        //System.out.println("test passé");

        //uniquement pour visualiser la bd
        while (true) {
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
    
    /**
     * Retourne l'instance de la base de donnée et la créer si elle n'existe pas encore
     */
    public static GraphDatabaseService getInstance() throws IOException {
        if(graphDb == null){
            // On test si le csv existe ou non
            if(Files.notExists(Path.of(EXTRACTED_FILE_NAME))) {
                IDFMNetworkExtractor.extract(EXTRACTED_FILE_NAME);
                System.out.println("CSV extracted");
            }

            EmbeddedNeo4j hello = new EmbeddedNeo4j();
            hello.createDb();
        }
        return graphDb;
    }

    /**
     * Instancie la base de donnée et la rempli avec une fonction interne
     */
    private void createDb() throws IOException {
        boolean db = databaseExists();

        managementService = new DatabaseManagementServiceBuilder(databaseDirectory)
                .setConfig(BoltConnector.enabled, true)
                .setConfig(BoltConnector.listen_address, new SocketAddress("0.0.0.0", 7687)) 
                .setConfig(BoltConnector.advertised_address, new SocketAddress("localhost", 7687)) 
                .build();
        graphDb = managementService.database(DEFAULT_DATABASE_NAME);
        registerShutdownHook(managementService);

        if(!db) {
            creategraphfromCSV();
            addLocation();
            addIndex();
            createWalkRelationships();
            System.out.println("fin de la création de la bd");
        }
        else {
            System.out.println("pas de création de la bd");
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

        System.out.println("finished reading csv to create graph");

    }

    /**
     * Création du graphe, première étape avec sa propre transaction
     */
    private void creategraphfromCSV(){
        try (Transaction tx = graphDb.beginTx()) {
            loadDataFromCSV(EXTRACTED_FILE_NAME, tx);
            tx.commit();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Fonction qui ajoute la propriété location aux noeuds
     */
    private void addLocation(){
        try (Transaction tx = graphDb.beginTx()) {
            String query = " MATCH (s:Stop) WHERE s.lat IS NOT NULL AND s.lon IS NOT NULL SET s.location = point({latitude: s.lat, longitude: s.lon})";
            tx.execute(query);
            tx.commit();
            System.out.println("finished adding location");
        }
    }

    /**
     * Fonction qui ajoute des indexs aux noeuds sur la propriété location
     */
    private void addIndex(){
        try (Transaction tx = graphDb.beginTx()) {
            String indexQuery = "CREATE INDEX FOR (s:Stop) ON (s.location)";
            tx.execute(indexQuery);
            tx.commit();
        }

        System.out.println("finished adding index");
    }

    /**
     * Créer la relation "WALK" entre les noeuds à moins de 500m les uns des autres
     */
    public void createWalkRelationships() {
        double tileSize = 0.005; // environ 500 m
        double maxDistance = 500; // en m

        try (Transaction tx = EmbeddedNeo4j.getInstance().beginTx()) {
            // récuperation de tous les stops
            ResourceIterator<Node> stops = tx.findNodes(Label.label("Stop"));
            Map<String, List<Node>> grid = new HashMap<>();

            while (stops.hasNext()) {
                Node stop = stops.next();
                double lat = (double) stop.getProperty("lat");
                double lon = (double) stop.getProperty("lon");

                int latIndex = (int) (lat / tileSize);
                int lonIndex = (int) (lon / tileSize);
                String key = latIndex + "_" + lonIndex;

                grid.computeIfAbsent(key, k -> new ArrayList<>()).add(stop);
            }

            //pour chaque noeuds et ses voisins, créer des relations WALK
            for (Map.Entry<String, List<Node>> entry : grid.entrySet()) {
                String[] parts = entry.getKey().split("_");
                int latIndex = Integer.parseInt(parts[0]);
                int lonIndex = Integer.parseInt(parts[1]);

                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        String neighborKey = (latIndex + i) + "_" + (lonIndex + j);
                        List<Node> neighbors = grid.get(neighborKey);
                        if (neighbors == null) continue;

                        for (Node stop1 : entry.getValue()) {
                            for (Node stop2 : neighbors) {
                                if (stop1.equals(stop2)) continue;

                                String id1 = (double)stop1.getProperty("lat")+""+(double) stop1.getProperty("lon"); //index unique
                                String id2 = (double)stop2.getProperty("lat")+""+(double) stop2.getProperty("lon");
                                if (id1.compareTo(id2) >=0 ) continue; // éviter les doublons et relations inverses

                                double dist = GPS.distance(
                                        (double) stop1.getProperty("lat"), (double) stop1.getProperty("lon"),
                                        (double) stop2.getProperty("lat"), (double) stop2.getProperty("lon")
                                )*1000; //convertion en m

                                if (dist < maxDistance) {
                                    Relationship rel = stop1.createRelationshipTo(stop2, RelationshipType.withName("WALK"));
                                    rel.setProperty("distance", dist/1000); //reconversion en km
                                }
                            }
                        }
                    }
                }
            }

            tx.commit();
            System.out.println("fin de création des relations walk");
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
     * Permet de shutdown la base de donnée, à appeler à la fin du main
     */
    void shutDown() {
        System.out.println();
        System.out.println("Shutting down database ...");
        managementService.shutdown();
    }

    /**
     * Fonction pour intégrer un shutdown automatique même si l'applcation est tué par un signal
     * @param managementService managementService de la database
     */
    private static void registerShutdownHook(final DatabaseManagementService managementService) {

        Runtime.getRuntime().addShutdownHook(new Thread(managementService::shutdown));
    }


    /**
     * Fonction pour afficher le contenu du graphe
     * @param limitOfPrintedNodes nombre de noeuds à afficher
     */
    public static void printGraphStats(int limitOfPrintedNodes) {
        try (Transaction tx = EmbeddedNeo4j.getInstance().beginTx()) {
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

