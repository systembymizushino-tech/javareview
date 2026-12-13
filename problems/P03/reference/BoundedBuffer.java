package javareview.p03;

import java.util.ArrayDeque;
import java.util.Objects;

/** notifyAll, not notify: producers and consumers wait on the same monitor, so notify could wake the wrong kind. */
public class BoundedBuffer<T> {
    private final ArrayDeque<T> items = new ArrayDeque<>();
    private final int capacity;

    public BoundedBuffer(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be at least 1");
        this.capacity = capacity;
    }

    public synchronized void put(T item) throws InterruptedException {
        Objects.requireNonNull(item, "item");
        while (items.size() == capacity) wait();     // loop: spurious wake-ups and competing producers
        items.addLast(item);
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (items.isEmpty()) wait();
        T item = items.removeFirst();
        notifyAll();
        return item;
    }

    public synchronized int size() { return items.size(); }
}
