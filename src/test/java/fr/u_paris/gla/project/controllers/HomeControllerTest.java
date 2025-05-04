package fr.u_paris.gla.project.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Classe de test pour {@link HomeController}.
 * Teste les différents comportements des routes principales de l'application.
 */
@WebMvcTest(HomeController.class)
class HomeControllerTest {

    /**
     * MockMvc permet de simuler des requêtes HTTP pour tester les contrôleurs Spring MVC.
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * Teste que les routes "/" et "/info" renvoient un statut 200 et forwardent vers "index.html".
     * @throws Exception en cas d'erreur lors de l'exécution de la requête
     */
    @Test
    void testHome() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));

        mockMvc.perform(get("/info"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    /**
     * Teste que toute route inconnue redirige vers la racine ("/").
     * @throws Exception en cas d'erreur lors de l'exécution de la requête
     */
    @Test
    void testRedirect() throws Exception {
        mockMvc.perform(request(HttpMethod.GET, "/some-random-path"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    /**
     * Teste que la route "/api/info" retourne les informations du projet au format JSON.
     * @throws Exception en cas d'erreur lors de l'exécution de la requête
     */
    @Test
    void testGetInfo() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Hydrogen Project"))
                .andExpect(jsonPath("$.version").value("1.0.0"))
                .andExpect(jsonPath("$.description").value("This is a sample project using Spring Boot and React."));
    }

    /**
     * Teste que l'accès à une ressource statique inexistante retourne une erreur 4xx.
     * @throws Exception en cas d'erreur lors de l'exécution de la requête
     */
    @Test
    void testStaticResourceNotRedirected() throws Exception {
        mockMvc.perform(get("/main.js"))
                .andExpect(status().is4xxClientError());
    }
}