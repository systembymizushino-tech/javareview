package javareview.p03;

import java.util.Objects;

public class BoundedBuffer<T> {
    private final T[] buffer;
    private int head = 0;
    private int tail = 0;
    private int size = 0;

    @SuppressWarnings("unchecked")
    public BoundedBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.buffer = (T[]) new Object[capacity];
    }

    public void put(T item) throws InterruptedException {
        Objects.requireNonNull(item, "Item cannot be null");

        synchronized (this) {
            while (size == buffer.length) {
                wait();
            }
            buffer[tail] = item;
            tail = (tail + 1) % buffer.length;
            size++;
            notifyAll();
        }
    }

    public T take() throws InterruptedException {
        synchronized (this) {
            while (size == 0) {
                wait();
            }
            T item = buffer[head];
            buffer[head] = null; // Prevent memory leak
            head = (head + 1) % buffer.length;
            size--;
            notifyAll();
            return item;
        }
    }

    public synchronized int size() {
        return size;
    }
}
