package fr.u_paris.gla.project.idfm;

import java.util.List;

import lombok.Getter;

/**
 * Classe représentant les informations d'horaire pour un arrêt.
 */
@Getter
public class StopScheduleInfo {
    /**
     * Liste des bifurcations associées.
     */
    private final List<Integer> bifurcation;

    /**
     * Intervalle entre les horaires (en minutes).
     */
    private final int interval;

    /**
     * Heure de début.
     */
    private final String startHour;

    /**
     * Heure de fin.
     */
    private final String endHour;

    /**
     * Constructeur de StopScheduleInfo.
     * @param bifurcation Liste des bifurcations
     * @param interval Intervalle entre les horaires
     * @param startHour Heure de début
     * @param endHour Heure de fin
     */
    public StopScheduleInfo(List<Integer> bifurcation, int interval, String startHour, String endHour) {
        this.bifurcation = bifurcation;
        this.interval = interval;
        this.startHour = startHour;
        this.endHour = endHour;
    }
}
