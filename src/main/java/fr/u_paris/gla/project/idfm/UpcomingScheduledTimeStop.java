package fr.u_paris.gla.project.idfm;

import org.jgrapht.alg.util.Pair;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Classe utilitaire pour calculer les prochains horaires programmés entre deux arrêts.
 */
public class UpcomingScheduledTimeStop {

    /**
     * Calcule les prochains horaires programmés pour un arrêt donné.
     * @param provider Service de données réseau
     * @param lineId Identifiant de la ligne
     * @param originalStop Arrêt de départ
     * @param nextStop Arrêt suivant
     * @param date Heure de référence
     * @return Liste des horaires à venir
     */
    public static List<String> calculateUpcomingScheduledTimeStop(IDFMNetworkDataService provider, String lineId,
                                                                  String originalStop, String nextStop, String date) {

        // Input validation
        if (provider == null) {
            throw new IllegalArgumentException("Provider cannot be null");
        }
        if (lineId == null || lineId.isEmpty()) {
            throw new IllegalArgumentException("Line ID cannot be null or empty");
        }
        if (originalStop == null || originalStop.isEmpty()) {
            throw new IllegalArgumentException("Original stop cannot be null or empty");
        }
        if (nextStop == null || nextStop.isEmpty()) {
            throw new IllegalArgumentException("Next stop cannot be null or empty");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }

        // Get start stops with null check
        Map<String, List<LineStartStop>> startStops = provider.getStartStops();
        if (startStops == null) {
           // System.out.println("No start stops found for line ID: " + lineId);
            return Collections.emptyList();
        }

        List<LineStartStop> startStopList = startStops.get(lineId);
        if (startStopList == null || startStopList.isEmpty()) {
           // System.out.println("No start stops found for line ID num2 : " + lineId);
            return Collections.emptyList();
        }

        // Get valid bifurcations with null check
        List<List<Integer>> validBifurcations = getValidBifurcation(provider, lineId, originalStop, nextStop);
        if (validBifurcations.isEmpty()) {
          //  System.out.println("No valid bifurcations found for line ID: " + lineId);
            return Collections.emptyList();
        }

        // Filter start stops by valid bifurcations
        Iterator<LineStartStop> iterator = startStopList.iterator();
        while (iterator.hasNext()) {
            LineStartStop startStop = iterator.next();
            if (startStop == null || startStop.getBifurcations() == null ||
                    !containsAnyBifurcation(startStop.getBifurcations(), validBifurcations)) {
                iterator.remove();
            }
        }

        if (startStopList.isEmpty()) {
           // System.out.println("No start stops found for line ID num3 : " + lineId);
            return Collections.emptyList();
        }
        List<String> time  = new ArrayList<>();
        for (LineStartStop startStop : startStopList) {
            ScheduleGenByLineTer csvGen = new ScheduleGenByLineTer(lineId, startStop.getStartStopName());
            time.addAll(csvGen.getClosestSchedules(provider, date, validBifurcations,originalStop));
        }
        return time.stream()
                .distinct()
                .sorted()
                .limit(5)
                .collect(Collectors.toList());
    }

    /**
     * Vérifie si un ensemble de bifurcations contient au moins une bifurcation valide.
     * @param stopBifurcations Ensemble de bifurcations de l'arrêt
     * @param validBifurcations Liste des bifurcations valides
     * @return true si au moins une bifurcation est présente
     */
    private static boolean containsAnyBifurcation(Set<List<Integer>> stopBifurcations,
                                                  List<List<Integer>> validBifurcations) {
        for (List<Integer> validBif : validBifurcations) {
            if (stopBifurcations.contains(validBif)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Récupère les bifurcations valides entre deux arrêts.
     * @param provider Service de données réseau
     * @param lineId Identifiant de la ligne
     * @param originalStop Arrêt de départ
     * @param nextStop Arrêt suivant
     * @return Liste des bifurcations valides
     */
    private static List<List<Integer>> getValidBifurcation(IDFMNetworkDataService provider, String lineId, String originalStop, String nextStop){
        Map<String, List<Pair<List<Integer> ,Path>>> bifurcations = provider.getBifurcations();
        List<Pair<List<Integer> ,Path>> bif = bifurcations.get(lineId);
        List<List<Integer>> validBifurcations = new ArrayList<>();
        if (bif == null || bif.isEmpty()) {
           // System.out.println("No bifurcations found for line ID: " + lineId);
            return validBifurcations;
        }

        for(Pair<List<Integer> ,Path> bifurcation : bif){
            List<Integer> weights = bifurcation.getFirst();
            Path path = bifurcation.getSecond();
            Iterator<StopEntry> stopEntryIterator = path.iterator();

            while (stopEntryIterator.hasNext()) {
                StopEntry stopEntry = stopEntryIterator.next();
                if (stopEntry.lname.equals(originalStop)) {
                    if (stopEntryIterator.hasNext()) {
                        StopEntry nextEntry = stopEntryIterator.next();
                        if (nextEntry.lname.equals(nextStop)) {
                            validBifurcations.add(weights);
                        }
                    }
                    break;
                }
            }
        }
        return validBifurcations;
    }
}