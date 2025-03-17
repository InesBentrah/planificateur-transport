package fr.u_paris.gla.project;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    /**
     * Toutes les routes censées être gérées par React sont redirigées vers index.html
     * @return index.html
     */
    @GetMapping({"/", "/info"})
    public String home() {
        // Redirige la racine vers index.html
        return "forward:/index.html";
    }

    @RequestMapping(value = "/{path:[^\\.]*}")
    public String redirect() {
        // Redirige toutes les requêtes non mappées vers la racine
        return "redirect:/";
    }

    /**
     * Renvoie des informations en JSON
     * @return Informations en JSON
     */
    @GetMapping("/api/info")
    @ResponseBody
    public Map<String, String> getInfo() {
        // Renvoie des informations supplémentaires en JSON
        Map<String, String> info = new HashMap<>();
        info.put("name", "Hydrogen Project");
        info.put("version", "1.0.0");
        info.put("description", "This is a sample project using Spring Boot and React.");
        return info;
    }
}