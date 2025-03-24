package fr.u_paris.gla.project.idfm;

import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.DirectedWeightedPseudograph;
import org.graphstream.graph.Graph;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.ui.view.Viewer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class TransportGraph {
    public static void main(String[] args) {
        System.setProperty("org.graphstream.ui", "swing");
        String filePath = "test2.csv"; // Remplace avec le chemin de ton fichier
        Map<String, DirectedWeightedPseudograph<String, DefaultWeightedEdge>> graphs = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length < 8) continue; // Vérifier que la ligne est correcte

                String lineNumber = parts[0];
                String startStation = parts[2];
                String endStation = parts[4];
                double time = parseTime(parts[6]);

                graphs.putIfAbsent(lineNumber, new DirectedWeightedPseudograph<>(DefaultWeightedEdge.class));
                DirectedWeightedPseudograph<String, DefaultWeightedEdge> graph = graphs.get(lineNumber);

                graph.addVertex(startStation);
                graph.addVertex(endStation);
                DefaultWeightedEdge edge = graph.addEdge(startStation, endStation);
                if (edge != null) {
                    graph.setEdgeWeight(edge, time);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Affichage des graphes avec GraphStream
        for (String lineNumber : graphs.keySet()) {
            System.out.println("Graph for Line " + lineNumber + ": " + graphs.get(lineNumber));
            drawGraph(graphs.get(lineNumber), "Line " + lineNumber);
        }
    }

    private static int parseTime(String timeStr) {
        try {
            String[] parts = timeStr.replaceAll("\"", "").trim().split(":");
            int minutes = Integer.parseInt(parts[0]);
            int seconds = Integer.parseInt(parts[1]);

            return minutes * 60 + seconds;
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.err.println("Erreur de conversion du temps: " + timeStr);
            return -1;
        }
    }

    private static void drawGraph(DirectedWeightedPseudograph<String, DefaultWeightedEdge> jgraphtGraph, String title) {

        Graph graphStream = new SingleGraph(title);

        // Ajouter les sommets
        for (String vertex : jgraphtGraph.vertexSet()) {
            graphStream.addNode(vertex).setAttribute("ui.label", vertex);
        }

        // Ajouter les arêtes
        for (DefaultWeightedEdge edge : jgraphtGraph.edgeSet()) {
            String source = jgraphtGraph.getEdgeSource(edge);
            String target = jgraphtGraph.getEdgeTarget(edge);
            double weight = jgraphtGraph.getEdgeWeight(edge);
            org.graphstream.graph.Edge e = graphStream.addEdge(source + "-" + target, source, target, true);
            e.setAttribute("ui.label", String.format("%.2f", weight));
        }

        // Afficher le graphe
        graphStream.setAttribute("ui.stylesheet", "node { fill-color: blue; text-size: 14px; } edge { text-size: 14px; }");
        graphStream.setAttribute("ui.title", title);
        Viewer viewer = graphStream.display();
        viewer.setCloseFramePolicy(Viewer.CloseFramePolicy.HIDE_ONLY);
    }
}