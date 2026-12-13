/**
 * Custom hash table mapping station IDs to Station objects.
 * Separate chaining handles collisions; the table doubles at a 0.75 load factor.
 */
public class StationHashTable {
    private static class HashNode {
        String key;
        Station value;
        HashNode next;

        HashNode(String key, Station value) {
            this.key = key;
            this.value = value;
        }
    }

    private HashNode[] buckets;
    private int capacity;
    private int size;
    private static final double LOAD_FACTOR_THRESHOLD = 0.75;

    public StationHashTable(int initialCapacity) {
        if (initialCapacity < 1) throw new IllegalArgumentException("Initial capacity must be at least 1.");
        capacity = initialCapacity;
        buckets = new HashNode[capacity];
    }

    private int hash(String key) {
        if (key == null) throw new IllegalArgumentException("Station ID cannot be null.");
        return Math.floorMod(key.hashCode(), capacity);
    }

    /** Inserts a station or replaces the existing station with the same ID. */
    public void insert(Station station) {
        if (station == null || station.getStationId() == null)
            throw new IllegalArgumentException("Station and station ID cannot be null.");

        int index = hash(station.getStationId());
        for (HashNode current = buckets[index]; current != null; current = current.next) {
            if (current.key.equals(station.getStationId())) {
                current.value = station;
                return;
            }
        }

        if ((double) (size + 1) / capacity > LOAD_FACTOR_THRESHOLD) {
            resize();
            index = hash(station.getStationId());
        }

        HashNode node = new HashNode(station.getStationId(), station);
        node.next = buckets[index];
        buckets[index] = node;
        size++;
    }

    public Station search(String stationId) {
        if (stationId == null) return null;
        int index = hash(stationId);
        for (HashNode current = buckets[index]; current != null; current = current.next) {
            if (current.key.equals(stationId)) return current.value;
        }
        return null;
    }

    public boolean delete(String stationId) {
        if (stationId == null) return false;
        int index = hash(stationId);
        HashNode current = buckets[index];
        HashNode previous = null;

        while (current != null) {
            if (current.key.equals(stationId)) {
                if (previous == null) buckets[index] = current.next;
                else previous.next = current.next;
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public void traverse() {
        System.out.println("=== Hash Table Stations (Total: " + size + ") ===");
        for (HashNode bucket : buckets) {
            for (HashNode current = bucket; current != null; current = current.next) {
                System.out.println(current.value);
            }
        }
    }

    private void resize() {
        HashNode[] oldBuckets = buckets;
        capacity *= 2;
        buckets = new HashNode[capacity];
        size = 0;

        for (HashNode bucket : oldBuckets) {
            for (HashNode current = bucket; current != null; current = current.next) {
                int index = hash(current.key);
                HashNode copy = new HashNode(current.key, current.value);
                copy.next = buckets[index];
                buckets[index] = copy;
                size++;
            }
        }
    }

    public int getSize() { return size; }
}
