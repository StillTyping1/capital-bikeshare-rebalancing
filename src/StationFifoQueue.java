/**
 * Plain first-in, first-out queue of station service requests (linked nodes).
 * Used as the baseline that our max-heap priority queue is compared against:
 * requests are serviced strictly in the order they arrived.
 */
public class StationFifoQueue {
    private static class Node {
        Station station;
        Node next;
        Node(Station station) { this.station = station; }
    }

    private Node front;
    private Node rear;
    private int size;

    /** Adds a request to the back of the line. O(1). */
    public void enqueue(Station station) {
        if (station == null) throw new IllegalArgumentException("Station cannot be null.");
        Node node = new Node(station);
        if (rear == null) { front = node; rear = node; }
        else { rear.next = node; rear = node; }
        size++;
    }

    /** Removes and returns the oldest request, or null if the queue is empty. O(1). */
    public Station dequeue() {
        if (front == null) return null;
        Station station = front.station;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return station;
    }

    public boolean isEmpty() { return size == 0; }
    public int getSize() { return size; }
}
