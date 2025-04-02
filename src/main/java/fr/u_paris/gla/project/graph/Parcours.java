package fr.u_paris.gla.project.graph;

import org.neo4j.graphdb.*;
import org.neo4j.kernel.internal.GraphDatabaseAPI;

import java.util.*;
import java.io.File;
import java.io.IOException;

public class Parcours {
    /* Transaction permettant de faire créer un session de manipulation de la base de données */
    private final GraphDatabaseService graphDb;

    public Parcours(GraphDatabaseService g){
        this.graphDb = g;
    }

    public Trajet parcours(String startStop, String endStop){
        /* Map contenant les distances minimales pour chaques arrêts */
        Map<String, Double> distances = new HashMap<>();
        /* Map contenant le précedent du chemin calculé */
        Map<String, String> previous = new HashMap<>();
        /* Lignes empruntés dans le chemin calculé */
        Map<String, String> lineMap = new HashMap<>();
        /* Plus efficace qu'une LinkedList */
        PriorityQueue<String> queue = new PriorityQueue<>(Comparator.comparingDouble(distances::get));
        /* Map de tout les sommets-Stop du graphe */
        Map<String, Stop> stopMap = new HashMap<>();

        try (Transaction tx = graphDb.beginTx()) {
            ResourceIterator<Node> stops = tx.findNodes(Label.label("Stop"));
            /* Remplissage de stopMap avec touts les sommets existants et de distances avec la valeur maximum */
            while (stops.hasNext()) {
                Node stop = stops.next();
                String name = (String) stop.getProperty("name");
                Stop s = new Stop(name, (double) stop.getProperty("lon"), (double) stop.getProperty("lat"));
                distances.put(name, Double.MAX_VALUE);
                stopMap.put(name, s);
            }

            /* Mise en place du début de l'algorithme */
            distances.put(startStop, 0.0);
            queue.add(startStop);

            while (!queue.isEmpty()) {
                String current = queue.poll();
                /* Test de si l'on est à la station d'arrivée */
                if (current.equals(endStop)) break;

                Node currentNode = tx.findNode(Label.label("Stop"), "name", current);
                if (currentNode != null) {
                    /* Récupération des informations de liaison entre deux noeuds */
                    for (Relationship rel : currentNode.getRelationships(RelationshipType.withName("NEXT"))) {
                        Node neighborNode = rel.getOtherNode(currentNode);
                        String neighbor = (String) neighborNode.getProperty("name");
                        double weight = (double) rel.getProperty("distance");
                        String line = (String) rel.getProperty("line");
                        double newDist = distances.get(current) + weight;

                        /* Modification pour avoir le trajet le plus optimal possible */
                        if (newDist < distances.get(neighbor)) {
                            distances.put(neighbor, newDist);
                            previous.put(neighbor, current);
                            lineMap.put(neighbor, line);
                            queue.add(neighbor);
                        }
                    }
                }
            }
        }

        /* Création du résultat de retour */
        Trajet res = new Trajet();
        String tmp = endStop;
        /* Boucle de remplissage de l'objet retour */
        while (previous.containsKey(tmp)) {
            Stop stop = stopMap.get(tmp);
            String prevStop = previous.get(tmp);
            String line = lineMap.get(tmp);
            double dist = distances.get(tmp) - distances.get(prevStop);
            if (stop != null) {
                res.addTransport(stop, line, dist);
            }
            tmp = prevStop;
        }

        Stop start = stopMap.get(startStop);
        if (start != null) {
            res.addTransport(start, lineMap.get(startStop), 0);
        }

        return res;
    }

    public static void main(String[] args) {
        EmbeddedNeo4j db = new EmbeddedNeo4j();

        try{ 
            GraphDatabaseService gds = db.getInstance();
            Parcours recherche = new Parcours(gds);
            Trajet trajet = recherche.parcours("", "");
            System.out.println("Distance totale: " + trajet.getDistance() + " km");
        }catch(IOException e){
            throw new RuntimeException(e);
        }
    }
}