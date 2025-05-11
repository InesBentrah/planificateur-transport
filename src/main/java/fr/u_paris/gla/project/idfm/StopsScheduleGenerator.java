package fr.u_paris.gla.project.idfm;

import java.time.LocalTime;
import java.util.*;

import fr.u_paris.gla.project.io.ScheduleFormat;
import lombok.Getter;

/**
 * Classe utilitaire pour générer les horaires des arrêts du réseau.
 */
public class StopsScheduleGenerator {

    /** Temps de base pour le métro (en minutes).*/
    private static final int SUBWAY_TIME = 5;

    /** Temps de base pour le tram (en minutes).*/
    private static final int TRAM_TIME = 7;

    /** Temps de base pour le bus (en minutes).*/
    private static final int BUS_TIME = 12;

    /** Temps de base pour le train (en minutes).*/
    private static final int RAIL_TIME = 10;

    /** Temps de base pour le bus de nuit (en minutes).*/
    private static final int BUS_NIGHT_TIME = 20;

    /** Map des départs de ligne.*/
    private final Map<String, List<LineStartStop>> startStops;

    /** Map des horaires générés pour chaque arrêt et ligne.*/
    @Getter private final Map<String, Map<String, List<StopScheduleInfo>>> scheduleMap = new HashMap<>();

    /**
     * Constructeur de StopsScheduleGenerator.
     * @param provider Service de données réseau
     */
    public StopsScheduleGenerator(IDFMNetworkDataService provider) {
        this.startStops = provider.getStartStops();
    }

    private static final Map<String, LocalTime> START_HOURS = new HashMap<>() {{
        put("subway", LocalTime.of(5, 30));
        put("tram", LocalTime.of(5, 0));
        put("bus", LocalTime.of(5, 0));
        put("rail", LocalTime.of(5, 0));
        put("bus_night", LocalTime.of(0, 30));
        put("funicular", LocalTime.of(9, 0));
    }};

    private static final Map<String, LocalTime> END_HOURS = new HashMap<>() {{
        put("subway", LocalTime.of(23, 30));
        put("tram", LocalTime.of(23, 30));
        put("bus", LocalTime.of(23, 0));
        put("rail", LocalTime.of(23, 30));
        put("bus_night", LocalTime.of(5, 30));
        put("funicular", LocalTime.of(20, 0));
    }};

    /**
     * Crée les horaires pour tous les arrêts et lignes.
     * @return Liste des lignes horaires générées
     */
    public List<String[]> createStopScheduleLines() {
        List<String[]> lines = new ArrayList<>();

        for (Map.Entry<String, List<LineStartStop>> entry : startStops.entrySet()) {
            List<LineStartStop> lineStartStops = entry.getValue();

            for (LineStartStop startStop : lineStartStops) {
                Set<List<Integer>> bifurcations = startStop.getBifurcations();
                String type = startStop.getType().toLowerCase();
                int adjustedTime = getAdjustedInterval(bifurcations.size(), type);

                LocalTime startHour = START_HOURS.getOrDefault(type, LocalTime.of(6, 0));
                LocalTime endHour = END_HOURS.getOrDefault(type, LocalTime.of(23, 0));
                String endHourFormatted = endHour.format(ScheduleFormat.getTimeFormatter());

                LocalTime currentStart = startHour;
                List<StopScheduleInfo> scheduleInfos = new ArrayList<>();

                for (List<Integer> bifurcation : bifurcations) {
                    String currentStartFormatted = currentStart.format(ScheduleFormat.getTimeFormatter());

                    lines.add(new String[]{
                            startStop.getLineName(),
                            bifurcation.toString(),
                            startStop.getStartStopName(),
                            String.valueOf(adjustedTime*bifurcations.size()),
                            currentStartFormatted,
                            endHourFormatted
                    });
                    scheduleInfos.add(new StopScheduleInfo(
                            bifurcation,
                            adjustedTime*bifurcations.size(),
                            currentStartFormatted,
                            endHourFormatted
                    ));


                    currentStart = currentStart.plusMinutes(adjustedTime);
                }
                scheduleMap
                        .computeIfAbsent(startStop.getLineId(), k -> new HashMap<>())
                        .put(startStop.getStartStopName(), scheduleInfos);
            }
        }

        return lines;
    }

    /**
     * Calcule l'intervalle ajusté selon le type de transport et le nombre de bifurcations.
     * @param bifurcationsCount Nombre de bifurcations
     * @param type Type de transport
     * @return Intervalle ajusté en minutes
     */
    private int getAdjustedInterval(int bifurcationsCount, String type) {
        int baseTime = switch (type.toLowerCase()) {
            case "subway" -> SUBWAY_TIME;
            case "tram" -> TRAM_TIME;
            case "bus" -> BUS_TIME;
            case "rail" -> RAIL_TIME;
            case "bus_night" -> BUS_NIGHT_TIME;
            case "funicular" -> 10;
            default -> throw new IllegalArgumentException("Unknown transport type: " + type);
        };

        double adjusted = (double) baseTime / bifurcationsCount;
        return Math.max((int) Math.floor(adjusted), 1);
    }
}