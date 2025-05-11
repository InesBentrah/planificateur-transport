package fr.u_paris.gla.project.controllers;

import com.fasterxml.jackson.databind.node.ObjectNode;

import fr.u_paris.gla.project.AppDataManager;
import fr.u_paris.gla.project.idfm.IDFMNetworkDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contrôleur pour accéder aux données des lignes IDFM.
 * Fournit des points de terminaison pour obtenir toutes les lignes et les détails d'une ligne spécifique.
 */
@RestController
@RequestMapping("/api/lines")
@Profile({"default"})
public class LineController {

    /** Gestionnaire de données de l'application, fournit les chemins des fichiers */
    private final IDFMNetworkDataService idfmNetworkDataService;

    /**
     * Constructeur de la classe TileController.
     * 
     * @param appDataManager le gestionnaire de données de l'application
     */
    @Autowired
    public LineController(AppDataManager appDataManager) {
        this.idfmNetworkDataService = appDataManager.getIdfmNetworkDataService();
    }

    /**
     * Récupère toutes les lignes, groupées par leur type.
     * Correspond à l'appel de {@link IDFMNetworkDataService#getLinesGroupedByType()}.
     *
     * @return Un {@link ObjectNode} contenant les lignes groupées par type.
     *         Exemple : GET /api/lines
     */
    @GetMapping
    public ResponseEntity<ObjectNode> getAllLines() {
        ObjectNode linesGroupedByType =
            idfmNetworkDataService.getLinesGroupedByType();
        if (linesGroupedByType == null || linesGroupedByType.isEmpty()) {
            // Ce cas pourrait ne pas se produire si getLinesGroupedByType retourne toujours une structure valide (même vide)
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(linesGroupedByType);
    }

    /**
     * Récupère les informations détaillées pour une ligne spécifique, identifiée par son ID.
     * Correspond à l'appel de {@link IDFMNetworkDataService#getDetailsJson(String)}.
     *
     * @param lineId L'ID de la ligne pour laquelle récupérer les détails.
     * @return Un {@link ResponseEntity} contenant l'{@link ObjectNode} avec les détails de la ligne
     *         si trouvée, ou un statut 404 Not Found sinon.
     *         Exemple : GET /api/lines/C01742
     */
    @GetMapping("/{lineId}")
    public ResponseEntity<ObjectNode> getLineDetails(
        @PathVariable String lineId
    ) {
        ObjectNode lineDetails = idfmNetworkDataService.getDetailsJson(lineId);

        // La méthode getDetailsJson retourne un ObjectNode vide si la ligne n'est pas trouvée
        // ou si des données essentielles sont manquantes. Nous vérifions isEmpty() qui est vrai pour un ObjectNode nouvellement créé.
        if (lineDetails == null || lineDetails.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(lineDetails);
    }
}
