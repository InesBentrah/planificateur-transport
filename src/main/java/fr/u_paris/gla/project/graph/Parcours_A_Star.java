package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.*;

import fr.u_paris.gla.project.utils.GPS;

public class Parcours_A_Star extends Parcours {

    public Parcours_A_Star(EmbeddedNeo4j embeddedNeo4j) { super(embeddedNeo4j); }
    
    @Override
    public Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance) {
        return distance
            /* Mise en place de l'heuristique avec g(n) = distances.get(n) et h(n) = distance(n, endStop) */
            ? Comparator.comparingDouble(n -> distances.get(n) + GPS.distance(n, endStop))
            /* Mise en place de l'heuristique avec g(n) = duree.get(n) et h(n) = distanceInMinute(distance(n, endStop)) */
            : Comparator.comparingDouble(n -> duree.get(n) + GPS.distanceInMinute(GPS.distance(n, endStop)));
    }

    public void parcours() {
        Coordonnees c1 = new Coordonnees(48.829925765928905, 2.376487371168301); //48.829925765928905 2.376487371168301 //48.830006377536904 2.3764237443204546
        Coordonnees c2 = new Coordonnees(48.77532646395088, 2.354991210566311);

        try {
            Parcours_A_Star recherche = new Parcours_A_Star(this.embeddedNeo4j);

            boolean distance = false;

            recherche.plusCourtChemin(c1, c2, distance);
            Trajet res = recherche.getTrajet(c1, c2);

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
