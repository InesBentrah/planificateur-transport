package fr.u_paris.gla.project.controllers;

import fr.u_paris.gla.project.graph.*;
import lombok.Getter;
import lombok.Setter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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

    @PostMapping
    public ResponseEntity<?> findItinerary(@RequestBody ItineraryRequest request) {
        try {
            // Utiliser l'horaire fourni ou l'heure actuelle si non spécifié
            String departureTime = request.getDepartureTime() != null ? 
                request.getDepartureTime() : 
                LocalTime.now(ZoneId.of("Europe/Paris")).format(DateTimeFormatter.ofPattern("HH:mm"));
            
            // Vérifier le format de l'heure
            try {
                LocalTime.parse(departureTime, DateTimeFormatter.ofPattern("HH:mm"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Format d'heure invalide. Utilisez HH:mm");
            }
            
            boolean isDijkstra = request.getAlgorithm() == null || "dijkstra".equalsIgnoreCase(request.getAlgorithm());
            
            // Récupérer les stations et lignes à éviter
            ArrayList<String> stationsToAvoid = request.getStationsToAvoid() != null ? 
                new ArrayList<>(request.getStationsToAvoid()) : 
                new ArrayList<>();
                
            ArrayList<String> linesToAvoid = request.getLinesToAvoid() != null ? 
                new ArrayList<>(request.getLinesToAvoid()) : 
                new ArrayList<>();
            
            Trajet trajet = calculateItinerary(
                request.getStartLat(),
                request.getStartLon(),
                request.getEndLat(),
                request.getEndLon(),
                isDijkstra,
                departureTime,
                request.isTimeOptimized(),
                stationsToAvoid,
                linesToAvoid
            );
            
            return ResponseEntity.ok(trajet);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors du calcul de l'itinéraire: " + e.getMessage());
        }
    }

    public Trajet calculateItinerary(
        double startLat,
        double startLon,
        double endLat,
        double endLon,
        boolean isDijkstra,
        String departureTime,
        boolean timeOptimized,
        ArrayList<String> stationsToAvoid,
        ArrayList<String> linesToAvoid
    ) {
        // Création des coordonnées de départ et d'arrivée
        Coordonnees startCoord = new Coordonnees(startLat, startLon);
        Coordonnees endCoord = new Coordonnees(endLat, endLon);
        
        // Calcul du plus court chemin
        this.recherche = isDijkstra ? this.dijkstraAlgorithm : this.aStarAlgorithm;
        this.recherche.plusCourtChemin(startCoord, endCoord, timeOptimized, departureTime, stationsToAvoid, linesToAvoid);
        return this.recherche.getTrajet();
    }
}

// Classe pour la requête
@Getter
@Setter
class ItineraryRequest {
    private double startLat;
    private double startLon;
    private double endLat;
    private double endLon;
    private String algorithm;
    private String departureTime;
    private boolean timeOptimized = false;
    private List<String> stationsToAvoid;
    private List<String> linesToAvoid;
}
