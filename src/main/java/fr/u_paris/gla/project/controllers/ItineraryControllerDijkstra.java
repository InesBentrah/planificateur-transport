package fr.u_paris.gla.project.controllers;

import fr.u_paris.gla.project.graph.Coordonnees;
import fr.u_paris.gla.project.graph.EmbeddedNeo4j;
import fr.u_paris.gla.project.graph.Parcours_Dijkstra;
import fr.u_paris.gla.project.graph.Trajet;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;

import org.neo4j.graphdb.GraphDatabaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur pour gérer les requêtes API liées aux itinéraires.
 */
@RestController
@RequestMapping("/api/itineraries/djk")
@Profile({"default"})
public class ItineraryControllerDijkstra {

    @Autowired
    private EmbeddedNeo4j embeddedNeo4j;

    private Parcours_Dijkstra recherche;

    @PostConstruct
    public void init() {
        GraphDatabaseService gds = embeddedNeo4j.getGraphDb();
        this.recherche = new Parcours_Dijkstra(gds);
    }

    /**
     * Point de terminaison pour calculer un itinéraire entre deux points.
     *
     * @param startLat latitude du point de départ
     * @param startLon longitude du point de départ
     * @param endLat latitude du point d'arrivée
     * @param endLon longitude du point d'arrivée
     * @return un objet Trajet contenant l'itinéraire calculé
     */
    @GetMapping
    public ResponseEntity<Trajet> calculateItinerary(
            @RequestParam double startLat,
            @RequestParam double startLon,
            @RequestParam double endLat,
            @RequestParam double endLon) {
        
        try {
            // Création des coordonnées de départ et d'arrivée
            Coordonnees startCoord = new Coordonnees(startLat, startLon);
            Coordonnees endCoord = new Coordonnees(endLat, endLon);

            boolean trajetTemps = false; /* A MODIFIER SELON LA DEMANDE */
            
            // Calcul du plus court chemin
            this.recherche.plusCourtChemin(startCoord, endCoord, trajetTemps);
            
            // Récupération du trajet calculé
            Trajet trajet = recherche.getTrajet(startCoord, endCoord, trajetTemps);
            
            return ResponseEntity.ok(trajet);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Point de terminaison alternatif permettant de calculer un itinéraire
     * en utilisant un objet de requête pour plus de clarté.
     */
    @PostMapping
    public ResponseEntity<Trajet> calculateItineraryPost(@RequestBody ItineraryRequest request) {
        try {
            // Création des coordonnées de départ et d'arrivée
            Coordonnees startCoord = new Coordonnees(request.getStartLat(), request.getStartLon());
            Coordonnees endCoord = new Coordonnees(request.getEndLat(), request.getEndLon());
            
            boolean trajetTemps = false; /* A MODIFIER SELON LA DEMANDE */

            // Calcul du plus court chemin
            this.recherche.plusCourtChemin(startCoord, endCoord, trajetTemps);
            
            // Récupération du trajet calculé
            Trajet trajet = this.recherche.getTrajet(startCoord, endCoord, trajetTemps);
            
            return ResponseEntity.ok(trajet);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Classe interne pour représenter une requête d'itinéraire.
     */
    @Getter
    @Setter
    public static class ItineraryRequest {
        private double startLat;
        private double startLon;
        private double endLat;
        private double endLon;
    }
}
