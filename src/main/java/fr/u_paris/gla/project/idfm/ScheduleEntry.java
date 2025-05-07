package fr.u_paris.gla.project.idfm;

public class ScheduleEntry {
    String time;
    int timeDifference;

    ScheduleEntry(String time, int timeDifference) {
        this.time = time;
        this.timeDifference = timeDifference;
    }
}