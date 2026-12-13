/**
 * One Capital Bikeshare station.
 */
public class Station {
    private String stationId;
    private String stationName;
    private double latitude;
    private double longitude;
    private int totalDocks;
    private int availableBikes;
    private int availableDocks;
    private int totalTrips;

    public Station(String stationId, String stationName, double latitude, double longitude,
                   int totalDocks, int availableBikes, int availableDocks, int totalTrips) {
        this.stationId = stationId;
        this.stationName = stationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.totalDocks = totalDocks;
        this.availableBikes = availableBikes;
        this.availableDocks = availableDocks;
        this.totalTrips = totalTrips;
    }

    /**
     * Priority score: up to 60 points for how empty the station is,
     * plus up to 40 points for how busy it is (1 point per 100 trips).
     */
    public double calculateRedistributionPriority() {
        double emptinessRatio = totalDocks > 0 ? (double) availableDocks / totalDocks : 0.0;
        double shortageScore = emptinessRatio * 60.0;
        double demandScore = Math.min(40.0, totalTrips / 100.0);
        return shortageScore + demandScore;
    }

    public String getStationId() { return stationId; }
    public String getStationName() { return stationName; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getTotalDocks() { return totalDocks; }
    public int getAvailableBikes() { return availableBikes; }
    public void setAvailableBikes(int availableBikes) { this.availableBikes = availableBikes; }
    public int getAvailableDocks() { return availableDocks; }
    public void setAvailableDocks(int availableDocks) { this.availableDocks = availableDocks; }
    public int getTotalTrips() { return totalTrips; }
    public void setTotalTrips(int totalTrips) { this.totalTrips = totalTrips; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Bikes: %d/%d | Trips: %d | Priority: %.2f",
                stationId, stationName, availableBikes, totalDocks, totalTrips,
                calculateRedistributionPriority());
    }
}
