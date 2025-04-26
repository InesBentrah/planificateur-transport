package fr.u_paris.gla.project.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Classe de test pour le contrôleur TileController.
 * Cette classe utilise MockMvc pour tester les points d'entrée de l'API REST.
 */
@WebMvcTest(TileController.class)
class TileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * Test de la récupération d'une tuile valide pour la région Île-de-France.
     * Vérifie que le type de contenu est image/png et que la tuile n'est pas vide.
     * @throws Exception si une erreur se produit lors de la requête
     */
    @Test
    void testGetTile_IleDeFrance_ReturnsTilePng() throws Exception {
        mockMvc.perform(get("/api/tiles/10/518/352.png"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("image/png")))
                .andExpect(result -> {
                    byte[] responseBytes = result.getResponse().getContentAsByteArray();
                    byte[] emptyBytes = new ClassPathResource("static/empty.png").getInputStream().readAllBytes();
                    assertThat(responseBytes).isNotEqualTo(emptyBytes);
                });
    }

    /**
     * Test de la récupération d'une tuile en dehors de la France.
     * Vérifie que le type de contenu est image/png et que la tuile est vide (empty.png).
     * @throws Exception
     */
    @Test
    void testGetTile_OutsideFrance_ReturnsEmptyPng() throws Exception {
        // Example: z=10, x=0, y=0 (these coordinates should NOT exist in your resources)
        mockMvc.perform(get("/api/tiles/10/0/0.png"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("image/png")))
                .andExpect(result -> {
                    // The resource should be empty.png
                    byte[] responseBytes = result.getResponse().getContentAsByteArray();
                    byte[] emptyBytes = new ClassPathResource("static/empty.png").getInputStream().readAllBytes();
                    assertThat(responseBytes).isEqualTo(emptyBytes);
                });
    }
}