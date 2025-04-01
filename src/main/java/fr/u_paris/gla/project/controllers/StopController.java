package fr.u_paris.gla.project.controllers;

import fr.u_paris.gla.project.graph.StopRep;
import fr.u_paris.gla.project.graph.StopServices;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stops")
public class StopController {

    private final StopServices stopServices;

    public StopController() throws IOException {
        this.stopServices = new StopServices();
    }

    @GetMapping
    public Set<StopRep> getStops(@RequestParam(required = false) String query,
            @RequestParam(defaultValue = "10") int limit) {
        if (query == null || query.trim().isEmpty()) {
            return Set.of(); // Retourne un ensemble vide si aucun paramètre n'est fourni
        }
        return stopServices.possibleStop(query, limit);
    }
}
