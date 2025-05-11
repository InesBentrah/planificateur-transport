package fr.u_paris.gla.project.graph;

import static java.lang.Integer.parseInt;
import static org.neo4j.configuration.GraphDatabaseSettings.DEFAULT_DATABASE_NAME;

import java.io.*;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import fr.u_paris.gla.project.AppDataManager;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.Getter;

/**
 * Classe permettant d'intégrer une base de données Neo4j en mode embarqué.
 * Gère l'initialisation, la création et l'accès à la base de données du réseau de transport.
 * Permet également de charger des données à partir d'un fichier CSV et d'interroger le graphe.
 *
 * @author Équipe Hydrogene
 */
@Component
@Profile({"default", "database"})
public final class EmbeddedNeo4j {

    /** Service de base de données Neo4j pour exécuter des requêtes */
    @Getter
    private GraphDatabaseService graphDb;

    /** Service de gestion de la base de données Neo4j */
    private DatabaseManagementService managementService;

    /** Gestionnaire de données de l'application, fournit les chemins des fichiers */
    @Getter
    private final AppDataManager appDataManager;

    /** Types de relations utilisés dans le graphe */
    public enum RelTypes implements RelationshipType {
        /** Relation représentant une connexion entre deux arrêts consécutifs */
        NEXT,
        /** Relation représentant une connexion entre deux arrêts à pied */
        WALK
    }

    /**
     * Vérifie si la base de données contient déjà des données (nœuds)
     *
     * @return true si la base de données contient des nœuds, false sinon
     */
    private boolean databaseHasContent() {
        try (Transaction tx = graphDb.beginTx()) {
            // If we can find at least one node, the database has content
            return tx.findNodes(Label.label("Stop")).hasNext();
        } catch (Exception e) {
            System.err.println("Error checking database content: " + e.getMessage());
            return false;
        }
    }

    /**
     * Effectue une requête simple pour "réchauffer" la base de données.
     * Cela permet d'éviter un délai lors de la première requête sur la base de données.
     */
    public void warmUp() {
        try (Transaction tx = graphDb.beginTx()) {
            // On éxecute une requête simple pour "warm up" la BDD, et ainsi ne pas avoir de délai lors de la première requête sur la BDD
            System.out.println("Warming up database...");
            tx.execute("MATCH (s:Stop) RETURN s LIMIT 1");
            System.out.println("Database warmed up");
        } catch (Exception e) {
            System.err.println("Warm-up query failed: " + e.getMessage());
        }
    }

    /**
     * Constructeur de la classe EmbeddedNeo4j.
     * Initialise le gestionnaire de données de l'application.
     * 
     * @param appDataManager Gestionnaire de données de l'application
     */
    @Autowired
    public EmbeddedNeo4j(AppDataManager appDataManager) {
        this.appDataManager = appDataManager;
    }

    /**
     * Initialise la base de données.
     * Extrait d'abord le fichier CSV si nécessaire, puis crée et remplit la base de données.
     * Méthode exécutée automatiquement après l'injection des dépendances.
     */
    @PostConstruct
    private void initialize() {
        try {            
            // Initialize database
            createDb();
            warmUp();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Neo4j database", e);
        }
    }

    /**
     * Instancie la base de données et la remplit avec les données du CSV si elle est vide.
     * Configure également le connecteur Bolt pour permettre les connexions externes.
     *
     * @throws IOException En cas d'erreur lors de la création ou de l'accès à la base de données
     */
    private void createDb() throws IOException {
        System.out.println("Database path: " + appDataManager.getDatabaseDirectory().toAbsolutePath());

        managementService = new DatabaseManagementServiceBuilder(appDataManager.getDatabaseDirectory())
                .setConfig(BoltConnector.enabled, true)
                .setConfig(BoltConnector.listen_address, new SocketAddress("0.0.0.0", 7687))
                .setConfig(BoltConnector.advertised_address, new SocketAddress("localhost", 7687))
                .build();

        graphDb = managementService.database(DEFAULT_DATABASE_NAME);

        if (graphDb == null) {
            throw new RuntimeException("Failed to create or access the database");
        }

        System.out.println("Database service initialized. Checking if database has content...");

        boolean hasContent = databaseHasContent();
        System.out.println("Database has content: " + hasContent);

        if(!hasContent) {
            System.out.println("Database is empty, populating it from CSV...");
            creategraphfromCSV();
            addIndex();
            createWalkRelationships();
        } else {
            System.out.println("Database already contains data, skipping population step");
        }
    }

