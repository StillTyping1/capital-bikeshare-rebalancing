/**
 * Custom hash table mapping tripId -> BikeTrip (Part 1 design: tripId is HashBased).
 * Same design as StationHashTable: separate chaining, doubles when load factor > 0.75.
 */
public class TripHashTable {
    private static class HashNode {
        long key;
        BikeTrip value;
        HashNode next;

        HashNode(long key, BikeTrip value) {
            this.key = key;
            this.value = value;
        }
    }

    private static final double LOAD_FACTOR_THRESHOLD = 0.75;
    private HashNode[] buckets;
    private int capacity;
    private int size;

    public TripHashTable(int initialCapacity) {
        if (initialCapacity < 1) throw new IllegalArgumentException("Initial capacity must be at least 1.");
        capacity = initialCapacity;
        buckets = new HashNode[capacity];
    }

    private int hash(long key) {
        return Math.floorMod(Long.hashCode(key), capacity);
    }

    /** Inserts a trip, or replaces the trip that already has the same ID. Average O(1). */
    public void insert(BikeTrip trip) {
        if (trip == null) throw new IllegalArgumentException("Trip cannot be null.");
        long key = trip.getTripId();
        int index = hash(key);
        for (HashNode current = buckets[index]; current != null; current = current.next) {
            if (current.key == key) {
                current.value = trip;
                return;
            }
        }
        if ((double) (size + 1) / capacity > LOAD_FACTOR_THRESHOLD) {
            resize();
            index = hash(key);
        }
        HashNode node = new HashNode(key, trip);
        node.next = buckets[index];
        buckets[index] = node;
        size++;
    }

    /** Returns the trip with this ID, or null if it is not stored. Average O(1). */
    public BikeTrip search(long tripId) {
        for (HashNode current = buckets[hash(tripId)]; current != null; current = current.next) {
            if (current.key == tripId) return current.value;
        }
        return null;
    }

    /** Removes the trip with this ID. Returns false if it was not found. Average O(1). */
    public boolean delete(long tripId) {
        int index = hash(tripId);
        HashNode current = buckets[index];
        HashNode previous = null;
        while (current != null) {
            if (current.key == tripId) {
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

    /** Visits every stored trip. O(n + capacity). */
    public void traverse(java.util.function.Consumer<BikeTrip> action) {
        for (HashNode bucket : buckets) {
            for (HashNode current = bucket; current != null; current = current.next) {
                action.accept(current.value);
            }
        }
    }

    private void resize() {
        HashNode[] oldBuckets = buckets;
        capacity *= 2;
        buckets = new HashNode[capacity];
        for (HashNode bucket : oldBuckets) {
            HashNode current = bucket;
            while (current != null) {
                HashNode next = current.next;
                int index = hash(current.key);
                current.next = buckets[index];
                buckets[index] = current;
                current = next;
            }
        }
    }

    public int getSize() { return size; }
}
