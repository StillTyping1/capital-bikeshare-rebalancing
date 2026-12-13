import java.io.IOException;
import java.util.Random;

/**
 * Demo for Project Part 2.
 * 1. Load the CSV (and show the error handling)
 * 2. Insert, search, delete and traverse in all four structures
 * 3. Compare FIFO dispatch with our priority queue dispatch
 *
 * Run: java Main 202610-capitalbikeshare-tripdata.csv
 */
public class Main {
    public static void main(String[] args) {
        String fileName = args.length > 0 ? args[0] : "202610-capitalbikeshare-tripdata.csv";

        // ---------- 1. Load ----------
        System.out.println("===== 1. LOADING THE CSV =====");
        try {
            new CsvLoader().load("wrong_file_name.csv", 10);
        } catch (IOException e) {
            System.out.println("Missing file test -> " + e.getMessage());
        }

        CsvLoader loader = new CsvLoader();
        try {
            loader.load(fileName, 10000);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        System.out.println("Rows read: " + loader.rowsRead);
        System.out.println("Trips loaded: " + loader.trips.size() + ", stations: " + loader.stations.size());
        System.out.println("Skipped: " + loader.missingStationId + " missing station ID, "
                + loader.invalidNumberOrDate + " invalid number/date, " + loader.badFormat + " bad format");
        if (loader.trips.size() == 0) return;

        long firstId = loader.trips.get(0).getTripId();
        long middleId = loader.trips.get(loader.trips.size() / 2).getTripId();
        long fakeId = 999999;

        // ---------- 2a. Dynamic array ----------
        System.out.println("\n===== 2a. DYNAMIC ARRAY =====");
        DynamicArrayList<BikeTrip> array = new DynamicArrayList<>();
        for (int i = 0; i < loader.trips.size(); i++) array.insert(loader.trips.get(i));
        System.out.println("Inserted " + array.size() + " trips. First 3:");
        for (int i = 0; i < 3 && i < array.size(); i++) System.out.println("  " + array.get(i));
        System.out.println("Search " + middleId + ": " + show(array.search(t -> t.getTripId() == middleId)));
        System.out.println("Search " + fakeId + ": " + show(array.search(t -> t.getTripId() == fakeId)));
        System.out.println("Delete " + firstId + ": " + array.delete(t -> t.getTripId() == firstId)
                + ", size now " + array.size());

        // ---------- 2b. Linked list ----------
        System.out.println("\n===== 2b. LINKED LIST =====");
        CustomLinkedList<BikeTrip> list = new CustomLinkedList<>();
        for (int i = 0; i < loader.trips.size(); i++) list.insert(loader.trips.get(i));
        System.out.println("Inserted " + list.size() + " trips");
        System.out.println("Search " + middleId + ": " + show(list.search(t -> t.getTripId() == middleId)));
        System.out.println("Delete " + middleId + ": " + list.delete(t -> t.getTripId() == middleId)
                + ", size now " + list.size());
        System.out.println("Delete " + fakeId + ": " + list.delete(t -> t.getTripId() == fakeId) + " (not found)");
        int[] members = {0};
        list.traverse(t -> { if (t.getMember().equals("member")) members[0]++; });
        System.out.println("Traverse: " + members[0] + " of " + list.size() + " trips were by members");

        // ---------- 2c. Hash tables ----------
        System.out.println("\n===== 2c. HASH TABLES =====");
        TripHashTable tripTable = new TripHashTable(16);
        for (int i = 0; i < loader.trips.size(); i++) tripTable.insert(loader.trips.get(i));
        System.out.println("Trip table size: " + tripTable.getSize());
        System.out.println("Search " + middleId + ": " + show(tripTable.search(middleId)));
        System.out.println("Delete " + middleId + ": " + tripTable.delete(middleId)
                + ", search again: " + show(tripTable.search(middleId)));
        Station station = loader.stations.get(0);
        System.out.println("Station table search " + station.getStationId() + ": "
                + show(loader.stationTable.search(station.getStationId())));
        System.out.println("Station table search \"\": " + show(loader.stationTable.search("")));

        // ---------- 2d. Priority queue ----------
        System.out.println("\n===== 2d. PRIORITY QUEUE (MAX-HEAP) =====");
        StationPriorityQueue heap = new StationPriorityQueue(16);
        for (int i = 0; i < loader.stations.size(); i++) heap.insert(loader.stations.get(i));
        System.out.println("Inserted " + heap.getSize() + " stations");
        System.out.println("Highest priority (peek): " + heap.peek());
        System.out.println("Search " + station.getStationId() + ": " + show(heap.search(station.getStationId())));
        System.out.println("Delete " + station.getStationId() + ": " + heap.delete(station.getStationId())
                + ", size now " + heap.getSize());
        System.out.println("Next 5 stations to service:");
        for (int i = 1; i <= 5 && !heap.isEmpty(); i++) System.out.println("  " + i + ". " + heap.extractMax());

        // ---------- 3. FIFO vs priority queue ----------
        compareDispatch(loader);
    }

    /**
     * Every station sends one request in a random order.
     * FIFO serves them in that order. The priority queue serves the highest score first.
     * We check where the 10% most urgent stations end up in each order.
     */
    static void compareDispatch(CsvLoader loader) {
        System.out.println("\n===== 3. FIFO vs PRIORITY QUEUE =====");
        int n = loader.stations.size();
        if (n < 2) {
            System.out.println("Not enough stations to compare.");
            return;
        }
        if (n < 10) {
            System.out.println("Not enough stations to compare (need at least 10).");
            return;
        }

        // shuffle the stations to make a random arrival order
        Station[] arrivals = new Station[n];
        for (int i = 0; i < n; i++) arrivals[i] = loader.stations.get(i);
        Random random = new Random(7);
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Station temp = arrivals[i];
            arrivals[i] = arrivals[j];
            arrivals[j] = temp;
        }

        // the score of the station ranked at the 10% mark is our "urgent" cutoff
        int urgentCount = Math.max(1, n / 10);
        StationPriorityQueue ranking = new StationPriorityQueue(n);
        for (Station s : arrivals) ranking.insert(s);
        double cutoff = 0;
        for (int i = 0; i < urgentCount; i++) cutoff = ranking.extractMax().calculateRedistributionPriority();

        StationFifoQueue fifo = new StationFifoQueue();
        StationPriorityQueue pq = new StationPriorityQueue(n);
        for (Station s : arrivals) {
            fifo.enqueue(s);
            pq.insert(s);
        }

        // go through both queues and record where the urgent stations get served
        int fifoEarly = 0, pqEarly = 0;
        long fifoPositions = 0, pqPositions = 0;
        int fifoUrgent = 0, pqUrgent = 0;
        for (int position = 1; position <= n; position++) {
            Station a = fifo.dequeue();
            Station b = pq.extractMax();
            if (a.calculateRedistributionPriority() >= cutoff && fifoUrgent < urgentCount) {
                fifoUrgent++;
                fifoPositions += position;
                if (position <= urgentCount) fifoEarly++;
            }
            if (b.calculateRedistributionPriority() >= cutoff && pqUrgent < urgentCount) {
                pqUrgent++;
                pqPositions += position;
                if (position <= urgentCount) pqEarly++;
            }
        }

        System.out.printf("%d requests, %d urgent (score %.2f or higher)%n", n, urgentCount, cutoff);
        System.out.printf("FIFO:           %d of %d urgent stations served in the first %d stops, average stop number %.1f%n",
                fifoEarly, urgentCount, urgentCount, (double) fifoPositions / fifoUrgent);
        System.out.printf("Priority queue: %d of %d urgent stations served in the first %d stops, average stop number %.1f%n",
                pqEarly, urgentCount, urgentCount, (double) pqPositions / pqUrgent);
    }

    static String show(Object record) {
        if (record == null) return "Record not found";
        return record.toString();
    }
}
