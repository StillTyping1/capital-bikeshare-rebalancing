import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

/**
 * Week 7 performance test.
 * Times insert, search, delete and traverse at 100, 1,000, 5,000 and 10,000 records.
 * Each test runs 5 times and we print the average. The priority queue also times
 * removing the highest-priority station (extractMax).
 *
 * insert and traverse  = total time for all n records
 * search, delete, extractMax = average time for one operation (we do k of them)
 * All times are in microseconds.
 *
 * Run: java Benchmark 202610-capitalbikeshare-tripdata.csv
 */
public class Benchmark {
    static int[] sizes = {100, 1000, 5000, 10000};
    static int trials = 5;
    static long total = 0;   // we add results into this so Java does not skip the work
    static PrintWriter csv;

    public static void main(String[] args) throws IOException {
        String fileName = args.length > 0 ? args[0] : "202610-capitalbikeshare-tripdata.csv";

        CsvLoader loader = new CsvLoader();
        try {
            loader.load(fileName, 10000);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        System.out.println("Loaded " + loader.trips.size() + " trips and " + loader.stations.size() + " stations");
        if (loader.trips.size() < sizes[0]) {
            System.out.println("Error: need at least " + sizes[0] + " valid trips to run the benchmark.");
            return;
        }

        // copy the trips into a plain array
        BikeTrip[] trips = new BikeTrip[loader.trips.size()];
        for (int i = 0; i < trips.length; i++) {
            trips[i] = loader.trips.get(i);
        }
        Station[] requests = makeRequests(loader, trips.length);

        // warm up the JVM first (these runs are not recorded)
        for (int i = 0; i < 3; i++) {
            runOneTrial(trips, requests, trips.length, i, false);
        }

        csv = new PrintWriter("benchmark_results.csv");
        csv.println("structure,operation,n,trial,time_us");

        for (int n : sizes) {
            if (n > trips.length) break;
            double[] sums = new double[19];
            for (int t = 1; t <= trials; t++) {
                double[] times = runOneTrial(trips, requests, n, t, true);
                for (int i = 0; i < sums.length; i++) sums[i] += times[i];
            }
            printAverages(n, sums);
        }
        csv.close();
        System.out.println("\nAll trial times saved to benchmark_results.csv");
    }

    static String[] names = {
            "DynamicArrayList,Insert (total)", "DynamicArrayList,Search (per op)",
            "DynamicArrayList,Delete (per op)", "DynamicArrayList,Traverse (total)",
            "CustomLinkedList,Insert (total)", "CustomLinkedList,Search (per op)",
            "CustomLinkedList,Delete (per op)", "CustomLinkedList,Traverse (total)",
            "TripHashTable,Insert (total)", "TripHashTable,Search (per op)",
            "TripHashTable,Delete (per op)", "TripHashTable,Traverse (total)",
            "StationPriorityQueue,Insert (total)", "StationPriorityQueue,Search (per op)",
            "StationPriorityQueue,Delete (per op)", "StationPriorityQueue,Traverse (total)",
            "StationPriorityQueue,ExtractMax (per op)",
            "StationFifoQueue,Enqueue (total)", "StationFifoQueue,Dequeue (per op)"
    };

    /** Runs every test once at size n and returns the 19 times. */
    static double[] runOneTrial(BikeTrip[] trips, Station[] requests, int n, int trial, boolean save) {
        double[] times = new double[19];
        int k = Math.max(1, Math.min(100, n / 4));   // how many searches/deletes we do

        // pick k random trip IDs and k random request IDs to search for and delete
        Random random = new Random(n + trial);
        long[] tripIds = new long[k];
        String[] requestIds = new String[k];
        for (int i = 0; i < k; i++) {
            tripIds[i] = trips[random.nextInt(n)].getTripId();
            requestIds[i] = requests[random.nextInt(n)].getStationId();
        }
        long start;

        // Dynamic array
        DynamicArrayList<BikeTrip> array = new DynamicArrayList<>();
        start = System.nanoTime();
        for (int i = 0; i < n; i++) array.insert(trips[i]);
        times[0] = microsSince(start);
        start = System.nanoTime();
        for (long id : tripIds) if (array.search(t -> t.getTripId() == id) != null) total++;
        times[1] = microsSince(start) / k;
        start = System.nanoTime();
        for (long id : tripIds) if (array.delete(t -> t.getTripId() == id)) total++;
        times[2] = microsSince(start) / k;
        start = System.nanoTime();
        array.traverse(t -> total += t.getDurationSecs());
        times[3] = microsSince(start);

        // Linked list
        CustomLinkedList<BikeTrip> list = new CustomLinkedList<>();
        start = System.nanoTime();
        for (int i = 0; i < n; i++) list.insert(trips[i]);
        times[4] = microsSince(start);
        start = System.nanoTime();
        for (long id : tripIds) if (list.search(t -> t.getTripId() == id) != null) total++;
        times[5] = microsSince(start) / k;
        start = System.nanoTime();
        for (long id : tripIds) if (list.delete(t -> t.getTripId() == id)) total++;
        times[6] = microsSince(start) / k;
        start = System.nanoTime();
        list.traverse(t -> total += t.getDurationSecs());
        times[7] = microsSince(start);

        // Hash table
        TripHashTable table = new TripHashTable(16);
        start = System.nanoTime();
        for (int i = 0; i < n; i++) table.insert(trips[i]);
        times[8] = microsSince(start);
        start = System.nanoTime();
        for (long id : tripIds) if (table.search(id) != null) total++;
        times[9] = microsSince(start) / k;
        start = System.nanoTime();
        for (long id : tripIds) if (table.delete(id)) total++;
        times[10] = microsSince(start) / k;
        start = System.nanoTime();
        table.traverse(t -> total += t.getDurationSecs());
        times[11] = microsSince(start);

        // Priority queue (max-heap)
        StationPriorityQueue heap = new StationPriorityQueue(16);
        start = System.nanoTime();
        for (int i = 0; i < n; i++) heap.insert(requests[i]);
        times[12] = microsSince(start);
        start = System.nanoTime();
        for (String id : requestIds) if (heap.search(id) != null) total++;
        times[13] = microsSince(start) / k;
        start = System.nanoTime();
        for (String id : requestIds) if (heap.delete(id)) total++;
        times[14] = microsSince(start) / k;
        start = System.nanoTime();
        heap.traverse(s -> total += s.getTotalTrips());
        times[15] = microsSince(start);
        start = System.nanoTime();
        for (int i = 0; i < k; i++) if (heap.extractMax() != null) total++;
        times[16] = microsSince(start) / k;

        // FIFO queue (for comparison)
        StationFifoQueue fifo = new StationFifoQueue();
        start = System.nanoTime();
        for (int i = 0; i < n; i++) fifo.enqueue(requests[i]);
        times[17] = microsSince(start);
        start = System.nanoTime();
        for (int i = 0; i < k; i++) if (fifo.dequeue() != null) total++;
        times[18] = microsSince(start) / k;

        if (save) {
            for (int i = 0; i < times.length; i++) {
                csv.printf("%s,%d,%d,%.3f%n", names[i], n, trial, times[i]);
            }
        }
        return times;
    }

    /**
     * Makes n redistribution requests from the real stations (one station can send many requests).
     * Each request gets its own ID like "31292#15" so every request is different.
     * The number of bikes in each request is simulated.
     */
    static Station[] makeRequests(CsvLoader loader, int n) {
        Random random = new Random(42);
        Station[] requests = new Station[n];
        for (int i = 0; i < n; i++) {
            Station s = loader.stations.get(i % loader.stations.size());
            int bikes = random.nextInt(s.getTotalDocks() + 1);
            requests[i] = new Station(s.getStationId() + "#" + (i + 1), s.getStationName(),
                    s.getLatitude(), s.getLongitude(), s.getTotalDocks(),
                    bikes, s.getTotalDocks() - bikes, s.getTotalTrips());
        }
        return requests;
    }

    static double microsSince(long start) {
        return (System.nanoTime() - start) / 1000.0;
    }

    static void printAverages(int n, double[] sums) {
        System.out.println("\n===== n = " + n + " (average of " + trials + " trials, microseconds) =====");
        for (int i = 0; i < names.length; i++) {
            String[] parts = names[i].split(",");
            System.out.printf("%-22s %-22s %12.3f%n", parts[0], parts[1], sums[i] / trials);
        }
    }
}
