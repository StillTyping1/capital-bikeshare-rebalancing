import java.time.LocalDateTime;

/** One Capital Bikeshare trip (one row of the trip CSV). */
public class BikeTrip {
    private long tripId;            // made by our program (1, 2, 3, ...)
    private int durationSecs;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String startStationId;
    private String startStationName;
    private String endStationId;
    private String endStationName;
    private String bikeId;          // the 2026 files do not have a bike number, so we use "N/A"
    private String member;          // "member" or "casual"

    public BikeTrip(long tripId, int durationSecs, LocalDateTime startTime, LocalDateTime endTime,
                    String startStationId, String startStationName,
                    String endStationId, String endStationName,
                    String bikeId, String member) {
        this.tripId = tripId;
        this.durationSecs = durationSecs;
        this.startTime = startTime;
        this.endTime = endTime;
        this.startStationId = startStationId;
        this.startStationName = startStationName;
        this.endStationId = endStationId;
        this.endStationName = endStationName;
        this.bikeId = bikeId;
        this.member = member;
    }

    public long getTripId() { return tripId; }
    public int getDurationSecs() { return durationSecs; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getStartStationId() { return startStationId; }
    public String getStartStationName() { return startStationName; }
    public String getEndStationId() { return endStationId; }
    public String getEndStationName() { return endStationName; }
    public String getBikeId() { return bikeId; }
    public String getMember() { return member; }

    @Override
    public String toString() {
        return "Trip #" + tripId + " | " + startStationName + " -> " + endStationName
                + " | " + durationSecs + " sec | " + member;
    }
}
