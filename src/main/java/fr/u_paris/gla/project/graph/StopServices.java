package fr.u_paris.gla.project.graph;

import org.neo4j.graphdb.GraphDatabaseService;
import org.neo4j.graphdb.*;

import java.io.IOException;
import java.util.*;

public class StopServices {
    private final GraphDatabaseService db;

    public StopServices() throws IOException {
        this.db = EmbeddedNeo4j.getInstance();
    }

    /**
     * Create the stop
     *
     * @param like string sur lequel sera basé la recherche
     * @param limit nombre max d'arrêt qui vont être retourné
     */
    public Set<StopRep> possibleStop(String like, int limit){
        ArrayList<StopRep> possibleStopRep = new ArrayList<>();

        try(Transaction tx = db.beginTx()){
            String req = "MATCH (s:Stop) WHERE s.name CONTAINS \"" + like + "\" WITH s LIMIT " + limit + " MATCH (s)-[r:NEXT]->(nextStop) RETURN s, r";
            Map<String,Object> params = new HashMap<>();
            params.put("searchTerm", like);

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

        //le tri
        Set<StopRep> uniqueStopReps = new HashSet<>(possibleStopRep);


        for(StopRep stopRep : uniqueStopReps){
            System.out.println(stopRep);
        }

        System.out.println(uniqueStopReps.size());

        return uniqueStopReps;
    }

}
