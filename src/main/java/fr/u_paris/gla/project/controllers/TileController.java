package fr.u_paris.gla.project.controllers;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import fr.u_paris.gla.project.AppDataManager;

/**
 * Contrôleur pour gérer les requêtes liées aux tuiles de la carte.
 */
@Controller
@Profile({"default"})
public class TileController {

    /** Gestionnaire de données de l'application, fournit les chemins des fichiers */
    private final AppDataManager appDataManager;

    /**
     * Constructeur de la classe TileController.
     * 
     * @param appDataManager le gestionnaire de données de l'application
     */
    @Autowired
    public TileController(AppDataManager appDataManager) {
        this.appDataManager = appDataManager;
    }

    /**
     * Retourne une tuile de la carte selon les coordonnées.
     * @param z Niveau de zoom
     * @param x Coordonnée X
     * @param y Coordonnée Y
     * @return La ressource de la tuile ou une erreur si non trouvée
     */
    @GetMapping(value = "/api/tiles/{z}/{x}/{y}.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> getTile(
            @PathVariable int z, 
            @PathVariable int x, 
            @PathVariable int y) {
        
        // Chemin vers la tuile dans les ressources
        try {
            return ResponseEntity.ok(appDataManager.getTileResource(z, x, y));
        } 
        catch (IOException e){
            return ResponseEntity.notFound().build();
        } 
    }
}