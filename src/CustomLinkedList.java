import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Custom singly linked list with head and tail references. */
public class CustomLinkedList<T> {
    private static class Node<E> {
        private E data;
        private Node<E> next;
        private Node(E data) { this.data = data; }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void insert(T item) {
        Node<T> node = new Node<>(item);
        if (head == null) { head = node; tail = node; }
        else { tail.next = node; tail = node; }
        size++;
    }

    public T search(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Search condition cannot be null.");
        Node<T> current = head;
        while (current != null) {
            if (condition.test(current.data)) return current.data;
            current = current.next;
        }
        return null;
    }

    public boolean delete(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Delete condition cannot be null.");
        Node<T> current = head;
        Node<T> previous = null;
        while (current != null) {
            if (condition.test(current.data)) {
                if (previous == null) head = current.next;
                else previous.next = current.next;
                if (current == tail) tail = previous;
                current.next = null;
                current.data = null;
                size--;
                if (size == 0) { head = null; tail = null; }
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public void traverse(Consumer<? super T> action) {
        Objects.requireNonNull(action, "Traverse action cannot be null.");
        Node<T> current = head;
        while (current != null) { action.accept(current.data); current = current.next; }
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    public void clear() {
        Node<T> current = head;
        while (current != null) {
            Node<T> next = current.next;
            current.data = null;
            current.next = null;
            current = next;
        }
        head = null;
        tail = null;
        size = 0;
    }
}
