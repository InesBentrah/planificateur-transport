package fr.u_paris.gla.project;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // Redirige la racine vers index.html
        return "forward:/index.html";
    }

    @RequestMapping(value = "/{path:[^\\.]*}")
    public String redirect() {
        // Redirige toutes les requêtes non mappées vers index.html
        return "redirect:/";
    }
}