import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Custom resizable array. Insert at end: O(1) amortized; search/delete/traverse: O(n). */
public class DynamicArrayList<T> {
    private static final int DEFAULT_CAPACITY = 10;
    private Object[] elements;
    private int size;

    public DynamicArrayList() { this(DEFAULT_CAPACITY); }

    public DynamicArrayList(int initialCapacity) {
        if (initialCapacity < 0) throw new IllegalArgumentException("Initial capacity cannot be negative.");
        elements = new Object[Math.max(1, initialCapacity)];
    }

    public void insert(T item) {
        ensureCapacity(size + 1);
        elements[size++] = item;
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) elements[index];
    }

    @SuppressWarnings("unchecked")
    public T search(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Search condition cannot be null.");
        for (int i = 0; i < size; i++) {
            T item = (T) elements[i];
            if (condition.test(item)) return item;
        }
        return null;
    }

    public boolean delete(Predicate<? super T> condition) {
        Objects.requireNonNull(condition, "Delete condition cannot be null.");
        for (int i = 0; i < size; i++) {
            @SuppressWarnings("unchecked") T item = (T) elements[i];
            if (condition.test(item)) {
                int moveCount = size - i - 1;
                if (moveCount > 0) System.arraycopy(elements, i + 1, elements, i, moveCount);
                elements[--size] = null;
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public void traverse(Consumer<? super T> action) {
        Objects.requireNonNull(action, "Traverse action cannot be null.");
        for (int i = 0; i < size; i++) action.accept((T) elements[i]);
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    public void clear() {
        for (int i = 0; i < size; i++) elements[i] = null;
        size = 0;
    }

    private void ensureCapacity(int required) {
        if (required <= elements.length) return;
        int newCapacity = elements.length * 2;
        while (newCapacity < required) newCapacity *= 2;
        Object[] resized = new Object[newCapacity];
        System.arraycopy(elements, 0, resized, 0, size);
        elements = resized;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size)
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
    }
}
