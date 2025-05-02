package fr.u_paris.gla.project.graph;

import java.util.*;
import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;

public class Parcours_Dijkstra extends Parcours {

    public Parcours_Dijkstra(EmbeddedNeo4j embeddedNeo4j,StopServices stopServices) { super(embeddedNeo4j,stopServices); }

    @Override
    public Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance) {
        return distance ? Comparator.comparingDouble(distances::get)
                        : Comparator.comparingDouble(duree::get);
    }

    public void parcours() {
        Coordonnees c1 = new Coordonnees(49.033283246923645, 2.634610246629475);
        Coordonnees c2 = new Coordonnees(49.04813753798484, 2.5063301963915667);

        try{ 
            Parcours_Dijkstra recherche = new Parcours_Dijkstra(this.embeddedNeo4j,this.stopServices);
            boolean trajetTemps = false;
            recherche.plusCourtChemin(c1, c2, trajetTemps);
            Trajet res = recherche.getTrajet(c1, c2);

            // Sérialisation en JSON
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(res);
            
            // Affichage du trajet en format JSON
            System.out.println("Trajet Sérialisé (Dijkstra) : \n"+json);

            System.out.println("Distance totale: " + res.getDistance() + " km");
            System.out.println("Temps total: " + res.getDuree() + " minutes");
            System.out.println("Nombres d'arrêts passés : " + res.length());
        }catch(IOException e){
            throw new RuntimeException(e);
        }
    }
}