package fr.u_paris.gla.project.idfm;

import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import fr.u_paris.gla.project.io.NetworkFormat;
import fr.u_paris.gla.project.utils.GPS;

/**
 * Fournisseur de flux de données CSV pour le réseau de transport.
 * Cette classe transforme les traces GPS en segments de lignes de transport
 * au format CSV. Elle gère la conversion des coordonnées et le calcul des durées
 * de trajet entre les arrêts.
 */
public final class CSVStreamProvider {
    /** Formateur pour les coordonnées GPS */
    private static final NumberFormat GPS_FORMATTER = NetworkFormat.getGPSFormatter();
    /** Formateur pour les minutes et secondes */
    private static final NumberFormat MINUTES_SECOND_FORMATTER = NumberFormat.getInstance(Locale.ENGLISH);

    static {
        MINUTES_SECOND_FORMATTER.setMinimumIntegerDigits(2);
    }

    /** Nombre de secondes dans une minute */
    private static final int SECONDS_IN_MINUTES = 60;
    /** Nombre de secondes dans une heure */
    private static final long SECONDS_IN_HOURS = 3_600;

    // Valeurs provisoires
    /** Vitesse maximale en km/h */
    private static final double MAX_SPEED = 50;
    /** Distance pour atteindre la vitesse maximale en km */
    private static final double TWO_ACCELERATION_DISTANCE = 0.2;

    /** Ligne courante en cours de traitement */
    private String[] line = new String[NetworkFormat.NUMBER_COLUMNS];

    /** Itérateur sur les traces GPS */
    private Iterator<TraceEntry>      currentTrace;
    /** Itérateur sur les chemins possibles */
    private Iterator<Path> currentPath         = Collections.emptyIterator();
    /** Itérateur sur les arrêts de départ des segments */
    private Iterator<StopEntry>       currentSegmentStart = Collections.emptyIterator();
    /** Itérateur sur les arrêts d'arrivée des segments */
    private Iterator<StopEntry>       currentSegmentEnd   = Collections.emptyIterator();
    /** Carte des segments par arrêt de départ */
    Map<StopEntry, Set<StopEntry>>    lineSegments        = new HashMap<>();

    private Set<String> processedStops = new HashSet<>();

    /** Arrêt de départ du segment courant */
    private StopEntry start = null;
    /** Arrêt d'arrivée du segment courant */
    private StopEntry end = null;

    /** Indique si un prochain élément est disponible */
    private boolean hasNext = false;
    /** Indique si on est en train de lire le prochain élément */
    private boolean onNext = false;

    /**
     * Crée un nouveau fournisseur de flux CSV.
     *
     * @param traces L'itérateur sur les traces GPS à traiter
     */
    public CSVStreamProvider(Iterator<TraceEntry> traces) {
        this.currentTrace = traces;
    }

    /**
     * Vérifie si un prochain élément est disponible dans le flux.
     * Cette méthode utilise un mécanisme de mise en cache pour éviter
     * les calculs redondants.
     *
     * @return true si un prochain élément est disponible, false sinon
     */
    public boolean hasNext() {
        if (!this.onNext) {
            skipToNext();
        }
        return this.hasNext;
    }

    /**
     * Avance au prochain élément disponible dans le flux.
     * Met à jour les indicateurs internes d'état.
     */
    private void skipToNext() {
        if (this.onNext) {
            return;
        }
        while (!this.onNext) {
            if (!this.currentSegmentEnd.hasNext()) {
                skipToNextCandidatePath();
            }
            if (this.onNext) {
                return;
            }
            skipToNextNewSegment();
        }
    }

    /**
     * Passe au prochain segment non encore traité.
     * Met à jour les arrêts de départ et d'arrivée.
     */

    private void skipToNextNewSegment() {
        do {
            this.start = this.currentSegmentStart.next();
            this.lineSegments.putIfAbsent(this.start, new HashSet<>());
            this.end = this.currentSegmentEnd.next();

            // Always track stops for graph construction
            processedStops.add(this.start.lname);
            processedStops.add(this.end.lname);
        } while (this.lineSegments.get(this.start).contains(this.end)
                && this.currentSegmentEnd.hasNext());

        // Only process new segments OR if it's the last segment of the last path
        boolean isLastSegment = !this.currentSegmentEnd.hasNext()
                && !this.currentPath.hasNext()
                && !this.currentTrace.hasNext();

        if (!this.lineSegments.get(this.start).contains(this.end) || isLastSegment) {
            this.lineSegments.get(this.start).add(this.end);
            this.onNext = true;
            this.hasNext = true;
        } else {
            this.onNext = false;
            this.hasNext = this.currentSegmentEnd.hasNext()
                    || this.currentPath.hasNext()
                    || this.currentTrace.hasNext();
        }
    }

