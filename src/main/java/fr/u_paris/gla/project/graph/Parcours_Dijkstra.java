package fr.u_paris.gla.project.graph;

import org.neo4j.graphdb.*;
import java.util.*;
import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.u_paris.gla.project.utils.GPS;

public class Parcours_Dijkstra {

    private GraphDatabaseService graphDb;

    /* Map contenant les distances minimales pour chaques arrêts */
    private Map<Coordonnees, Double> distances = new HashMap<>();
    /* Map contenant les durées de trajet pour chaques arrêts */
    private Map<Coordonnees, Integer> duree = new HashMap<>();
    /* Map contenant le précedent du chemin calculé */
    private Map<Coordonnees, Coordonnees> previous = new HashMap<>();
    /* Lignes empruntés dans le chemin calculé */
    private Map<Coordonnees, String> lineMap = new HashMap<>();
    /* Couleurs des lignes */
    private Map<Coordonnees, String> lineColorMap = new HashMap<>();
    /* Plus efficace qu'une LinkedList */
    private PriorityQueue<Coordonnees> queue = new PriorityQueue<>(Comparator.comparingDouble(distances::get));
    /* Map de tout les sommets-Stop du graphe */
    private Map<Coordonnees, Stop> stopMap = new HashMap<>();

    public Parcours_Dijkstra(GraphDatabaseService g){
        this.graphDb = g;

        try(Transaction tx = this.graphDb.beginTx()){
            ResourceIterator<Node> stops = tx.findNodes(Label.label("Stop"));
            /* Remplissage de stopMap avec touts les sommets existants et de distances avec la valeur maximum */
            while (stops.hasNext()) {
                Node stop = stops.next();
                String name = (String) stop.getProperty("name");
                Coordonnees c = new Coordonnees((double) stop.getProperty("lat"), (double) stop.getProperty("lon"));
                Stop s = new Stop(name, c);
                this.distances.put(c, Double.MAX_VALUE);
                this.duree.put(c, Integer.MAX_VALUE);
                this.stopMap.put(c, s);
            }
        }
    }

    public static int parseTime(String time) {
        String[] parts = time.split(":");
        int minutes = Integer.parseInt(parts[0]);
        int seconds = Integer.parseInt(parts[1]);

        /* Si les secondes > 0, on arrondit à l'entier supérieur */
        if (seconds > 0) minutes += 1;

        return minutes;
    }

    public void plusCourtChemin(Coordonnees startStop, Coordonnees endStop, boolean distance){
        try (Transaction tx = this.graphDb.beginTx()) {
            /* Mise en place du début de l'algorithme */
            if(distance) distances.put(startStop, 0.0);
            else duree.put(startStop, 0);

            queue.add(startStop);

            while (!queue.isEmpty()) {
                Coordonnees current = queue.poll();
                /* Test de si l'on est à la station d'arrivée */
                if (current.equals(endStop)) break;

                String requete = "MATCH (s:Stop) WHERE s.lat = $lat AND s.lon = $lon RETURN s";
                Map<String, Object> params = new HashMap<>();
                params.put("lat", current.getLatitude());
                params.put("lon", current.getLongitude());

                Result result = tx.execute(requete, params);
                Node currentNode = null;
                if (result.hasNext()) {
                    currentNode =  (Node) result.next().get("s");
                }
                if(currentNode == null){
                    System.out.println("noeud non trouvé");
                    System.out.println(current.getLatitude());
                    System.out.println(current.getLongitude());
                    return;
                }

                /* Récupération des informations de liaison entre deux noeuds */
                for (Relationship rel : currentNode.getRelationships(RelationshipType.withName("NEXT"))) { 
                    for (Relationship rel2 : currentNode.getRelationships(RelationshipType.withName("WALK"))) {
                        Node neighborNode = rel.getOtherNode(currentNode);
                        Coordonnees neighbor = new Coordonnees((double) neighborNode.getProperty("lat"), (double) neighborNode.getProperty("lon"));
                        double weight = (double) rel.getProperty("distance");
                        String time = (String) rel.getProperty("time");
                        String line = (String) rel.getProperty("line");
                        String color = (String) rel.getProperty("color");
                        int distancePieds = (int) rel2.getProperty("distance");

                        double newDist = distances.get(current) + weight;
                        int newTime = duree.get(current) + parseTime(time);

                        if(distancePieds < 1/4){
                            newDist = distancePieds;
                            newTime = (int) GPS.distanceInMinute(distancePieds);
                        }

                        /* Modification pour avoir le trajet le plus optimal possible */
                        if(distance){
                            if (newDist < distances.get(neighbor)) {
                                distances.put(neighbor, newDist);
                                previous.put(neighbor, current);
                                lineMap.put(neighbor, line);
                                lineColorMap.put(neighbor, color);
                                queue.add(neighbor);
                            }
                        }else{
                            if(newTime < duree.get(neighbor)){
                                duree.put(neighbor, newTime);
                                previous.put(neighbor, current);
                                lineMap.put(neighbor, line);
                                lineColorMap.put(neighbor, color);
                                queue.add(neighbor);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void clearMaps(){
        previous.clear();
        lineMap.clear();
        queue.clear();
        for(Coordonnees c : distances.keySet()){
            distances.replace(c, distances.get(c), Double.MAX_VALUE);
            duree.replace(c, duree.get(c), Integer.MAX_VALUE);
        }
    }

    public Trajet getTrajet(Coordonnees startStop, Coordonnees endStop, boolean distance){
        /* Création du résultat de retour */
        Trajet res = new Trajet();
        Coordonnees tmp = endStop;
        /* Boucle de remplissage de l'objet retour */
        while (previous.containsKey(tmp)) {
            Stop stop = stopMap.get(tmp);
            Coordonnees prevStop = previous.get(tmp);
            String line = lineMap.get(tmp);
            String color = lineColorMap.get(tmp);
            
            if (stop != null) {
                if(distance) res.addTransport(stop, line, distances.get(tmp) - distances.get(prevStop), 0, color);
                else res.addTransport(stop, line, 0, duree.get(tmp) - duree.get(prevStop), color);
            }
            tmp = prevStop;
        }

        Stop start = stopMap.get(startStop);
        if (start != null) {
            res.addTransport(start, lineMap.get(startStop), 0, 0, lineColorMap.get(startStop));
        }
        clearMaps();
        return res;
    }

    public void parcours() {
        Coordonnees c1 = new Coordonnees(49.033283246923645, 2.634610246629475);
        Coordonnees c2 = new Coordonnees(49.04813753798484, 2.5063301963915667);

        try{ 
            GraphDatabaseService gds = this.graphDb;
            Parcours_Dijkstra recherche = new Parcours_Dijkstra(gds);
            boolean trajetTemps = false;
            recherche.plusCourtChemin(c1, c2, trajetTemps);
            Trajet res = recherche.getTrajet(c1, c2, trajetTemps);

            // Sérialisation en JSON
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(res);
            
            // Affichage du trajet en format JSON
            System.out.println("Trajet Sérialisé : \n"+json);

            System.out.println("Distance totale: " + res.getDistance() + " km");
            System.out.println("Temps total: " + res.getDuree() + " minutes");
            System.out.println("Nombres d'arrêts passés : " + res.length());
        }catch(IOException e){
            throw new RuntimeException(e);
        }
    }
}