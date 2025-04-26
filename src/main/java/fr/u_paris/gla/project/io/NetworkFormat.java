/**
 * 
 */
package fr.u_paris.gla.project.io;

import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.Temporal;
import java.util.Locale;

/**
 * Définition des formats de fichiers pour ce projet.
 * Cette classe utilitaire contient les constantes et méthodes nécessaires
 * pour le formatage et le parsing des données du réseau.
 */
public final class NetworkFormat {

    /** Nombre de colonnes dans le format réseau */
    public static final int NUMBER_COLUMNS = 11;
    /** Précision des coordonnées GPS (nombre de décimales) */
    public static final int GPS_PRECISION  = 18;
    /** Index de la ligne dans le format réseau */
    public static final int LINE_ID = 9;
    /** Type de ligne dans le format réseau */
    public static final int LINE_TYPE = 10;
    /** Index du nom de la ligne dans le format réseau */
    public static final int LINE_INDEX     = 0;
    /** Index du numéro de variante du segment dans le format réseau */
    public static final int VARIANT_INDEX  = 1;
    /** Index de la durée du trajet du segment dans le format réseau */
    public static final int DURATION_INDEX = 6;
    /** Index de la distance du segment dans le format réseau */
    public static final int DISTANCE_INDEX = 7;
    /** Index du nom de l'arrêt final du segment dans le format réseau */
    public static final int STOP_INDEX     = 4;
    /** Index du nom de l'arrêt de départ du segment dans le format réseau */
    public static final int START_INDEX    = 2;
    /** Index de la couleur de la ligne */
    public static final int COLOR_INDEX = 8;

    /** Formateur pour les durées au format HH:mm:ss */
    private static final DateTimeFormatter DURATION_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    /** Formateur pour les secondes des durées */
    private static final NumberFormat DURATION_SECONDS_FORMATTER = NumberFormat.getIntegerInstance(Locale.ENGLISH);
    
    static {
        DURATION_SECONDS_FORMATTER.setMinimumIntegerDigits(2);
    }
    private static final Temporal ZERO = LocalTime.parse("00:00:00");

    /** Constructeur caché pour classe utilitaire */
    private NetworkFormat() {
        // Classe utilitaire
    }

    /**
     * Analyse une chaîne de caractères représentant une durée et la convertit en Duration.
     * 
     * @param duration La durée au format chaîne de caractères à parser
     * @return La durée convertie en objet Duration
     */
    public static Duration parseDuration(String duration) {
        LocalTime time = LocalTime.parse("00:" + duration, DURATION_FORMATTER);
        return Duration.between(ZERO, time).abs();
    }

    /**
     * Formate une durée en chaîne de caractères.
     * 
     * @param duration La durée à formater
     * @return La durée formatée en chaîne de caractères
     */
    public static String formatDuration(Duration duration) {
        return Long.toString(duration.toMinutes()) + ":"
                + DURATION_SECONDS_FORMATTER.format(duration.toSecondsPart());
    }

    /**
     * Obtient un formateur pour les nombres dans une paire de coordonnées GPS.
     * 
     * @return Le formateur pour les nombres dans une paire de coordonnées GPS
     */
    public static NumberFormat getGPSFormatter() {
        NumberFormat instance = NumberFormat.getNumberInstance(Locale.ENGLISH);
        instance.setMaximumFractionDigits(GPS_PRECISION);
        return instance;
    }
}
