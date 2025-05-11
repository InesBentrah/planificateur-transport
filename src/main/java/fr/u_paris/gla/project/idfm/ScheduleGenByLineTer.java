package fr.u_paris.gla.project.idfm;
import fr.u_paris.gla.project.io.ScheduleFormat;
import org.jgrapht.Graph;
import org.jgrapht.Graphs;
import java.util.*;

/**
 * Classe utilitaire pour générer des horaires par ligne et arrêt.
 */
public class ScheduleGenByLineTer {
    /** Identifiant de la ligne.*/
    private String LineID;

    /** Nom de l'arrêt.*/
    private String StopName;

    /**
     * Constructeur de ScheduleGenByLineTer.
     * @param LineID Identifiant de la ligne
     * @param stopName Nom de l'arrêt
     */
    public ScheduleGenByLineTer(String LineID, String stopName) {
        this.LineID = LineID;
        this.StopName = stopName;
    }

    /**
     * Crée une ligne CSV pour les horaires d'une ligne et d'un arrêt.
     * @param provider Service de données réseau
     * @return Ligne CSV générée
     */
    public String createLinesForStartStops(IDFMNetworkDataService provider) {
        // Retrieve the map of schedules for the given line
        Map<String, Map<String, List<StopScheduleInfo>>> scheduleMap = provider.getScheduleMap();

        // Fetch the stop schedule info for the given line and stop name
        Map<String, List<StopScheduleInfo>> stopScheduleInfoMap = scheduleMap.get(LineID);
        List<StopScheduleInfo> stopScheduleInfos = stopScheduleInfoMap != null ? stopScheduleInfoMap.get(StopName) : null;

        // Check if stop schedule info is found
        if (stopScheduleInfos == null) {
           // System.out.println("No schedule found for LineID: " + LineID + " and StopName: " + StopName);
            return "";
        }
        StringBuilder csvLine = new StringBuilder();
        for(StopScheduleInfo stopScheduleInfo : stopScheduleInfos) {
            // Extract the relevant data from the stop schedule
            List<Integer> bifurcation = stopScheduleInfo.getBifurcation();
            int interval = stopScheduleInfo.getInterval();
            String startHour = stopScheduleInfo.getStartHour();
            String endHour = stopScheduleInfo.getEndHour();

            // Convert start and end hours to integers for easier calculation
            int startTimeInMinutes = ScheduleFormat.convertToMinutes(startHour);
            int endTimeInMinutes = ScheduleFormat.convertToMinutes(endHour);

            // Generate CSV lines by adding interval to the time until reaching the end time
            int currentTimeInMinutes = startTimeInMinutes;
            while (currentTimeInMinutes <= endTimeInMinutes) {
                String currentTime = ScheduleFormat.convertToTimeFormat(currentTimeInMinutes);

                csvLine.append(LineID).append(",")
                        .append(bifurcation).append(",")
                        .append(StopName).append(",")
                        .append(currentTime).append(",");
                currentTimeInMinutes += interval;
            }
        }
        return csvLine.toString();

    }

    /**
     * Retourne les horaires les plus proches selon une référence.
     * @param provider Service de données réseau
     * @param referenceTime Heure de référence
     * @param bifurcations Liste des bifurcations
     * @param wantedStopName Arrêt souhaité
     * @return Liste des horaires les plus proches
     */
    public List<String> getClosestSchedules(IDFMNetworkDataService provider, String referenceTime, List<List<Integer>> bifurcations,String wantedStopName) {
        // Input validation
        if (provider == null || referenceTime == null || bifurcations == null) {
          //  System.out.println("Invalid input: provider, referenceTime, or bifurcations is null");
            return Collections.emptyList();
        }
        Map<String, Map<String, List<StopScheduleInfo>>> scheduleMap = provider.getScheduleMap();
        if (scheduleMap == null) {
           // System.out.println("Schedule map is null");
            return Collections.emptyList();
        }

        Map<String, List<StopScheduleInfo>> stopScheduleInfoMap = scheduleMap.get(LineID);
        if (stopScheduleInfoMap == null) {
           // System.out.println("No schedules found for LineID: " + LineID);
            return Collections.emptyList();
        }

        List<StopScheduleInfo> stopScheduleInfos = stopScheduleInfoMap.get(StopName);
        if (stopScheduleInfos == null) {
           // System.out.println("No schedules found for StopName: " + StopName);
            return Collections.emptyList();
        }

        // Generate a larger pool of schedules (up to 50 entries)
        List<ScheduleEntry> allSchedules = new ArrayList<>();
        Set<String> uniqueTimes = new HashSet<>(); // To track duplicates

        for (StopScheduleInfo stopScheduleInfo : stopScheduleInfos) {
            List<Integer> bifurcation = stopScheduleInfo.getBifurcation();
            // Use content equality check instead of contains()
            boolean bifurcationMatches = bifurcation != null && bifurcations.stream().anyMatch(b -> b.equals(bifurcation));

            if (bifurcationMatches) {
                int interval = stopScheduleInfo.getInterval();
                String startHour = stopScheduleInfo.getStartHour();
                String endHour = stopScheduleInfo.getEndHour();
                //calculate the added time and add it
                Integer addedTimeInSeconds = calculateTimeBetween(provider, StopName, wantedStopName, LineID, bifurcation);
                if (addedTimeInSeconds == null) {
                  //  System.out.println("Skipping entry because addedTimeInSeconds is null for bifurcation: " + bifurcation);
                    continue;  // Skip this schedule entry safely
                }
                int roundedUpMinutes = (int) Math.ceil(addedTimeInSeconds / 60.0);

                if (interval <= 0) {
                  //  System.out.println("Skipping entry due to invalid interval: " + interval);
                    continue;
                }

                try {
                    int startTimeInMinutes = ScheduleFormat.convertToMinutes(startHour) +roundedUpMinutes;
                    int endTimeInMinutes = ScheduleFormat.convertToMinutes(endHour)+roundedUpMinutes;
                    int referenceTimeInMinutes = ScheduleFormat.convertToMinutes(referenceTime);

                    int currentTimeInMinutes = startTimeInMinutes;
                    while (currentTimeInMinutes <= endTimeInMinutes && allSchedules.size() < 50) {
                        String timeString = ScheduleFormat.convertToTimeFormat(currentTimeInMinutes);

                        if (!uniqueTimes.contains(timeString) && currentTimeInMinutes>= referenceTimeInMinutes) {
                            int timeDifference = Math.abs(currentTimeInMinutes - referenceTimeInMinutes);
                            allSchedules.add(new ScheduleEntry(timeString, timeDifference));
                            uniqueTimes.add(timeString);
                        }

                        currentTimeInMinutes += interval;
                    }
                } catch (Exception e) {
                   // System.out.println("Error processing schedule info: " + e.getMessage());
                    continue;
                }
            }
        }

        if (allSchedules.isEmpty()) {
           // System.out.println("No schedules matched bifurcations or had valid intervals.");
            return Collections.emptyList();
        }

        // Sort by time difference
        allSchedules.sort(Comparator.comparingInt(entry -> entry.timeDifference));

        // Prepare final list ensuring no duplicates
        List<String> closestSchedules = new ArrayList<>();
        Set<String> addedTimes = new HashSet<>();
        int count = 0;
        int maxResults = 5;

        for (ScheduleEntry entry : allSchedules) {
            if (count >= maxResults) {
                break;
            }
            if (!addedTimes.contains(entry.time)) {
                closestSchedules.add(entry.time);
                addedTimes.add(entry.time);
                count++;
            }
        }
       // System.out.println("Returning " + closestSchedules.size() + " closest schedules.");
        return closestSchedules;
    }

