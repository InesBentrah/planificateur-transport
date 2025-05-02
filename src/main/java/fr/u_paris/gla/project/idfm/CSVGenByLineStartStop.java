package fr.u_paris.gla.project.idfm;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Collections;
import java.util.Map;
import java.util.List;

public class CSVGenByLineStartStop {
    private String LineID;
    private String StopName;

    // Constructor for the class
    public CSVGenByLineStartStop(String LineID, String stopName) {
        this.LineID = LineID;
        this.StopName = stopName;
    }

    // Method to create CSV lines for a given LineID and StopName
    public void createLinesForStartStops(IDFMNetworkDataService provider) {
        // Retrieve the map of schedules for the given line
        Map<String, Map<String, StopScheduleInfo>> scheduleMap = provider.getScheduleMap();

        // Fetch the stop schedule info for the given line and stop name
        Map<String, StopScheduleInfo> stopScheduleInfoMap = scheduleMap.get(LineID);
        StopScheduleInfo stopScheduleInfo = stopScheduleInfoMap != null ? stopScheduleInfoMap.get(StopName) : null;

        // Check if stop schedule info is found
        if (stopScheduleInfo == null) {
            System.out.println("No schedule found for LineID: " + LineID + " and StopName: " + StopName);
            return;
        }

        // Extract the relevant data from the stop schedule
        List<Integer> bifurcation = stopScheduleInfo.getBifurcation();
        int interval = stopScheduleInfo.getInterval();
        String startHour = stopScheduleInfo.getStartHour();
        String endHour = stopScheduleInfo.getEndHour();

        // Convert start and end hours to integers for easier calculation
        int startTimeInMinutes = convertToMinutes(startHour);
        int endTimeInMinutes = convertToMinutes(endHour);

        // Generate CSV lines by adding interval to the time until reaching the end time
        int currentTimeInMinutes = startTimeInMinutes;
        while (currentTimeInMinutes <= endTimeInMinutes) {
            String currentTime = convertToTimeFormat(currentTimeInMinutes);
            StringBuilder csvLine = new StringBuilder();
            csvLine.append(LineID).append(",")
                    .append(bifurcation).append(",")
                    .append(StopName).append(",")
                    .append(currentTime).append(",");


            writeToCSV(csvLine.toString());

            // Increment the time by the interval
            currentTimeInMinutes += interval;
        }
    }
    public List<String> getClosestSchedules(IDFMNetworkDataService provider, String referenceTime) {

        Map<String, Map<String, StopScheduleInfo>> scheduleMap = provider.getScheduleMap();


        Map<String, StopScheduleInfo> stopScheduleInfoMap = scheduleMap.get(LineID);
        StopScheduleInfo stopScheduleInfo = stopScheduleInfoMap != null ? stopScheduleInfoMap.get(StopName) : null;

        if (stopScheduleInfo == null) {
            System.out.println("No schedule found for LineID: " + LineID + " and StopName: " + StopName);
            return Collections.emptyList();
        }

        List<Integer> bifurcation = stopScheduleInfo.getBifurcation();
        int interval = stopScheduleInfo.getInterval();
        String startHour = stopScheduleInfo.getStartHour();
        String endHour = stopScheduleInfo.getEndHour();


        int startTimeInMinutes = convertToMinutes(startHour);
        int endTimeInMinutes = convertToMinutes(endHour);
        int referenceTimeInMinutes = convertToMinutes(referenceTime);

        // Generate all possible schedule times and calculate their distance to reference time
        List<ScheduleEntry> allSchedules = new ArrayList<>();
        int currentTimeInMinutes = startTimeInMinutes;

        while (currentTimeInMinutes <= endTimeInMinutes) {
            int timeDifference = Math.abs(currentTimeInMinutes - referenceTimeInMinutes);
            String timeString = convertToTimeFormat(currentTimeInMinutes);
            allSchedules.add(new ScheduleEntry(timeString, timeDifference));
            currentTimeInMinutes += interval;
        }


        allSchedules.sort(Comparator.comparingInt(entry -> entry.timeDifference));


        List<String> closestSchedules = new ArrayList<>();
        int count = Math.min(5, allSchedules.size());
        for (int i = 0; i < count; i++) {
            String time = allSchedules.get(i).time;
            String csvLine = LineID + "," + bifurcation + "," + StopName + "," + time + ",";
            closestSchedules.add(csvLine);
        }
        return closestSchedules;
    }

    // Helper method to convert time from "HH:mm" to minutes
    private int convertToMinutes(String time) {
        String[] timeParts = time.split(":");
        int hours = Integer.parseInt(timeParts[0]);
        int minutes = Integer.parseInt(timeParts[1]);
        return hours * 60 + minutes;
    }

    // Helper method to convert time from minutes to "HH:mm" format
    private String convertToTimeFormat(int timeInMinutes) {
        int hours = timeInMinutes / 60;
        int minutes = timeInMinutes % 60;
        return String.format("%02d:%02d", hours, minutes);
    }

    // Helper method to write the generated line to a CSV file
    private void writeToCSV(String csvLine) {
        // Specify the CSV file name (or path)
        String filePath = "schedule_output.csv";
        try (FileWriter writer = new FileWriter(filePath, true)) {
            writer.append(csvLine).append("\n");
            System.out.println("Line written to CSV: " + csvLine);
        } catch (IOException e) {
            System.out.println("Error writing to CSV file: " + e.getMessage());
        }
    }
}

