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
        Coordonnees c1 = new Coordonnees(48.81041964711176, 2.2061025387025635); //48.829925765928905 2.376487371168301 //48.830006377536904 2.3764237443204546
        //48.81041964711176, 2.2061025387025635 thomas
        Coordonnees c2 = new Coordonnees(48.892229801568206, 2.238418596250407);

        try{ 
            Parcours_Dijkstra recherche = new Parcours_Dijkstra(this.embeddedNeo4j,this.stopServices);
            boolean trajetTemps = false;
            recherche.plusCourtChemin(c1, c2, trajetTemps);
            Trajet res = recherche.getTrajet();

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