package fr.u_paris.gla.project.controllers;

import fr.u_paris.gla.project.graph.StopRep;
import fr.u_paris.gla.project.graph.StopServices;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Classe contrôleur pour gérer les requêtes API liées aux arrêts.
 * Fournit des appels pour récupérer les arrêts possibles en fonction d'une requête.
 */
@RestController
@RequestMapping("/api/stops")
@Profile({"default"})
public class StopController {

    /**
     * Dépendance de la couche service pour gérer les opérations liées aux arrêts.
     */
    private final StopServices stopServices;

    /**
     * Constructeur de StopController.
     * Initialise l'instance de StopServices.
     * 
     * @param stopServices le service d'arrêts à utiliser
     */
    @Autowired
    public StopController(StopServices stopServices) {
        this.stopServices = stopServices;
    }

    /**
     * Point de terminaison pour récupérer un ensemble d'arrêts possibles en fonction d'une requête.
     *
     * @param query la requête de recherche pour filtrer les arrêts (optionnelle).
     *              Si null ou vide, un ensemble vide est retourné.
     * @param limit le nombre maximum d'arrêts à retourner (par défaut 10).
     * @return un ensemble d'arrêts correspondant à la requête, ou un ensemble vide si aucune requête n'est fournie.
     */
    @GetMapping
    public List<StopRep> getStops(@RequestParam(required = false) String query,
                                 @RequestParam(defaultValue = "10") int limit) {
        if (query == null || query.trim().isEmpty()) {
            return List.of(); // Retourne un ensemble vide si aucune requête n'est fournie
        }
        return stopServices.possibleStop(query, limit);
    }
}
