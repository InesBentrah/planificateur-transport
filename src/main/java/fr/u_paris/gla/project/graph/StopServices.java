package fr.u_paris.gla.project.graph;

import org.neo4j.graphdb.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@Profile({"default", "database"})
public class StopServices {
    
    private final EmbeddedNeo4j neo4j;
    
    @Autowired
    public StopServices(EmbeddedNeo4j neo4j) {
        this.neo4j = neo4j;
    }

    /**
     * Crée Retourne un set de tous les arrêts possibles (dans la limite donnée) qui contiennent like
     *
     * @param like string sur lequel sera basé la recherche
     * @param limit nombre max d'arrêt qui vont être retourné
     */
    public List<StopRep> possibleStop(String like, int limit){
        if(like == null || like.isEmpty()) return new ArrayList<>();

        ArrayList<StopRep> possibleStopRep = new ArrayList<>();

        try(Transaction tx = neo4j.getGraphDb().beginTx()){
            String req = "MATCH (s:Stop) WHERE toLower(s.name) CONTAINS toLower($searchTerm) WITH s LIMIT $limit MATCH (s)-[r:NEXT]->(nextStop) RETURN s, r";
            Map<String,Object> params = new HashMap<>();
            params.put("searchTerm", like);
            params.put("limit", limit);

            Result result = tx.execute(req, params);

            StopRep current;
            Map<String, StopRep> tmpStopMap = new HashMap<>();

            while(result.hasNext()){

                Map<String, Object> row = result.next();
                Node stop = (Node) row.get("s");
                Relationship relation = (Relationship) row.get("r");
                String key = stop.getProperty("lat").toString() + stop.getProperty("lon").toString();

                //si existe retourne current sinon retourne null
                 current = tmpStopMap.putIfAbsent(key, new StopRep((String) stop.getProperty("name"), (Double) stop.getProperty("lon"), (Double) stop.getProperty("lat")));
                 if(current == null ) possibleStopRep.add(tmpStopMap.get(key));

                tmpStopMap.get(key).addConnection((String) relation.getProperty("line"));

            }
        }

        return StopRep.removeDuplicata(possibleStopRep);
    }



    /**
     * Donne l'arrêt le plus proche en se basant sur les coordonnées données
     *
     * @param targetLat latitude
     * @param targetLon longitude
     */
    public Coordonnees findClosestNode(double targetLat, double targetLon) {
        Coordonnees res = null;
        try (Transaction tx = neo4j.getGraphDb().beginTx()) {
            Map<String, Object> params = Map.of(
                "targetLat", targetLat,
                "targetLon", targetLon
            );

            String query = "WITH point({latitude: $targetLat, longitude: $targetLon}) AS targetPoint " +
                        "MATCH (s:Stop) " +
                        "WITH s, point.distance(point({latitude: s.lat, longitude: s.lon}), targetPoint) AS distance " +
                        "ORDER BY distance ASC " +
                        "LIMIT 1 " +
                        "RETURN s";
                        
            Result result = tx.execute(query, params);
            
            if (result.hasNext()) {
                Node closest = (Node) result.next().get("s");
                res = new Coordonnees(
                    (Double) closest.getProperty("lat"),
                    (Double) closest.getProperty("lon")
                );
            }
        }
        return res;
    }


    /**
     * Retourne tous les arrêts avec le même nom que stop dans un
     * rayon de $radius et null si aucune correspondance
     *
     * @param radius rayon
     * @param stop arrêt sur lequel la recherche sera basé
     */

    public List<StopRep> getSimilarStop (double radius, StopRep stop){
        List<StopRep> res = new ArrayList<>();

        try(Transaction tx = neo4j.getGraphDb().beginTx()) {

            Map<String, Object> params = Map.of(
                    "name", stop.lname,
                    "targetLat", stop.latitude,
                    "targetLon", stop.longitude,
                    "radius", radius // mètres
            );

            Result result = tx.execute(
                    "WITH point({latitude:$targetLat , longitude: $targetLon}) AS target MATCH (s:Stop) WHERE s.name = $name AND point.distance(point({latitude: s.lat, longitude: s.lon}), target) < $radius RETURN s", params);

            Node current = null;

            while(result.hasNext()){

                current = (Node) result.next().get("s");

                if(current == null){
                    System.out.println("noeud null pas normal : stop rep : getSimilarStop");
                }
                StopRep nstop = new StopRep((String) current.getProperty("name"), (Double) current.getProperty("lon"), (double) current.getProperty("lat"));
                System.out.println(nstop);
                res.add(nstop);
                //je ne rajoute pas les lignes (ça ne devrait pas être nécéssaire)

            }

        }

        if(res.isEmpty()) { return null; } //returne null si vide

        return res;
    }

}
