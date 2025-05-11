package fr.u_paris.gla.project.io;

import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.List;

/**
 * Classe utilitaire pour le format des horaires.
 * Cette classe contient les constantes et méthodes nécessaires
 * pour le traitement des données d'horaires.
 */
public final class ScheduleFormat {
    /** Index du nom de la ligne dans le format horaire */
    public static final int LINE_INDEX          = 0;
    /** Index de la séquence de trajet dans le format horaire */
    public static final int TRIP_SEQUENCE_INDEX = 1;
    /** Index du terminus dans le format horaire */
    public static final int TERMINUS_INDEX      = 2;
    /** Index de l'heure dans le format horaire */
    public static final int TIME_INDEX          = 3;

    /** Constructeur privé pour classe utilitaire */
    private ScheduleFormat() {
        // Classe utilitaire
    }

    /**
     * Lit une séquence de trajet à partir de sa représentation en chaîne de caractères.
     * La chaîne doit être au format "[n1,n2,...]" où n1, n2, etc. sont des entiers.
     * 
     * @param representation La représentation de la séquence (ex: "[2,1,3]")
     * @return La liste des identifiants de branchement
     * @throws IllegalArgumentException si le format de la chaîne est invalide
     */
    public static List<Integer> getTripSequence(String representation) {
        String trimed = representation.trim();

        // Vérifier si la chaîne commence par '[' et se termine par ']'
        if (!trimed.startsWith("[") || !trimed.endsWith("]")) {
            throw new IllegalArgumentException("La chaîne doit commencer par '[' et se terminer par ']'");
        }

        // Supprimer les crochets
        String cleaned = trimed.substring(1, trimed.length() - 1).trim();
            
        // Si la chaîne est vide, retourner une liste vide
        if (cleaned.isEmpty()) {
            return List.of();
        }
        
        return Arrays.stream(cleaned.split(","))
            .map(String::trim)
            .map(Integer::parseInt)
            .toList();
    }
    
    /**
     * Obtient un formateur pour les heures au format HH:mm.
     * 
     * @return Le formateur d'heure configuré en mode LENIENT
     */
    public static DateTimeFormatter getTimeFormatter() {
        /*
         * Le mode LENIENT permet de parser des heures avec des valeurs en dehors des limites
         * (par exemple 25:00 pour 1h du matin le lendemain).
         */
        return DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.LENIENT);
    }

    /**
     * Convertit un temps au format "mm:ss" en secondes.
     * @param time Temps au format "mm:ss"
     * @return Nombre total de secondes
     */
    public static int convertToMinutes(String time) {
        String[] timeParts = time.split(":");
        int hours = Integer.parseInt(timeParts[0]);
        int minutes = Integer.parseInt(timeParts[1]);
        return hours * 60 + minutes;
    }

    /**
     * Convertit un temps en minutes au format "HH:mm".
     * @param timeInMinutes Temps en minutes
     * @return Heure au format "HH:mm"
     */
    public static String convertToTimeFormat(int timeInMinutes) {
        int hours = timeInMinutes / 60;
        int minutes = timeInMinutes % 60;
        return String.format("%02d:%02d", hours, minutes);
    }

    /**
     * Convertit un temps au format "mm:ss" en secondes.
     * @param time Temps au format "mm:ss"
     * @return Nombre total de secondes
     */
    public static int convertToSeconds(String time) {
        String[] timeParts = time.split(":");
        int minutes = Integer.parseInt(timeParts[0]);
        int seconds = Integer.parseInt(timeParts[1]);
        return minutes * 60 + seconds;
    }
}
