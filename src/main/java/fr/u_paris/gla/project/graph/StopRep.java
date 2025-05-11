package fr.u_paris.gla.project.graph;

import fr.u_paris.gla.project.idfm.StopEntry;
import fr.u_paris.gla.project.utils.GPS;

import java.util.*;

/**
 * Classe représentant un arrêt enrichi avec gestion des correspondances.
 */
public class StopRep extends StopEntry {

    /**
     * Distance maximale pour considérer deux arrêts comme identiques (en mètres).
     */
    private static final double MAX_DISTANCE = 300;

    /**
     * Ensemble des lignes en correspondance à cet arrêt.
     */
    private HashSet<String> connections;

    /**
     * Constructeur de StopRep.
     * @param lname Nom de l'arrêt
     * @param longitude Longitude
     * @param latitude Latitude
     */
    public StopRep(String lname, double longitude, double latitude) {
        super(lname, longitude, latitude);
        this.connections = new HashSet<>();
    }

    /**
     * Ajoute une correspondance à l'arrêt.
     * @param line Ligne à ajouter
     */
    public void addConnection (String line){
        connections.add(line);
    }

    /**
     * Ajoute toutes les correspondances d'un autre arrêt.
     * @param stop Autre arrêt
     */
    public void addConnection (StopRep stop){
       for (String connect : stop.connections ){
           this.addConnection(connect);
       }
    }

    /**
     * Vérifie si deux arrêts sont considérés comme identiques.
     * @param other Autre arrêt à comparer
     * @return true si identiques, false sinon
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

    /**
     * Vérifie l'égalité entre deux objets StopRep.
     * @param obj Objet à comparer
     * @return true si égal, false sinon
     */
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

    /**
     * Retourne une représentation textuelle de l'arrêt.
     * @return Chaîne de caractères
     */
    @Override
    public String toString() {
        String res = this.lname + ", lat: " + this.latitude + " lon: " + this.longitude;
        res+= connections.toString();
        return res;
    }

    /**
     * Retourne le nom de l'arrêt.
     * @return Nom de l'arrêt
     */
    public String getLname() {
        return this.lname;
    }

    /**
     * Retourne les correspondances de l'arrêt.
     * @return Ensemble des lignes
     */
    public Set<String> getConnections() {
        return connections;
    }


    /**
     * Supprime les doublons d'une liste d'arrêts.
     * @param stops Liste d'arrêts
     * @return Liste sans doublons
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