    /**
     * Avance à la prochaine liste d'arrêts contenant au moins deux éléments.
     * Met à jour les itérateurs de segments.
     */
    private void skipToNextCandidatePath() {
        currentSegmentStart = null;
        do {
            while (!this.currentPath.hasNext()) {
                if (!this.currentTrace.hasNext()) {
                    this.hasNext = false;
                    this.onNext = true;
                    return;
                }
                TraceEntry trace = this.currentTrace.next(); // start
                this.currentPath = trace.getPaths().iterator();
                this.line[NetworkFormat.LINE_INDEX] = trace.lname;
                this.line[NetworkFormat.LINE_ID] = trace.id;
                this.line[NetworkFormat.LINE_TYPE] = trace.getType();
                this.line[NetworkFormat.COLOR_INDEX] = trace.color;

                this.lineSegments.clear();
            }
            // start or move to the next path
            Path path = this.currentPath.next();
            this.currentSegmentEnd = path.iterator();
            // condition to insure currentSegmentEnd is not empty
            if (this.currentSegmentEnd.hasNext()) {
                this.currentSegmentEnd.next();
                this.currentSegmentStart = path.iterator();
            }
        } while (currentSegmentStart == null);
    }

    /**
     * Récupère le prochain élément du flux.
     * Génère un tableau contenant les informations du segment suivant au format CSV.
     *
     * @return un tableau de chaînes représentant le segment suivant
     */
    public String[] next() {
        if (!this.onNext) {
            skipToNext();
        }
        this.onNext = false;

        fillStation(this.start, this.line, NetworkFormat.START_INDEX);
        fillStation(this.end, this.line, NetworkFormat.STOP_INDEX);
        double distance = GPS.distance(this.start.latitude, this.start.longitude,
                this.end.latitude, this.end.longitude);
        this.line[NetworkFormat.DISTANCE_INDEX] = NumberFormat.getInstance(Locale.ENGLISH)
                .format(distance);
        this.line[NetworkFormat.DURATION_INDEX] = formatTime(
                (long) Math.ceil(distanceToTime(distance) * SECONDS_IN_HOURS));
        this.line[NetworkFormat.VARIANT_INDEX] = Integer
                .toString(this.lineSegments.get(this.start).size() - 1);

//        if(this.lineSegments.get(this.start).iterator().hasNext() && this.line[NetworkFormat.LINE_INDEX].equals("7") && this.line[NetworkFormat.START_INDEX].equals("Jussieu")) {
//            System.out.println(lineSegments.get(this.start).iterator().next() );
//        }

        return Arrays.copyOf(this.line, this.line.length);
    }

    /**
     * Remplit les informations d'un arrêt dans la ligne CSV.
     *
     * @param stop l'arrêt à formatter
     * @param nextLine le tableau de sortie à remplir
     * @param index l'index de base où écrire les informations
     */
    private static void fillStation(StopEntry stop, String[] nextLine, int index) {
        nextLine[index] = stop.lname;
        nextLine[index + 1] = MessageFormat.format("{0}, {1}", //$NON-NLS-1$
                GPS_FORMATTER.format(stop.latitude),
                GPS_FORMATTER.format(stop.longitude));

    }

    /**
     * Formate une durée en secondes au format "mm:ss".
     *
     * @param time le temps en secondes à formater
     * @return la chaîne formatée au format "mm:ss"
     */
    private static String formatTime(long time) {
        return MessageFormat.format("{0}:{1}", //$NON-NLS-1$
                MINUTES_SECOND_FORMATTER.format(time / SECONDS_IN_MINUTES), MINUTES_SECOND_FORMATTER.format(time % SECONDS_IN_MINUTES));
    }

    //ancienne version du prof
  //  private static double distanceToTime(double distance) {
  //      return Math.max(0, distance - TWO_ACCELERATION_DISTANCE) / MAX_SPEED
  //              + Math.pow(Math.min(distance, TWO_ACCELERATION_DISTANCE) / MAX_SPEED, 2);//0.2 , 5
 //   }


    /**
     * Calcule le temps nécessaire pour parcourir une distance donnée.
     * <p>
     * Utilise un modèle avec accélération et décélération linéaires
     * et vitesse constante entre les deux.
     *
     * @param distanceKm la distance à parcourir en kilomètres
     * @return la durée du trajet en heures
     */
    private static double distanceToTime(double distanceKm) {
        final double accel = 1.5;  // m/s²
        final double decel = 2.0;  // m/s²
        final double maxSpeedKmh = 50;
        final double maxSpeedMps = maxSpeedKmh * 1000.0 / 3600.0;
        final double distanceM = distanceKm * 1000.0;

        double t1 = maxSpeedMps / accel;
        double d1 = 0.5 * accel * t1 * t1;

        double t2 = maxSpeedMps / decel;
        double d2 = 0.5 * decel * t2 * t2;

        if (distanceM <= d1 + d2) {
            double tAcc = Math.sqrt((2 * distanceM * decel) / (accel * (accel + decel)));
            double tDec = (accel / decel) * tAcc;
            return (tAcc + tDec) / 3600.0;
        } else {
            double cruiseDist = distanceM - d1 - d2;
            double cruiseTime = cruiseDist / maxSpeedMps;
            return (t1 + cruiseTime + t2) / 3600.0;
        }
    }



    public static void main (String[] arg){

        System.out.println(distanceToTime(2.972)*SECONDS_IN_HOURS/60);
        System.out.println(distanceToTime(0.256)*SECONDS_IN_HOURS);

    }

}
