package javareview.p03;

import java.util.ArrayDeque;
import java.util.Queue;

public class BoundedBuffer<T> {
    private final int capacity;
    private final Queue<T> queue;

    public BoundedBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.capacity = capacity;
        this.queue = new ArrayDeque<>(capacity);
    }

    public void put(T item) throws InterruptedException {
        if (item == null) {
            throw new NullPointerException("Item cannot be null");
        }

        synchronized (this) {
            while (queue.size() == capacity) {
                wait();
            }
            queue.offer(item);
            notifyAll();
        }
    }

    public T take() throws InterruptedException {
        synchronized (this) {
            while (queue.isEmpty()) {
                wait();
            }
            T item = queue.poll();
            notifyAll();
            return item;
        }
    }

    public synchronized int size() {
        return queue.size();
    }
}
