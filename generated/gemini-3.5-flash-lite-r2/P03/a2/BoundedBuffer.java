package javareview.p03;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public class BoundedBuffer<T> {
    private final int capacity;
    private final Deque<T> buffer;

    public BoundedBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.capacity = capacity;
        this.buffer = new ArrayDeque<>(capacity);
    }

    public void put(T item) throws InterruptedException {
        Objects.requireNonNull(item, "Item cannot be null");
        
        synchronized (this) {
            while (buffer.size() == capacity) {
                wait();
            }
            buffer.addLast(item);
            notifyAll();
        }
    }

    public T take() throws InterruptedException {
        synchronized (this) {
            while (buffer.isEmpty()) {
                wait();
            }
            T item = buffer.removeFirst();
            notifyAll();
            return item;
        }
    }

    public synchronized int size() {
        return buffer.size();
    }
}
