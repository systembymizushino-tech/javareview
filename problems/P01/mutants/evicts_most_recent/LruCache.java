package javareview.p01;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Hash map for lookup plus a doubly linked list for recency order: O(1) get and put. */
public class LruCache<K, V> {
    private static final class Node<K, V> {
        final K key;
        V value;
        Node<K, V> prev, next;
        Node(K key, V value) { this.key = key; this.value = value; }
    }

    private final int capacity;
    private final Map<K, Node<K, V>> index = new HashMap<>();
    private final Node<K, V> head = new Node<>(null, null);   // most recent after head
    private final Node<K, V> tail = new Node<>(null, null);   // least recent before tail

    public LruCache(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be at least 1");
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    public V get(K key) {
        Objects.requireNonNull(key, "key");
        Node<K, V> n = index.get(key);
        if (n == null) return null;
        moveToFront(n);
        return n.value;
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Node<K, V> n = index.get(key);
        if (n != null) {
            n.value = value;
            moveToFront(n);
            return;
        }
        if (index.size() == capacity) {
            Node<K, V> lru = head.next;
            unlink(lru);
            index.remove(lru.key);
        }
        n = new Node<>(key, value);
        index.put(key, n);
        linkFront(n);
    }

    public int size() { return index.size(); }

    private void moveToFront(Node<K, V> n) { unlink(n); linkFront(n); }

    private void unlink(Node<K, V> n) { n.prev.next = n.next; n.next.prev = n.prev; }

    private void linkFront(Node<K, V> n) {
        n.next = head.next;
        n.prev = head;
        head.next.prev = n;
        head.next = n;
    }
}
