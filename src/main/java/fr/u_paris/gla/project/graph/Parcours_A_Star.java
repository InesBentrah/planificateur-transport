package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import fr.u_paris.gla.project.utils.GPS;

public class Parcours_A_Star extends Parcours {

    public Parcours_A_Star(EmbeddedNeo4j embeddedNeo4j, StopServices stopServices) { super(embeddedNeo4j, stopServices); }
    
    @Override
    public Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance) {
        return distance
            /* Mise en place de l'heuristique avec g(n) = distances.get(n) et h(n) = distance(n, endStop) */
            ? Comparator.comparingDouble(n -> distances.get(n) + GPS.distance(n, endStop))
            /* Mise en place de l'heuristique avec g(n) = duree.get(n) et h(n) = distanceInMinute(distance(n, endStop)) */
            : Comparator.comparingDouble(n -> duree.get(n) + GPS.distanceInMinute(GPS.distance(n, endStop)));
    }

    public void parcours() {
        Coordonnees c1 = new Coordonnees(48.81041964711176, 2.2061025387025635); //48.829925765928905 2.376487371168301 //48.830006377536904 2.3764237443204546
        //48.81041964711176, 2.2061025387025635 thomas
        Coordonnees c2 = new Coordonnees(48.892229801568206, 2.238418596250407);
        //;"48.892229801568206, 2.238418596250407" la L a defense

        try {
            Parcours_A_Star recherche = new Parcours_A_Star(this.embeddedNeo4j, this.stopServices);

            boolean distance = false;

            ArrayList<Coordonnees> stationsAEviter = new ArrayList<>();
            ArrayList<String> lignesAEviter = new ArrayList<>();

            recherche.plusCourtChemin(c1, c2, distance, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), stationsAEviter, lignesAEviter);
            Trajet res = recherche.getTrajet();
            res.correctsRoute();

            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(res);
            System.out.println("Trajet Sérialisé (A*) : \n" + json);
            System.out.println("Distance totale: " + res.getDistance() + " km");
            System.out.println("Durée totale: " + res.getDuree() + " min");
            System.out.println("Nombres d'arrêts passés : " + res.length());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
