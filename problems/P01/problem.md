# P01: LRU cache

Topic: generics, collections

Implement `javareview.p01.LruCache<K, V>`, a fixed-capacity cache that evicts the least recently used entry.

```java
public LruCache(int capacity)   // IllegalArgumentException if capacity < 1
public V get(K key)             // value or null; a hit makes the entry most recently used
public void put(K key, V value) // insert or update; an update also makes it most recently used;
                                // inserting into a full cache evicts the least recently used entry first
public int size()
```
Null keys and null values are rejected with NullPointerException. `get` and `put` must be O(1). The class does not
need to be thread-safe.
