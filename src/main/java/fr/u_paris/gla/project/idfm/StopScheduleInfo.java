package fr.u_paris.gla.project.idfm;

import java.util.List;

public class StopScheduleInfo {
    private final List<Integer> bifurcation;
    private final int interval;
    private final String startHour;
    private final String endHour;

    public StopScheduleInfo(List<Integer> bifurcation, int interval, String startHour, String endHour) {
        this.bifurcation = bifurcation;
        this.interval = interval;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public List<Integer> getBifurcation() {
        return bifurcation;
    }

    public int getInterval() {
        return interval;
    }

    public String getStartHour() {
        return startHour;
    }

    public String getEndHour() {
        return endHour;
    }
}
