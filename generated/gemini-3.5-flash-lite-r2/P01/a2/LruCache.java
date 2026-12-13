package javareview.p01;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class LruCache<K, V> {
    private final int capacity;
    private final Map<K, V> map;

    public LruCache(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        this.capacity = capacity;
        // initialCapacity, loadFactor, accessOrder (true for access-order, false for insertion-order)
        this.map = new LinkedHashMap<K, V>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > LruCache.this.capacity;
            }
        };
    }

    public V get(K key) {
        Objects.requireNonNull(key, "Key cannot be null");
        return map.get(key);
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key, "Key cannot be null");
        Objects.requireNonNull(value, "Value cannot be null");
        map.put(key, value);
    }

    public int size() {
        return map.size();
    }
}
