package fr.u_paris.gla.project.graph;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Classe de test pour vérifier les fonctionnalités de sérialisation JSON de Trajet.
 * Ces tests valident la conversion d'objets Trajet en représentation JSON.
 */
class TrajetSerializerTest {

    /**
     * Teste la sérialisation d'un trajet vers le format JSON.
     * Vérifie que la structure JSON générée contient tous les éléments attendus
     * avec leurs valeurs correctes : la liste des arrêts, les lignes empruntées,
     * les couleurs, la distance totale et la durée.
     * 
     * @throws Exception Si une erreur survient pendant la sérialisation
     */
    @Test
    void testSerialize() throws Exception {
        Stop stop1 = new Stop("Stop1", new Coordonnees(0.0, 0.0));
        Stop stop2 = new Stop("Stop2", new Coordonnees(1.0, 1.0));
        Trajet trajet = new Trajet();
        trajet.addTransport(stop2, "L2", 0.0, 30, "Blue", "12:00", "11:30");
        trajet.addTransport(stop1, "L1", 100.0, 30, "Red", "12:00", "11:30");

        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(trajet);

        assertEquals(
            """
                {
                    "deroulement": [
                        {
                            "stop": {
                                "nomArret": "Stop1",
                                "coordonnees": {
                                    "latitude": 0.0,
                                    "longitude": 0.0
                                }
                            },
                            "ligne": "L1",
                            "color": "Red",
                            "nextscheduletime": "12:00",
                            "time": "11:30"
                        },
                        {
                            "stop": {
                                "nomArret": "Stop2",
                                "coordonnees": {
                                    "latitude": 1.0,
                                    "longitude": 1.0
                                }
                            },
                            "ligne": "L2",
                            "color": "Blue",
                            "nextscheduletime": "12:00",
                            "time": "11:30"
                        }
                    ],
                    "distance": 100.0,
                    "duree": 60
                }
            """.replaceAll("\\s", ""),
            json.replaceAll("\\s+", ""));
    }
}