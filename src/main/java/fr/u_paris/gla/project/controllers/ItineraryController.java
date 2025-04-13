package fr.u_paris.gla.project.controllers;

import fr.u_paris.gla.project.graph.Coordonnees;
import fr.u_paris.gla.project.graph.EmbeddedNeo4j;
import fr.u_paris.gla.project.graph.Parcours;
import fr.u_paris.gla.project.graph.Trajet;
import org.neo4j.graphdb.GraphDatabaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * Contrôleur pour gérer les requêtes API liées aux itinéraires.
 */
@RestController
@RequestMapping("/api/itineraries")
public class ItineraryController {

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
            
            // Récupération de l'instance de la base de données
            GraphDatabaseService gds = EmbeddedNeo4j.getInstance();
            
            // Création d'une instance de Parcours pour calculer l'itinéraire
            Parcours recherche = new Parcours(gds);
            
            // Calcul du plus court chemin
            recherche.plusCourtChemin(startCoord, endCoord);
            
            // Récupération du trajet calculé
            Trajet trajet = recherche.getTrajet(startCoord, endCoord);
            
            return ResponseEntity.ok(trajet);
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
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
            
            // Récupération de l'instance de la base de données
            GraphDatabaseService gds = EmbeddedNeo4j.getInstance();
            
            // Création d'une instance de Parcours pour calculer l'itinéraire
            Parcours recherche = new Parcours(gds);
            
            // Calcul du plus court chemin
            recherche.plusCourtChemin(startCoord, endCoord);
            
            // Récupération du trajet calculé
            Trajet trajet = recherche.getTrajet(startCoord, endCoord);
            
            return ResponseEntity.ok(trajet);
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Classe interne pour représenter une requête d'itinéraire.
     */
    public static class ItineraryRequest {
        private double startLat;
        private double startLon;
        private double endLat;
        private double endLon;
        
        // Getters et setters
        public double getStartLat() { return startLat; }
        public void setStartLat(double startLat) { this.startLat = startLat; }
        
        public double getStartLon() { return startLon; }
        public void setStartLon(double startLon) { this.startLon = startLon; }
        
        public double getEndLat() { return endLat; }
        public void setEndLat(double endLat) { this.endLat = endLat; }
        
        public double getEndLon() { return endLon; }
        public void setEndLon(double endLon) { this.endLon = endLon; }
    }
}
