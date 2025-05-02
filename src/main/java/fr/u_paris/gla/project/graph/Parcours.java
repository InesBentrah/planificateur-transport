package fr.u_paris.gla.project.graph;

import org.neo4j.graphdb.*;

import fr.u_paris.gla.project.utils.GPS;

import java.util.*;

public abstract class Parcours {

    private final String walking_color = "C1D95C";
    private final String walking = "walking";

    /* Base de données Neo4j embarquée */
    protected final EmbeddedNeo4j embeddedNeo4j;
    /* classe utilitaire pour des algo sur le graphe*/
    protected final StopServices stopServices;
    /* Map contenant les distances minimales pour chaques arrêts */
    protected Map<Coordonnees, Double> distances = new HashMap<>();
    /* Map contenant les durées de trajet pour chaques arrêts */
    protected Map<Coordonnees, Integer> duree = new HashMap<>();
    /* Map contenant le précedent du chemin calculé */
    protected Map<Coordonnees, Coordonnees> previous = new HashMap<>();
    /* Lignes empruntés dans le chemin calculé */
    protected Map<Coordonnees, String> lineMap = new HashMap<>();
    /* Couleurs des lignes */
    protected Map<Coordonnees, String> lineColorMap = new HashMap<>();
    /* Plus efficace qu'une LinkedList */
    protected PriorityQueue<Coordonnees> queue;
    /* Map de tout les sommets-Stop du graphe */
    protected Map<Coordonnees, Stop> stopMap = new HashMap<>();

    private Coordonnees start;
    private  Coordonnees end;

    public Parcours(EmbeddedNeo4j embeddedNeo4j, StopServices stopservices) {
        this.embeddedNeo4j = embeddedNeo4j;
        this.stopServices = stopservices;
        start = null;
        end = null;

        try (Transaction tx = this.embeddedNeo4j.getGraphDb().beginTx()) {
            ResourceIterator<Node> stops = tx.findNodes(Label.label("Stop"));
            while (stops.hasNext()) {
                Node stop = stops.next();
                Coordonnees c = new Coordonnees((double) stop.getProperty("lat"), (double) stop.getProperty("lon"));
                Stop s = new Stop((String) stop.getProperty("name"), c);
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
        if (seconds > 0) minutes += 1;
        return minutes;
    }

    public abstract Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance);

    /**
     * Fonction qui gère le cas ou la coordonnées ne correspond pas à un arrêt
     * @param  start Coordonnées de départ
     * @param  end Coordonnées d'arrivée
     * @param distance Algo en mode distance ou temps
     */
    public void plusCourtChemin(Coordonnees start, Coordonnees end, boolean distance){
        Coordonnees startstop = start;
        Coordonnees endstop = end;
        if(stopMap.get(start) == null){
           startstop =  stopServices.findClosestNode(start.getLatitude(), start.getLongitude());
           this.start = start;
        }
        if(stopMap.get(end) == null){
            endstop =  stopServices.findClosestNode(end.getLatitude(), end.getLongitude());
            this.end = end;
        }
        plusCourtCheminAlgo(startstop,endstop,distance);
    }

    private void plusCourtCheminAlgo(Coordonnees startStop, Coordonnees endStop, boolean distance) {
        duree.put(startStop, 0);
        distances.put(startStop, 0.0);
        queue = new PriorityQueue<>(getComparator(endStop, distance));
        queue.add(startStop);

        try (Transaction tx = this.embeddedNeo4j.getGraphDb().beginTx()) {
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

                    int newTime = duree.get(current)
                    + (rel.isType(EmbeddedNeo4j.RelTypes.NEXT) ?
                        parseTime((String) rel.getProperty("time")) // si next
                        : GPS.distanceInMinute(weight)); // si walk


                    boolean better = (distance) ?
                        newDist < distances.getOrDefault(neighbor, Double.MAX_VALUE) 
                        : newTime < duree.getOrDefault(neighbor, Integer.MAX_VALUE);
                    if(!better) continue;
                     
                    duree.put(neighbor, newTime);
                    distances.put(neighbor, newDist);
                    previous.put(neighbor, current);

                    if(rel.isType(EmbeddedNeo4j.RelTypes.NEXT)) { //si next
                        String line = (String) rel.getProperty("line");
                        String color = (String) rel.getProperty("color");
                        lineMap.put(neighbor, line);
                        lineColorMap.put(neighbor, color);                    
                    } else{//si walk -> possible de calculer le temps que ça prendrais avec gps.distanceinminute
                        lineMap.put(neighbor, walking);
                        lineColorMap.put(neighbor, walking_color);
                    }
                    queue.add(neighbor);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Trajet getTrajet(Coordonnees startStop, Coordonnees endStop) {
        Trajet res = new Trajet();
        Coordonnees tmp = endStop;

        if(this.end != null){//cas ou coordonnée ne correspond pas à un arrêt
            double distance = GPS.distance(this.end.getLatitude(),this.end.getLongitude(),endStop.getLatitude(),endStop.getLongitude());
            res.addTransport(null,walking,distance,GPS.distanceInMinute(distance),walking_color);//il faudrait que ce soit l'adresse ici ou la coordonnée
        }

        while (previous.containsKey(tmp)) {
            Stop stop = stopMap.get(tmp);
            Coordonnees prevStop = previous.get(tmp);
            String line = lineMap.get(tmp);
            String color = lineColorMap.get(tmp);

            if (stop != null)
                res.addTransport(stop, line, distances.get(tmp) - distances.get(prevStop), duree.get(tmp) - duree.get(prevStop), color);
            tmp = prevStop;
        }

        Stop start = stopMap.get(startStop);
        if (start != null) {
            res.addTransport(start, lineMap.get(startStop), 0, 0, lineColorMap.get(startStop));
        }

        if(this.start != null){//cas ou coordonnée ne correspond pas à un arrêt
            double distance = GPS.distance(this.start.getLatitude(),this.start.getLongitude(),startStop.getLatitude(),startStop.getLongitude());
            res.addTransport(null,walking,distance,GPS.distanceInMinute(distance),walking_color);//il faudrait que ce soit l'adresse ici ou la coordonnée
        }

        clearMaps();
        return res;
    }

    public void clearMaps() {
        this.end = null;
        this.start = null;
        previous.clear();
        lineMap.clear();
        lineColorMap.clear();
        if (queue != null) queue.clear();
        for (Coordonnees c : distances.keySet()) {
            distances.put(c, Double.MAX_VALUE);
            duree.put(c, Integer.MAX_VALUE);
        }
    }
}