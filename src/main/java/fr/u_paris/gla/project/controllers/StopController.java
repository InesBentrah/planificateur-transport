package fr.u_paris.gla.project.idfm;

import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stops")
public class StopController {

    private static final List<StopEntry> STOPS = Arrays.asList(
        new StopEntry("Châtelet", 2.347, 48.858),
        new StopEntry("Opéra", 2.332, 48.870),
        new StopEntry("République", 2.366, 48.867),
        new StopEntry("Bastille", 2.369, 48.853)
    );

    @GetMapping
    public List<StopEntry> getStops(@RequestParam(required = false) String query) {
        return STOPS.stream()
            .filter(stop -> query == null || stop.lname.toLowerCase().contains(query.toLowerCase()))
            .sorted()
            .collect(Collectors.toList());
    }
}
