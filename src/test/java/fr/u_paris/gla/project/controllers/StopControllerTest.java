package fr.u_paris.gla.project.controllers;

import fr.u_paris.gla.project.graph.StopRep;
import fr.u_paris.gla.project.graph.StopServices;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static java.lang.Integer.min;
import static org.hamcrest.Matchers.hasSize;

/**
 * Classe de test pour le contrôleur StopController.
 * Cette classe utilise MockMvc pour tester les points d'entrée de l'API REST.
 */
@WebMvcTest(StopController.class)
@Import(StopControllerTest.MockConfig.class)
class StopControllerTest {

    /**
     * MockMvc est utilisé pour effectuer des requêtes HTTP simulées
     * et vérifier les réponses du contrôleur.
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * Service simulé pour gérer les arrêts (stops).
     * Ce service est mocké pour isoler les tests du contrôleur.
     */
    @Autowired
    private StopServices stopServices;

    /**
     * Ensemble d'arrêts (stops) utilisés comme données de test.
     */
    private Set<StopRep> stops = Set.of(
        new StopRep("Gare de Lyon", 0, 0),
        new StopRep("Gare Saint-Lazare", 1, 1),
        new StopRep("Gare Montparnasse", 2, 2),
        new StopRep("Gare de l'Est", 3, 3),
        new StopRep("Gare de Bercy", 4, 4)
    );

    /**
     * Configuration de mock pour injecter un service simulé (StopServices).
     */
    static class MockConfig {
        /**
         * Crée un mock de StopServices pour les tests.
         * 
         * @return une instance mockée de StopServices
         */
        @Bean
        public StopServices stopServices() {
            return mock(StopServices.class);
        }
    }

    /**
     * Teste le point d'entrée de l'API pour récupérer les arrêts
     * en fonction d'une requête (query) et d'une limite (limit).
     * 
     * @throws Exception si une erreur survient lors de l'exécution du test
     */
    @Test
    void getStops_withQuery_returnsStops() throws Exception {
        int limit = 5;

        when(stopServices.possibleStop("gare", limit)).thenReturn(stops);

        mockMvc.perform(get("/api/stops")
                .param("query", "gare")
                .param("limit", String.valueOf(limit)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            // Vérifie que la longueur du tableau est égale au nombre d'arrêts
            .andExpect(jsonPath("$", hasSize(min(stops.size(), limit))));
    }

    /**
     * Teste le point d'entrée de l'API pour récupérer les arrêts
     * sans fournir de requête (query).
     * Vérifie que la réponse est un ensemble vide.
     * 
     * @throws Exception si une erreur survient lors de l'exécution du test
     */
    @Test
    void getStops_withoutQuery_returnsEmptySet() throws Exception {
        mockMvc.perform(get("/api/stops"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }
}