/**
 * Custom binary max-heap. The station with the highest calculated
 * redistribution priority is always at heap index 0.
 */
public class StationPriorityQueue {
    private Station[] heap;
    private int size;
    private int capacity;

    public StationPriorityQueue(int initialCapacity) {
        if (initialCapacity < 1) throw new IllegalArgumentException("Initial capacity must be at least 1.");
        capacity = initialCapacity;
        heap = new Station[capacity];
    }

    private int parent(int i) { return (i - 1) / 2; }
    private int leftChild(int i) { return 2 * i + 1; }
    private int rightChild(int i) { return 2 * i + 2; }

    private void swap(int i, int j) {
        Station temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void ensureCapacity() {
        if (size == capacity) {
            capacity *= 2;
            Station[] expanded = new Station[capacity];
            System.arraycopy(heap, 0, expanded, 0, size);
            heap = expanded;
        }
    }

    public void insert(Station station) {
        if (station == null) throw new IllegalArgumentException("Station cannot be null.");
        ensureCapacity();
        heap[size] = station;
        int current = size++;
        while (current > 0 &&
                priority(heap[current]) > priority(heap[parent(current)])) {
            swap(current, parent(current));
            current = parent(current);
        }
    }

    public Station extractMax() {
        if (size == 0) return null;
        Station max = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        if (size > 0) heapifyDown(0);
        return max;
    }

    /** Linear search in the heap's internal array. */
    public Station search(String stationId) {
        if (stationId == null) return null;
        for (int i = 0; i < size; i++) {
            if (heap[i].getStationId().equals(stationId)) return heap[i];
        }
        return null;
    }

    /** Deletes a station by ID and restores the heap property. */
    public boolean delete(String stationId) {
        if (stationId == null) return false;
        int index = -1;
        for (int i = 0; i < size; i++) {
            if (heap[i].getStationId().equals(stationId)) {
                index = i;
                break;
            }
        }
        if (index == -1) return false;

        heap[index] = heap[size - 1];
        heap[size - 1] = null;
        size--;

        if (index < size) {
            if (index > 0 && priority(heap[index]) > priority(heap[parent(index)])) {
                while (index > 0 && priority(heap[index]) > priority(heap[parent(index)])) {
                    swap(index, parent(index));
                    index = parent(index);
                }
            } else {
                heapifyDown(index);
            }
        }
        return true;
    }

    /** Displays the heap's level-order array representation, not sorted order. */
    public void traverse() {
        System.out.println("=== Priority Queue Heap (Total: " + size + ") ===");
        for (int i = 0; i < size; i++) {
            System.out.println((i + 1) + ". " + heap[i]);
        }
    }

    /** Visits every station in heap (level) order without printing. Used for timing. O(n). */
    public void traverse(java.util.function.Consumer<Station> action) {
        for (int i = 0; i < size; i++) action.accept(heap[i]);
    }

    /** Returns the highest-priority station without removing it, or null if empty. O(1). */
    public Station peek() {
        return size == 0 ? null : heap[0];
    }

    private void heapifyDown(int index) {
        int largest = index;
        int left = leftChild(index);
        int right = rightChild(index);

        if (left < size && priority(heap[left]) > priority(heap[largest])) largest = left;
        if (right < size && priority(heap[right]) > priority(heap[largest])) largest = right;

        if (largest != index) {
            swap(index, largest);
            heapifyDown(largest);
        }
    }

    private double priority(Station station) {
        return station.calculateRedistributionPriority();
    }

    public int getSize() { return size; }
    public boolean isEmpty() { return size == 0; }
}
