import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * Reads a Capital Bikeshare trip CSV (2020 and later format) and creates
 * BikeTrip objects and Station objects.
 *
 * Rows that cannot be used are skipped and counted:
 *   - missing start or end station ID
 *   - invalid number or date
 *   - wrong number of columns
 *
 * Note: the trip file does not have dock counts, so totalDocks and
 * availableBikes are simulated with a fixed random seed. totalTrips is real.
 */
public class CsvLoader {
    // Column positions in the Capital Bikeshare file
    private static final int STARTED_AT = 2;
    private static final int ENDED_AT = 3;
    private static final int START_NAME = 4;
    private static final int START_ID = 5;
    private static final int END_NAME = 6;
    private static final int END_ID = 7;
    private static final int START_LAT = 8;
    private static final int START_LNG = 9;
    private static final int END_LAT = 10;
    private static final int END_LNG = 11;
    private static final int MEMBER = 12;
    private static final int COLUMN_COUNT = 13;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public DynamicArrayList<BikeTrip> trips = new DynamicArrayList<>();
    public DynamicArrayList<Station> stations = new DynamicArrayList<>();
    public StationHashTable stationTable = new StationHashTable(64);

    public int rowsRead = 0;
    public int missingStationId = 0;
    public int invalidNumberOrDate = 0;
    public int badFormat = 0;

    private Random random = new Random(214);

    /** Loads up to maxTrips valid trips. Throws FileNotFoundException if the file is missing. */
    public void load(String fileName, int maxTrips) throws IOException {
        File file = new File(fileName);
        if (!file.exists()) {
            throw new FileNotFoundException("File not found: " + fileName);
        }

        // try-with-resources closes the file for us, even if something goes wrong
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String header = reader.readLine();
            if (header == null || !header.contains("started_at")) {
                throw new IOException("This is not a Capital Bikeshare trip file: " + fileName);
            }
            readRows(reader, maxTrips);
        }
    }

    /** Reads each row after the header and keeps the valid ones. */
    private void readRows(BufferedReader reader, int maxTrips) throws IOException {

        long nextTripId = 1;
        String line;
        while ((line = reader.readLine()) != null && trips.size() < maxTrips) {
            rowsRead++;
            String[] f = line.split(",", -1);
            if (f.length != COLUMN_COUNT) {
                badFormat++;
                continue;
            }
            for (int i = 0; i < f.length; i++) {
                f[i] = f[i].replace("\"", "").trim();
            }

            if (f[START_ID].isEmpty() || f[END_ID].isEmpty()) {
                missingStationId++;
                continue;
            }

            try {
                // dates look like 2026-10-20 17:32:41.396, so keep only the first 19 characters
                LocalDateTime start = LocalDateTime.parse(f[STARTED_AT].substring(0, 19), DATE_FORMAT);
                LocalDateTime end = LocalDateTime.parse(f[ENDED_AT].substring(0, 19), DATE_FORMAT);
                int duration = (int) Duration.between(start, end).getSeconds();
                double startLat = Double.parseDouble(f[START_LAT]);
                double startLng = Double.parseDouble(f[START_LNG]);
                double endLat = Double.parseDouble(f[END_LAT]);
                double endLng = Double.parseDouble(f[END_LNG]);
                if (duration < 0) {
                    invalidNumberOrDate++;
                    continue;
                }

                BikeTrip trip = new BikeTrip(nextTripId, duration, start, end,
                        f[START_ID], f[START_NAME], f[END_ID], f[END_NAME], "N/A", f[MEMBER]);
                trips.insert(trip);
                nextTripId++;

                addTripToStation(f[START_ID], f[START_NAME], startLat, startLng);
                addTripToStation(f[END_ID], f[END_NAME], endLat, endLng);
            } catch (Exception e) {
                // NumberFormatException, DateTimeParseException, or a date that is too short
                invalidNumberOrDate++;
            }
        }
    }

    /** Finds the station in the hash table, or creates it the first time we see it. */
    private void addTripToStation(String id, String name, double lat, double lng) {
        Station station = stationTable.search(id);
        if (station == null) {
            int totalDocks = 11 + random.nextInt(25);          // simulated: 11 to 35 docks
            int bikes = random.nextInt(totalDocks + 1);         // simulated
            station = new Station(id, name, lat, lng, totalDocks, bikes, totalDocks - bikes, 0);
            stationTable.insert(station);
            stations.insert(station);
        }
        station.setTotalTrips(station.getTotalTrips() + 1);    // real trip count
    }

    public int totalSkipped() {
        return missingStationId + invalidNumberOrDate + badFormat;
    }
}
