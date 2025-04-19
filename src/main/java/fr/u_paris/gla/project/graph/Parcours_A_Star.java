package fr.u_paris.gla.project.graph;

import org.neo4j.graphdb.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.*;

import fr.u_paris.gla.project.utils.GPS;

public class Parcours_A_Star {

    private GraphDatabaseService graphDb;

    private Map<Coordonnees, Double> distances = new HashMap<>();
    private Map<Coordonnees, Coordonnees> previous = new HashMap<>();
    private Map<Coordonnees, String> lineMap = new HashMap<>();
    private Map<Coordonnees, String> lineColorMap = new HashMap<>();
    private Map<Coordonnees, Stop> stopMap = new HashMap<>();

    private PriorityQueue<Coordonnees> queue;

    public Parcours_A_Star(GraphDatabaseService g) {
        this.graphDb = g;

        try (Transaction tx = this.graphDb.beginTx()) {
            ResourceIterator<Node> stops = tx.findNodes(Label.label("Stop"));
            while (stops.hasNext()) {
                Node stop = stops.next();
                Coordonnees c = new Coordonnees((double) stop.getProperty("lat"), (double) stop.getProperty("lon"));
                Stop s = new Stop((String) stop.getProperty("name"), c);
                this.distances.put(c, Double.MAX_VALUE);
                this.stopMap.put(c, s);
            }
        }
    }

    public void plusCourtChemin(Coordonnees startStop, Coordonnees endStop) {
        distances.put(startStop, 0.0);

        /* Mise en place de l'heuristique avec g(n) = distances.get(n) et h(n) = distance(n, endStop) */
        queue = new PriorityQueue<>(Comparator.comparingDouble(n -> distances.get(n) + distance(n, endStop)));
        queue.add(startStop);

        try (Transaction tx = this.graphDb.beginTx()) {
            while (!queue.isEmpty()) {
                Coordonnees current = queue.poll();

                if (current.equals(endStop)) break;

                String requete = "MATCH (s:Stop) WHERE s.lat = $lat AND s.lon = $lon RETURN s";
                Map<String, Object> params = new HashMap<>();
                params.put("lat", current.getLatitude());
                params.put("lon", current.getLongitude());

                Result result = tx.execute(requete, params);
                Node currentNode = result.hasNext() ? (Node) result.next().get("s") : null;

                if (currentNode == null) {
                    System.out.println("Noeud non trouvé : " + current);
                    return;
                }

                for (Relationship rel : currentNode.getRelationships()) {//recup tt les relations
                        Node neighborNode = rel.getOtherNode(currentNode);
                        Coordonnees neighbor = new Coordonnees((double) neighborNode.getProperty("lat"), (double) neighborNode.getProperty("lon"));

                        double weight = (double) rel.getProperty("distance");

                        double newDist = distances.get(current) + weight;

                        if (newDist < distances.getOrDefault(neighbor, Double.MAX_VALUE)) {
                            if(rel.isType(EmbeddedNeo4j.RelTypes.NEXT)) { //si next

                                String line = (String) rel.getProperty("line");
                                String color = (String) rel.getProperty("color");

                                distances.put(neighbor, newDist);
                                previous.put(neighbor, current);
                                lineMap.put(neighbor, line);
                                lineColorMap.put(neighbor, color);
                                queue.add(neighbor);
                            }
                            else{//si walk -> possible de calculer le temps que ça prendrais avec gps.distanceinminute
                                distances.put(neighbor, newDist);
                                previous.put(neighbor, current);
                                lineMap.put(neighbor, "walking");
                                lineColorMap.put(neighbor, "C1D95C");
                                queue.add(neighbor);
                        }
                }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* Fonction calculant la distance entre 2 objets Coordonnees à l'aide de la fonction distane de la classe GPS */
    public static double distance(Coordonnees a, Coordonnees b) {
        return GPS.distance(a.getLatitude(), a.getLongitude(), b.getLatitude(), b.getLongitude());
    }

    public Trajet getTrajet(Coordonnees startStop, Coordonnees endStop) {
        Trajet res = new Trajet();
        Coordonnees tmp = endStop;

        while (previous.containsKey(tmp)) {
            Stop stop = stopMap.get(tmp);
            Coordonnees prevStop = previous.get(tmp);
            String line = lineMap.get(tmp);
            String color = lineColorMap.get(tmp);
            double dist = distances.get(tmp) - distances.get(prevStop);
            if (stop != null) {
                res.addTransport(stop, line, dist, color);
            }
            tmp = prevStop;
        }

        Stop start = stopMap.get(startStop);
        if (start != null) {
            res.addTransport(start, lineMap.get(startStop), 0, lineColorMap.get(startStop));
        }

        clearMaps();
        return res;
    }

    public void clearMaps() {
        previous.clear();
        lineMap.clear();
        lineColorMap.clear();
        if (queue != null) queue.clear();
        for (Coordonnees c : distances.keySet()) {
            distances.put(c, Double.MAX_VALUE);
        }
    }

    public void parcours() {
        Coordonnees c1 = new Coordonnees(48.830006377536904, 2.3764237443204546); //48.829925765928905 2.376487371168301
        Coordonnees c2 = new Coordonnees(48.77532646395088, 2.354991210566311);

        try {
            Parcours_A_Star recherche = new Parcours_A_Star(this.graphDb);
            recherche.plusCourtChemin(c1, c2);
            Trajet res = recherche.getTrajet(c1, c2);

            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(res);
            System.out.println("Trajet Sérialisé (A*) : \n" + json);
            System.out.println("Distance totale: " + res.getDistance() + " km");
            System.out.println("Nombres d'arrêts passés : " + res.length());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
