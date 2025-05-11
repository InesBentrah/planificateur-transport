package fr.u_paris.gla.project.idfm;

/**
 * Classe représentant une entrée d'horaire avec l'heure et la différence de temps.
 */
public class ScheduleEntry {
    /**
     * Heure de l'entrée.
     */
    String time;

    /**
     * Différence de temps (en minutes).
     */
    int timeDifference;

    /**
     * Constructeur de ScheduleEntry.
     * @param time Heure de l'entrée
     * @param timeDifference Différence de temps
     */
    ScheduleEntry(String time, int timeDifference) {
        this.time = time;
        this.timeDifference = timeDifference;
    }
}