package fr.u_paris.gla.project.controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Contrôleur principal gérant les routes de l'application.
 * Il s'occupe de la redirection des routes vers l'application React
 * et fournit des points d'accès API.
 */
@Controller
@Profile({"default"})
public class HomeController {

    /**
     * Gère les routes principales de l'application.
     * Toutes les routes censées être gérées par React sont redirigées vers index.html
     * 
     * @return La vue "index.html" qui contient l'application React
     */
    @GetMapping({"/", "/info"})
    public String home() {
        // Redirige la racine vers index.html
        return "forward:/index.html";
    }

    /**
     * Intercepte toutes les routes non mappées et les redirige vers la racine.
     * Cette méthode permet de gérer les routes de l'application React en mode HTML5.
     * 
     * @return Une redirection vers la route racine
     */
    @RequestMapping(value = "/{path:[^\\.]*}")
    public String redirect() {
        // Redirige toutes les requêtes non mappées vers la racine
        return "redirect:/";
    }

    /**
     * Point d'accès API qui fournit des informations sur l'application.
     * Retourne les données au format JSON contenant le nom, la version 
     * et la description du projet.
     * 
     * @return Une Map contenant les informations de l'application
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