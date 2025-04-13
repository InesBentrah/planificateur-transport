package fr.u_paris.gla.project.controllers;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Profile({"default", "web"})
public class TileController {

    @GetMapping(value = "/api/tiles/{z}/{x}/{y}.png", produces = MediaType.IMAGE_PNG_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> getTile(
            @PathVariable int z, 
            @PathVariable int x, 
            @PathVariable int y) {
        
        // Chemin vers la tuile dans les ressources
        String tilePath = String.format("static/tiles/%d/%d/%d.png", z, x, y);
        Resource resource = new ClassPathResource(tilePath);
        
        // Vérifier si la tuile existe
        if (resource.exists()) {
            return ResponseEntity.ok(resource);
        } else {
            // Retourner une tuile vide ou par défaut si la tuile demandée n'existe pas
            return ResponseEntity.ok(new ClassPathResource("static/empty.png"));
        }
    }
}