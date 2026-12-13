/**
 * Week 5 demo: runs the dynamic array list, linked list, station hash table
 * and priority queue on 4 sample stations.
 */
public class Week5IntegratedDemo {
    public static void main(String[] args) {
        Station union = new Station("31623", "Union Station", 38.897, -77.006, 35, 0, 35, 4200);
        Station dupont = new Station("31200", "Dupont Circle", 38.909, -77.043, 32, 2, 30, 3100);
        Station smithsonian = new Station("31249", "Smithsonian", 38.888, -77.028, 27, 5, 22, 1800);
        Station georgetown = new Station("31214", "Georgetown", 38.905, -77.065, 20, 12, 8, 950);

        Station[] samples = {georgetown, smithsonian, dupont, union};

        // Week 5: Dynamic Array List
        System.out.println("===== WEEK 5: DYNAMIC ARRAY LIST =====");
        DynamicArrayList<Station> stationArray = new DynamicArrayList<>();
        for (Station station : samples) stationArray.insert(station);
        stationArray.traverse(System.out::println);
        Station arraySearch = stationArray.search(s -> s.getStationId().equals("31200"));
        System.out.println("Array search for 31200: " + arraySearch);
        System.out.println("Array delete 31214: " +
                stationArray.delete(s -> s.getStationId().equals("31214")));
        System.out.println("Array size after delete: " + stationArray.size());

        // Week 5: Custom Linked List
        System.out.println("\n===== WEEK 5: CUSTOM LINKED LIST =====");
        CustomLinkedList<Station> stationList = new CustomLinkedList<>();
        for (Station station : samples) stationList.insert(station);
        stationList.traverse(System.out::println);
        System.out.println("Linked-list search for 31249: " +
                stationList.search(s -> s.getStationId().equals("31249")));
        System.out.println("Linked-list delete 31249: " +
                stationList.delete(s -> s.getStationId().equals("31249")));
        System.out.println("Linked-list size after delete: " + stationList.size());

        // Week 6: station hash table and priority queue
        System.out.println("\n===== HASH TABLE: STATION LOOKUP =====");
        StationHashTable stationMap = new StationHashTable(16);
        for (Station station : samples) stationMap.insert(station);
        stationMap.traverse();
        System.out.println("Hash search for 31200: " + stationMap.search("31200"));
        System.out.println("Hash delete 31214: " + stationMap.delete("31214"));
        System.out.println("Hash table size after delete: " + stationMap.getSize());

        System.out.println("\n===== MAX-HEAP: REDISTRIBUTION PRIORITY =====");
        StationPriorityQueue redistributionQueue = new StationPriorityQueue(4);
        for (Station station : samples) redistributionQueue.insert(station);
        redistributionQueue.traverse();
        System.out.println("Heap search for 31200: " + redistributionQueue.search("31200"));
        System.out.println("Priority dispatch order (highest first):");
        while (!redistributionQueue.isEmpty()) {
            System.out.println("Servicing next: " + redistributionQueue.extractMax());
        }

        System.out.println("\nIntegrated demonstration completed.");
    }
}
