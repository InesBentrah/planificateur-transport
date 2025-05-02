package fr.u_paris.gla.project.graph;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.neo4j.graphdb.GraphDatabaseService;
import org.neo4j.graphdb.Label;
import org.neo4j.graphdb.Node;
import org.neo4j.graphdb.Relationship;
import org.neo4j.graphdb.ResourceIterable;
import org.neo4j.graphdb.ResourceIterator;
import org.neo4j.graphdb.Result;
import org.neo4j.graphdb.Transaction;

/**
 * Classe de test pour la classe abstraite Parcours.
 * Ces tests vérifient le fonctionnement des algorithmes de calcul de parcours
 * en utilisant une implémentation concrète de test et des mocks Neo4j.
 */
class ParcoursTest {

    /**
     * Implémentation concrète de la classe Parcours pour les tests.
     * Cette classe interne fournit une implémentation simple du comparateur
     * pour permettre de tester les méthodes de la classe abstraite Parcours.
     */
    private class TestParcours extends Parcours {
        public TestParcours(EmbeddedNeo4j embeddedNeo4j) {
            super(embeddedNeo4j);
        }

        @Override
        public Comparator<Coordonnees> getComparator(Coordonnees endStop, boolean distance) {
            // Implémentation simple pour les tests - compare soit par distance, soit par durée
            return Comparator.comparingDouble(c -> distance ? 
                distances.getOrDefault(c, Double.MAX_VALUE) : 
                duree.getOrDefault(c, Integer.MAX_VALUE).doubleValue());
        }
    }

    @Mock
    private EmbeddedNeo4j mockNeo4j;
    
    @Mock
    private GraphDatabaseService mockGraphDb;
    
    @Mock
    private Transaction mockTransaction;
    
    @Mock
    private Result mockResult;
    
    private TestParcours parcours;

    /**
     * Configuration initiale avant chaque test.
     * Initialise les mocks et crée une instance de TestParcours.
     */
    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Configuration de la chaîne de mocks
        when(mockNeo4j.getGraphDb()).thenReturn(mockGraphDb);
        when(mockGraphDb.beginTx()).thenReturn(mockTransaction);
        
        // Simulation d'un itérateur de ressources vide pour les noeuds
        ResourceIterator<Node> mockIterator = mock(ResourceIterator.class);
        when(mockIterator.hasNext()).thenReturn(false); // Simule un itérateur vide
        when(mockTransaction.findNodes(any(Label.class))).thenReturn(mockIterator);
        