    /**
     * Initialise la base de données à partir d'un fichier CSV dans le format attendu.
     * Crée les nœuds d'arrêt et les relations entre eux selon les données du réseau.
     *
     * @param filePath Chemin vers le fichier CSV
     * @param tx Transaction qui manipule actuellement la base de données
     * @throws FileNotFoundException Si le fichier CSV n'est pas trouvé
     */
    private void loadDataFromCSV(String filePath, Transaction tx) throws FileNotFoundException {
        String line;
        Map<String, Node> stops = new HashMap<>();

        try(BufferedReader buff = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), "UTF-8"))){
            while((line = buff.readLine()) != null){
                String[] parsed = line.replace("\"", "").split(";");
                String lineName = parsed[0];
                int direction = parseInt(parsed[1]);
                String startStop = parsed[2];
                String  startCoordUnparsed = parsed[3];
                String startid = startCoordUnparsed + startStop; //id pour differencier les arrêts composé des coordonnées et du nom
                String[] startCoord = parsed[3].split(",");
                String endStop = parsed[4];
                String  endCoordUnparsed = parsed[5];
                String endid = endCoordUnparsed + endStop; //id pour differencier les arrêts composé des coordonnées et du nom
                String[] endCoord = parsed[5].split(",");
                String time = parsed[6];
                double distance = Double.parseDouble(parsed[7]);
                String color = parsed[8];
                String lineid = parsed[9];
                String linetype = parsed[10];

                Node startNode = stops.computeIfAbsent(startid, coord -> createStopNode(coord,startCoord,startStop, tx));
                Node endNode = stops.computeIfAbsent(endid, coord -> createStopNode(coord, endCoord,endStop,tx));

                Relationship rel = startNode.createRelationshipTo(endNode, RelTypes.NEXT);
                rel.setProperty("line", lineName);
                rel.setProperty("direction", direction);
                rel.setProperty("time", time);
                rel.setProperty("distance", distance);
                rel.setProperty("color", color);
                rel.setProperty("lineid",lineid);
                rel.setProperty("linetype",linetype);

            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }


    /**
     * Création du graphe, première étape avec sa propre transaction
     */
    private void creategraphfromCSV(){
        try (Transaction tx = graphDb.beginTx()) {
            System.out.println("Loading data from CSV...");
            loadDataFromCSV(appDataManager.getCsvExtractPath().toString(), tx);
            tx.commit();
            System.out.println("Database population completed successfully");
        } catch (Exception e) {
            System.err.println("Error loading data from CSV: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to load data from CSV", e);
        }
    }


    /**
     * Fonction qui ajoute des indexs aux noeuds sur la propriété location
     */
    private void addIndex(){
        try (Transaction tx = graphDb.beginTx()) {
            // Index pour les arrêts
            tx.execute("CREATE INDEX FOR (s:Stop) ON (s.lat, s.lon)");
            tx.execute("CREATE INDEX FOR (s:Stop) ON (s.name)");

            // Index pour les relations NEXT
            tx.execute("CREATE INDEX FOR ()-[r:NEXT]-() ON (r.line)");
            tx.execute("CREATE INDEX FOR ()-[r:NEXT]-() ON (r.distance)");
            tx.execute("CREATE INDEX FOR ()-[r:NEXT]-() ON (r.duree)");

            // Index pour les relations WALK
            tx.execute("CREATE INDEX FOR ()-[r:WALK]-() ON (r.distance)");
            tx.execute("CREATE INDEX FOR ()-[r:WALK]-() ON (r.duree)");

            tx.commit();
        }

        System.out.println("finished adding index");
    }


    /**
     * Créer la relation "WALK" entre les noeuds à qui sont à moins de 500m les uns des autres
     */
    public void createWalkRelationships() {
        double tileSize = 0.005; // environ 500 m
        double maxDistance = 500; // en m

        try (Transaction tx = graphDb.beginTx()) {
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
                                    Relationship rel = stop1.createRelationshipTo(stop2, RelTypes.WALK);
                                    rel.setProperty("distance", dist/1000); //reconversion en km
                                    Relationship rel2 = stop2.createRelationshipTo(stop1, RelTypes.WALK);
                                    rel2.setProperty("distance", dist/1000); //reconversion en km
                                }
                            }
                        }
                    }
                }
            }

            tx.commit();
            System.out.println("finished adding walk relationships");
        }
    }






    /**
     * Permet la création d'un nœud d'arrêt avec ses propriétés.
     * Usage interne à la classe EmbeddedNeo4j.
     *
     * @param coord Coordonnées non parsées (non utilisé directement)
     * @param coords Tableau des coordonnées parsées [latitude, longitude]
     * @param name Nom de l'arrêt
     * @param tx Transaction qui manipule actuellement la base de données
     * @return Le nœud créé avec ses propriétés
     */
    private static Node createStopNode(String coord, String[] coords,String name, Transaction tx){
        Node node = tx.createNode(Label.label("Stop"));
        node.setProperty("name",name);
        node.setProperty("lat", Double.parseDouble(coords[0].trim()));
        node.setProperty("lon", Double.parseDouble(coords[1].trim()));
        return node;
    }

    /**
     * Arrête proprement la base de données.
     * Méthode exécutée automatiquement avant la destruction du bean.
     */
    @PreDestroy
    public void shutDown() {
        System.out.println("Shutting down database...");
        if (managementService != null) {
            managementService.shutdown();
        }
        System.out.println("Database shut down.");
    }
}

