package fr.u_paris.gla.project.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import fr.u_paris.gla.project.AppDataManager;

import static org.mockito.Mockito.*;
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
    
    @MockitoBean
    private AppDataManager appDataManager;

    /**
     * Test de la récupération d'une tuile valide pour la région Île-de-France.
     * Vérifie que le type de contenu est image/png et que la tuile n'est pas vide.
     * @throws Exception si une erreur se produit lors de la requête
     */
    @Test
    void testGetTile_IleDeFrance_ReturnsTilePng() throws Exception {
        // Mock the AppDataManager to return a real tile
        Resource tileResource = new ClassPathResource("static/tiles/10/518/352.png");
        when(appDataManager.getTileResource(10, 518, 352)).thenReturn(tileResource);
        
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
     * @throws Exception si une erreur se produit lors de la requête
     */
    @Test
    void testGetTile_OutsideFrance_ReturnsEmptyPng() throws Exception {
        // Mock the AppDataManager to return the empty tile
        Resource emptyResource = new ClassPathResource("static/empty.png");
        when(appDataManager.getTileResource(10, 0, 0)).thenReturn(emptyResource);
        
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