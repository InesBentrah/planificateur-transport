package fr.u_paris.gla.project.idfm;

public record StopLatitudeLongitude(String name , String latitudeAndLongitude) {
    public String getLatitude() {
        return latitudeAndLongitude.split(",")[0];
    }

    public String getLongitude() {
        return latitudeAndLongitude.split(",")[1];
    }
    public String getName() {
        return name;
    }
}
