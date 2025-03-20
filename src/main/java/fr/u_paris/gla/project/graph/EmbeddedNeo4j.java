package fr.u_paris.gla.project.graph;

import static java.lang.Integer.parseInt;
import static org.neo4j.configuration.GraphDatabaseSettings.DEFAULT_DATABASE_NAME;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.neo4j.configuration.GraphDatabaseSettings;
import org.neo4j.configuration.connectors.BoltConnector;
import org.neo4j.configuration.helpers.SocketAddress;
import org.neo4j.dbms.api.DatabaseManagementService;
import org.neo4j.dbms.api.DatabaseManagementServiceBuilder;
import org.neo4j.graphdb.*;
import org.neo4j.io.fs.FileUtils;

public class EmbeddedNeo4j {
    private static final Path databaseDirectory = Path.of("target/network-db");

    // tag::vars[]
    GraphDatabaseService graphDb;
    private DatabaseManagementService managementService;
    // end::vars[]

    // tag::createReltype[]
    private enum RelTypes implements RelationshipType {
        NEXT
    }
    // end::createReltype[]

    public static void main(final String[] args) throws IOException {
        EmbeddedNeo4j hello = new EmbeddedNeo4j();
        hello.createDb();
        System.out.println("fini");
        //hello.shutDown();
        while (true) {
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    void createDb() throws IOException {
        FileUtils.deleteDirectory(databaseDirectory);

        // tag::startDb[]
        managementService = new DatabaseManagementServiceBuilder(databaseDirectory)
                .setConfig(BoltConnector.enabled, true)
                .setConfig(BoltConnector.listen_address, new SocketAddress("0.0.0.0", 7687)) // Allow external connections
                .setConfig(BoltConnector.advertised_address, new SocketAddress("localhost", 7687)) // Ensure Neo4j Desktop can see it
                .build();
        graphDb = managementService.database(DEFAULT_DATABASE_NAME);
        registerShutdownHook(managementService);
        // end::startDb[]

        // tag::transaction[]
        try (Transaction tx = graphDb.beginTx()) {
            // Database operations go here
            loadDataFromCSV("tmp.csv", tx);
            tx.commit();
        }
        // end::transaction[]
    }

    void loadDataFromCSV(String filePath, Transaction tx) throws FileNotFoundException {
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

    private static Node createStopNode(String coord, String[] coords,String name, Transaction tx){
        Node node = tx.createNode(Label.label("Stop"));
        node.setProperty("name",name);
        node.setProperty("lat", Double.parseDouble(coords[0].trim()));
        node.setProperty("lon", Double.parseDouble(coords[1].trim()));
        return node;
    }

    void shutDown() {
        System.out.println();
        System.out.println("Shutting down database ...");
        // tag::shutdownServer[]
        managementService.shutdown();
        // end::shutdownServer[]
    }

    // tag::shutdownHook[]
    private static void registerShutdownHook(final DatabaseManagementService managementService) {
        // Registers a shutdown hook for the Neo4j instance so that it
        // shuts down nicely when the VM exits (even if you "Ctrl-C" the
        // running application).
        Runtime.getRuntime().addShutdownHook(new Thread(managementService::shutdown));
    }
    // end::shutdownHook[]
}

