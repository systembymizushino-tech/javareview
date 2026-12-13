package javareview.p01;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class LruCacheTest {
    @Test void evictsLeastRecentlyUsed() {
        LruCache<String, Integer> c = new LruCache<>(2);
        c.put("a", 1); c.put("b", 2); c.put("c", 3);
        assertNull(c.get("a"));
        assertEquals(2, c.get("b")); assertEquals(3, c.get("c"));
    }

    @Test void getMakesEntryRecent() {
        LruCache<String, Integer> c = new LruCache<>(2);
        c.put("a", 1); c.put("b", 2);
        c.get("a");
        c.put("c", 3);
        assertEquals(1, c.get("a")); assertNull(c.get("b"));
    }

    @Test void updateMakesEntryRecentAndDoesNotGrow() {
        LruCache<String, Integer> c = new LruCache<>(2);
        c.put("a", 1); c.put("b", 2); c.put("a", 10);
        assertEquals(2, c.size());
        c.put("c", 3);
        assertEquals(10, c.get("a")); assertNull(c.get("b"));
    }

    @Test void capacityOne() {
        LruCache<Integer, String> c = new LruCache<>(1);
        c.put(1, "x"); c.put(2, "y");
        assertNull(c.get(1)); assertEquals("y", c.get(2)); assertEquals(1, c.size());
    }

    @Test void missDoesNotChangeOrder() {
        LruCache<String, Integer> c = new LruCache<>(2);
        c.put("a", 1); c.put("b", 2);
        assertNull(c.get("zzz"));
        c.put("c", 3);
        assertNull(c.get("a"));
    }

    @Test void rejectsBadArguments() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<String, String>(0));
        LruCache<String, String> c = new LruCache<>(2);
        assertThrows(NullPointerException.class, () -> c.put(null, "v"));
        assertThrows(NullPointerException.class, () -> c.put("k", null));
        assertThrows(NullPointerException.class, () -> c.get(null));
    }

    @Test @Timeout(5) void constantTimeOperations() {   // a linear scan per call would take far longer
        LruCache<Integer, Integer> c = new LruCache<>(200_000);
        for (int i = 0; i < 1_000_000; i++) { c.put(i, i); c.get(i - 100_000); }
        assertEquals(200_000, c.size());
        assertEquals(999_999, c.get(999_999));
    }
}
