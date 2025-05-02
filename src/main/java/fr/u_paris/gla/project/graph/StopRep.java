package fr.u_paris.gla.project.graph;

import fr.u_paris.gla.project.idfm.StopEntry;
import fr.u_paris.gla.project.utils.GPS;

import java.util.*;

public class StopRep extends StopEntry {

    private static final double MAX_DISTANCE      = 300;
    private HashSet<String> connections;
    /**
     * Create the stop
     *
     * @param lname
     * @param longitude
     * @param latitude
     */
    public StopRep(String lname, double longitude, double latitude) {
        super(lname, longitude, latitude);
        this.connections = new HashSet<>();
    }

    /**
     * rajoute une correspondance à l'arrêt
     */
    public void addConnection (String line){
        connections.add(line);
    }

    public void addConnection (StopRep stop){

       for (String connect : stop.connections ){
           this.addConnection(connect);
       }
    }

    /**
     * compare les deux arrêts et regarde si ils sont les mêmes juste l'équivalent dans l'autre sens (donc seul différence les coordonnées)
     * @param other le stop que l'on souhaite comparer
     */
    public boolean isSameStop (StopRep other){

        if(!(other.lname.equals(this.lname))){ return false; }

        if(GPS.distance(this.latitude,this.longitude,other.latitude,other.longitude)*1000 <= MAX_DISTANCE) {return true;}

        if(other.connections.size() != this.connections.size()){ return false; }

                for (String line : this.connections){
                    if(!other.connections.contains(line)){
                        return false;
                    }
                }

        return true;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        StopRep other = (StopRep) obj;
        return this.isSameStop(other);
    }

    @Override
    public String toString() {
        String res = this.lname + ", lat: " + this.latitude + " lon: " + this.longitude;
        res+= connections.toString();
        return res;
    }

    public String getLname() {
        return this.lname;
    }

    public Set<String> getConnections() {
        return connections;
    }


    /**
     * Fusionne les duplicas d'une liste de StopRep
     * @param stops liste de stop
     */
    public static List<StopRep> removeDuplicata(List<StopRep> stops){
        List<StopRep> res = new ArrayList<>(stops.size());

        for (int i = 0; i < stops.size(); i++) {
            StopRep s1 = stops.get(i);
            System.out.println(stops.size());

            for (int j = stops.size() - 1; j > i; j--) {
                StopRep s2 = stops.get(j);

                if (s1.isSameStop(s2)) {
                    // Fusionne s2 dans s1 si nécessaire
                    s1.addConnection(s2);
                    // Supprime le doublon
                    stops.remove(j);
                }
            }

            res.add(s1);
        }


        return res;

    }

}