    /**
     * Calcule le temps entre deux arrêts pour une bifurcation donnée.
     * @param provider Service de données réseau
     * @param startStop Arrêt de départ
     * @param endStop Arrêt d'arrivée
     * @param lineId Identifiant de la ligne
     * @param bifurcation Bifurcation
     * @return Temps total en secondes ou null
     */
    private Integer calculateTimeBetween(IDFMNetworkDataService provider , String startStop, String endStop , String lineId ,List<Integer> bifurcation) {
        //Map<String, List<String[]>> segmentsByLine = provider.getSegmentsByLine();
        //List<String[]> segments = segmentsByLine.get(lineId);
        Map<String, Graph<String, CustomWeightedEdge>> lineGraphs = provider.getLineGraphs();
        Graph<String, CustomWeightedEdge> lineGraphBif = lineGraphs.get(lineId);
        if (lineGraphBif == null) {
           // System.out.println("No line graph found for LineID: " + lineId);
            return null;
        }
        Graph<String, CustomWeightedEdge> lineGraphAll = provider.getLineGraphs().get(lineId);
        Set<String> visited = new HashSet<>();
        return  dfsTotalTime(lineGraphAll, startStop, endStop, visited, 0, bifurcation);

    }

    /**
     * Recherche récursive du temps total entre deux arrêts dans le graphe.
     * @param graph Graphe
     * @param current Arrêt courant
     * @param target Arrêt cible
     * @param visited Ensemble des arrêts déjà visités
     * @param currentTime Temps courant
     * @param bifurcation Bifurcation
     * @return Temps total ou null
     */
    private Integer dfsTotalTime(Graph<String, CustomWeightedEdge> graph, String current, String target, Set<String> visited, double currentTime,
                                 List<Integer> bifurcation) {
        // Base case: reached destination
        if (current.equals(target)) {
            return (int) currentTime;
        }

        visited.add(current);

        for (CustomWeightedEdge edge : graph.outgoingEdgesOf(current)) {
            String neighbor = Graphs.getOppositeVertex(graph, edge, current);
            double bif = edge.getBifurcationWeight();

            // Prepare a fresh bifurcation list for recursive call
            List<Integer> newBifurcation = new ArrayList<>(bifurcation);

            if (bif != 0) {
                if (!newBifurcation.isEmpty() && newBifurcation.get(0) == (int)bif) {
                    newBifurcation.remove(0);
                    double edgeTime = edge.getTimeWeight();
                    Integer result = dfsTotalTime(graph, neighbor, target, visited, currentTime + edgeTime, newBifurcation);
                    if (result != null) {
                        return result; // stop at first valid path
                    }
                }
                // bif != 0 and bif does not match bifurcation → skip
            } else {
                if (!visited.contains(neighbor)) {
                    double edgeTime = edge.getTimeWeight();
                    Integer result = dfsTotalTime(graph, neighbor, target, visited, currentTime + edgeTime, newBifurcation);
                    if (result != null) {
                        return result;
                    }
                }
            }
        }

        visited.remove(current);
        return null; // no path found from here
    }

}