        // Création de l'instance de test avec le mock
        parcours = new TestParcours(mockNeo4j);
    }

    /**
     * Teste la méthode parseTime de la classe Parcours.
     * Vérifie que le temps est correctement converti en minutes avec arrondissement.
     */
    @Test
    void testParseTime() {
        // Test de l'analyse des chaînes de temps
        assertEquals(5, Parcours.parseTime("5:00"));
        assertEquals(6, Parcours.parseTime("5:30"));
        assertEquals(2, Parcours.parseTime("1:45"));
        assertEquals(2, Parcours.parseTime("1:15"));
    }

    /**
     * Teste la méthode clearMaps de la classe Parcours.
     * Vérifie que toutes les structures de données sont correctement réinitialisées.
     */
    @Test
    void testClearMaps() {
        // Configuration des données de test dans les maps
        Coordonnees coord = new Coordonnees(48.8566, 2.3522);
        parcours.distances.put(coord, 10.0);
        parcours.duree.put(coord, 15);
        parcours.previous.put(coord, new Coordonnees(48.0, 2.0));
        parcours.lineMap.put(coord, "Line1");
        parcours.lineColorMap.put(coord, "Red");
        
        // Appel de la méthode à tester
        parcours.clearMaps();
        
        // Vérification que les maps sont correctement vidées
        assertTrue(parcours.previous.isEmpty(), "La map previous devrait être vide");
        assertTrue(parcours.lineMap.isEmpty(), "La map lineMap devrait être vide");
        assertTrue(parcours.lineColorMap.isEmpty(), "La map lineColorMap devrait être vide");
        
        // Vérification que les valeurs sont réinitialisées aux valeurs par défaut
        assertEquals(Double.MAX_VALUE, parcours.distances.get(coord), "La distance devrait être réinitialisée à MAX_VALUE");
        assertEquals(Integer.MAX_VALUE, parcours.duree.get(coord), "La durée devrait être réinitialisée à MAX_VALUE");
    }

    /**
     * Teste la méthode plusCourtChemin de la classe Parcours.
     * Simule un graphe avec 3 noeuds connectés et vérifie le calcul du plus court chemin.
     */
    @SuppressWarnings("unchecked")
    @Test
    void testPlusCourtChemin() {
        /**
         * But : Tester la méthode plusCourtChemin de la classe Parcours
         * On va simuler un graphe avec 3 noeuds et 2 relations entre eux.
         * startNode ――(5.0 dist, 4 min)――> middleNode ――(5.0 dist, 5 min)――> endNode
         */
        
        // Création des noeuds et relations mocks
        Node startNode = mock(Node.class);
        Node middleNode = mock(Node.class);
        Node endNode = mock(Node.class);
        
        Relationship rel1 = mock(Relationship.class);
        Relationship rel2 = mock(Relationship.class);
        
        // Configuration des coordonnées pour les noeuds
        Coordonnees startCoord = new Coordonnees(48.0, 2.0);
        Coordonnees middleCoord = new Coordonnees(48.1, 2.1);
        Coordonnees endCoord = new Coordonnees(48.2, 2.2);
        
        // Configuration des propriétés des noeuds
        when(startNode.getProperty("lat")).thenReturn(startCoord.getLatitude());
        when(startNode.getProperty("lon")).thenReturn(startCoord.getLongitude());
        when(startNode.getProperty("name")).thenReturn("Start");
        
        when(middleNode.getProperty("lat")).thenReturn(middleCoord.getLatitude());
        when(middleNode.getProperty("lon")).thenReturn(middleCoord.getLongitude());
        when(middleNode.getProperty("name")).thenReturn("Middle");
        
        when(endNode.getProperty("lat")).thenReturn(endCoord.getLatitude());
        when(endNode.getProperty("lon")).thenReturn(endCoord.getLongitude());
        when(endNode.getProperty("name")).thenReturn("End");
        
        /** 
         * Simulation des relations entre les noeuds
         * On configure deux relations: startNode -> middleNode et middleNode -> endNode
         */
        // Configuration de la première relation (startNode -> middleNode)
        when(rel1.getOtherNode(startNode)).thenReturn(middleNode);
        when(rel1.getProperty("distance")).thenReturn(5.0);
        when(rel1.getProperty("time")).thenReturn("4:00");
        when(rel1.getProperty("line")).thenReturn("Line1");
        when(rel1.getProperty("color")).thenReturn("Red");
        when(rel1.isType(EmbeddedNeo4j.RelTypes.NEXT)).thenReturn(true); // C'est un trajet en transport
        
        // Configuration de la deuxième relation (middleNode -> endNode)
        when(rel2.getOtherNode(middleNode)).thenReturn(endNode);
        when(rel2.getProperty("distance")).thenReturn(5.0);
        when(rel2.getProperty("time")).thenReturn("5:00");
        when(rel2.getProperty("line")).thenReturn("Line2");
        when(rel2.getProperty("color")).thenReturn("Blue");
        when(rel2.isType(EmbeddedNeo4j.RelTypes.NEXT)).thenReturn(true); // C'est un trajet en transport
        
        /**
         * Configuration des itérables et itérateurs pour simuler l'exploration du graphe
         */
        // Création des itérables de ressources pour les relations
        ResourceIterable<Relationship> startNodeRels = mock(ResourceIterable.class);
        ResourceIterable<Relationship> middleNodeRels = mock(ResourceIterable.class);
        ResourceIterable<Relationship> endNodeRels = mock(ResourceIterable.class);
        
        // Création des itérateurs de ressources pour les relations
        ResourceIterator<Relationship> startNodeRelIterator = mock(ResourceIterator.class);
        ResourceIterator<Relationship> middleNodeRelIterator = mock(ResourceIterator.class);
        ResourceIterator<Relationship> endNodeRelIterator = mock(ResourceIterator.class);
        
        // Configuration du comportement des itérateurs de ressources
        when(startNodeRelIterator.hasNext()).thenReturn(true, false); // Premier appel retourne true, ensuite false
        when(startNodeRelIterator.next()).thenReturn(rel1);
        
        when(middleNodeRelIterator.hasNext()).thenReturn(true, false);
        when(middleNodeRelIterator.next()).thenReturn(rel2);
        
        when(endNodeRelIterator.hasNext()).thenReturn(false); // Pas de relations sortantes
        
        // Liaison des itérables aux itérateurs
        when(startNodeRels.iterator()).thenReturn(startNodeRelIterator);
        when(middleNodeRels.iterator()).thenReturn(middleNodeRelIterator);
        when(endNodeRels.iterator()).thenReturn(endNodeRelIterator);
        
        // Configuration des relations pour chaque noeud
        when(startNode.getRelationships()).thenReturn(startNodeRels);
        when(middleNode.getRelationships()).thenReturn(middleNodeRels);
        when(endNode.getRelationships()).thenReturn(endNodeRels);
        
        /**
         * Simulation des requêtes à la base de données Neo4j
         * On configure les résultats des requêtes pour retourner les noeuds appropriés
         */
        Result mockStartResult = mock(Result.class);
        Map<String, Object> startResultMap = new HashMap<>();
        startResultMap.put("s", startNode);
        when(mockStartResult.hasNext()).thenReturn(true);
        when(mockStartResult.next()).thenReturn(startResultMap);
        
        Result mockMiddleResult = mock(Result.class);
        Map<String, Object> middleResultMap = new HashMap<>();
        middleResultMap.put("s", middleNode);
        when(mockMiddleResult.hasNext()).thenReturn(true);
        when(mockMiddleResult.next()).thenReturn(middleResultMap);
        
        // Configuration du comportement dynamique en fonction des paramètres de requête
        when(mockTransaction.execute(anyString(), any(Map.class))).thenAnswer(invocation -> {
            Map<String, Object> params = invocation.getArgument(1);
            
            if (params != null) {
                // Retourne le noeud de départ si les coordonnées correspondent
                if (params.get("lat").equals(startCoord.getLatitude()) && 
                    params.get("lon").equals(startCoord.getLongitude())) {
                    return mockStartResult;
                }
                
                // Retourne le noeud intermédiaire si les coordonnées correspondent
                if (params.get("lat").equals(middleCoord.getLatitude()) && 
                    params.get("lon").equals(middleCoord.getLongitude())) {
                    return mockMiddleResult;
                }
            }
            
            // Par défaut, retourne un résultat vide
            return mock(Result.class);
        });
        
        // Ajout manuel des arrêts dans la stopMap
        parcours.stopMap.put(startCoord, new Stop("Start", startCoord));
        parcours.stopMap.put(middleCoord, new Stop("Middle", middleCoord));
        parcours.stopMap.put(endCoord, new Stop("End", endCoord));
        
        // Exécution de la méthode à tester
        parcours.plusCourtChemin(startCoord, endCoord, true);
        
        // Vérification des résultats
        // Rappel : startNode ――(5.0 dist, 4 min)――> middleNode ――(5.0 dist, 5 min)――> endNode
        assertEquals(10.0, parcours.distances.get(endCoord), "La distance totale devrait être de 10.0 (5.0 + 5.0)");
        assertEquals(9, parcours.duree.get(endCoord), "La durée totale devrait être de 9 minutes (4 + 5)");
        assertEquals(middleCoord, parcours.previous.get(endCoord), "Le chemin devrait passer par le noeud intermédiaire");
    }

    @AfterEach
    void tearDown() {
        parcours.clearMaps(); // Réinitialisation des maps après chaque test
    }
}