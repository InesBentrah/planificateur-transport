package fr.u_paris.gla.project.controllers;

import fr.u_paris.gla.project.graph.*;
import lombok.Getter;
import lombok.Setter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Contrôleur pour gérer les requêtes API liées aux itinéraires.
 */
@RestController
@RequestMapping("/api/itineraries")
@Profile({"default"})
public class ItineraryController {

    private final Parcours dijkstraAlgorithm;
    private final Parcours aStarAlgorithm;
    private Parcours recherche;

    @Autowired
    public ItineraryController(EmbeddedNeo4j embeddedNeo4j, StopServices stopServices) {
        this.dijkstraAlgorithm = new Parcours_Dijkstra(embeddedNeo4j, stopServices);
        this.aStarAlgorithm = new Parcours_A_Star(embeddedNeo4j, stopServices);
    }

    public Trajet calculateItinerary(
        double startLat,
        double startLon,
        double endLat,
        double endLon,
        boolean isDijkstra
    ) {
        // Création des coordonnées de départ et d'arrivée
        Coordonnees startCoord = new Coordonnees(startLat, startLon);
        Coordonnees endCoord = new Coordonnees(endLat, endLon);

        boolean trajetTemps = false; /* A MODIFIER SELON LA DEMANDE */
        
        // Calcul du plus court chemin
        this.recherche = isDijkstra ? this.dijkstraAlgorithm : this.aStarAlgorithm;
        //a vous de rajouter n'importe quel heure
        this.recherche.plusCourtChemin(startCoord, endCoord, trajetTemps, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        Trajet trajet = this.recherche.getTrajet();
        
        return trajet;
    }


    /**
     * Point de terminaison pour calculer un itinéraire entre deux points.
     *
     * @param startLat latitude du point de départ
     * @param startLon longitude du point de départ
     * @param endLat latitude du point d'arrivée
     * @param endLon longitude du point d'arrivée
     * @param isDijkstra indique si l'algorithme de Dijkstra doit être utilisé (true) ou A* (false)
     * @return un objet Trajet contenant l'itinéraire calculé
     */
    @GetMapping
    public ResponseEntity<Trajet> calculateItineraryGet(
        @RequestParam double startLat,
        @RequestParam double startLon,
        @RequestParam double endLat,
        @RequestParam double endLon,
        @RequestParam(defaultValue = "true") boolean isDijkstra
    ) {
        try {
            Trajet trajet = calculateItinerary(startLat, startLon, endLat, endLon, isDijkstra);
            if (trajet == null) {
                System.out.println("Aucun itinéraire trouvé.");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(trajet);
        } catch (Exception e) {
            System.out.println("Erreur lors du calcul de l'itinéraire : " + e.getMessage());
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
            Trajet trajet = calculateItinerary(request.getStartLat(), request.getStartLon(), request.getEndLat(), request.getEndLon(), request.isDijkstra());
            if (trajet == null) {
                System.out.println("Aucun itinéraire trouvé.");
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(calculateItinerary(request.getStartLat(), request.getStartLon(), request.getEndLat(), request.getEndLon(), request.isDijkstra()));
        } catch (Exception e) {
            System.out.println("Erreur lors du calcul de l'itinéraire : " + e.getMessage());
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
        private boolean isDijkstra = true; // Par défaut, on utilise Dijkstra
    }
}
