package fr.u_paris.gla.project.graph;

import fr.u_paris.gla.project.idfm.StopEntry;

import java.util.HashSet;
import java.util.Objects;

public class StopRep extends StopEntry {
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

    /**
     * compare les deux arrêts et regarde si ils sont les mêmes juste l'équivalent dans l'autre sens (donc seul différence les coordonnées)
     * @param other le stop que l'on souhaite comparer
     */
    public boolean isSameStop (StopRep other){//debug

        if(!(other.lname.equals(this.lname))){ return false; }

        if(other.connections.size() != this.connections.size()){ return false; }

                for (String line : this.connections){
                    if(!other.connections.contains(line)){
                        return false;
                    }
                }

        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(lname, connections);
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

    //pour test
    public static void main(String[] args){
        StopRep s = new StopRep("Centre", 2.234,4.567);
        StopRep b = new StopRep("Centre", 2.234,4.567);

        s.addConnection("B");
        s.addConnection(("R"));
        s.addConnection("34");

        b.addConnection("B");
        b.addConnection(("R"));
        b.addConnection("34");

        System.out.println(s.isSameStop(b));
        System.out.println(s);


    }
}
