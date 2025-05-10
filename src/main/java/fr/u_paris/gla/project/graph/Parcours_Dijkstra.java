package fr.u_paris.gla.project.graph;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.u_paris.gla.project.io.ScheduleFormat;

public class Parcours_Dijkstra extends Parcours {

    public Parcours_Dijkstra(EmbeddedNeo4j embeddedNeo4j,StopServices stopServices) { super(embeddedNeo4j,stopServices); }

    @Override
    public Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance) {
        return distance ? Comparator.comparingDouble(distances::get)
                        : Comparator.comparingDouble(duree::get);
    }

    public void parcours() {
        Coordonnees c1 = new Coordonnees(48.89748580543307  ,   2.3872094881695145); //48.829925765928905 2.376487371168301 //48.830006377536904 2.3764237443204546
        // creteil 48.77975652677895 2.4593051692912615

        Coordonnees c2 = new Coordonnees( 48.842026565231485, 2.321110253115727);//48.77532646395088 2.354991210566311 //48.775326684341785 2.355032032091648
        //La Défense 48.892229801568206 2.238418596250407
        //bagneux 48.79333690627149 2.3220087047421583


        try{ 
            Parcours_Dijkstra recherche = new Parcours_Dijkstra(this.embeddedNeo4j,this.stopServices);
            boolean trajetTemps = false;
            String currenttime =  "11:00";//LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            ArrayList<Coordonnees> stationsAEviter = new ArrayList<>();
            ArrayList<String> lignesAEviter = new ArrayList<>();

            recherche.plusCourtChemin(c1, c2, trajetTemps, currenttime, stationsAEviter, lignesAEviter);
            System.out.println("current time: "+ currenttime);
            int currenttimeinminute = ScheduleFormat.convertToMinutes(currenttime);
            System.out.println("current time in minute: "+ currenttimeinminute);
            System.out.println("back to string: "+ ScheduleFormat.convertToTimeFormat(currenttimeinminute));
            Trajet res = recherche.getTrajet();
            //res.correctsRoute();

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