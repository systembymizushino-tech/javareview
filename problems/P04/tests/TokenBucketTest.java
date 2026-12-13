package javareview.p04;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class TokenBucketTest {
    static final long S = 1_000_000_000L;

    @Test void startsFullAndRefusesBeyondCapacity() {
        AtomicLong t = new AtomicLong();
        TokenBucket b = new TokenBucket(5, 1, t::get);
        assertTrue(b.tryAcquire(5));
        assertFalse(b.tryAcquire(1));
    }

    @Test void failedAcquireTakesNothing() {
        AtomicLong t = new AtomicLong();
        TokenBucket b = new TokenBucket(5, 1, t::get);
        assertTrue(b.tryAcquire(3));
        assertFalse(b.tryAcquire(3));
        assertTrue(b.tryAcquire(2));
    }

    @Test void refillsOverTimeButNeverAboveCapacity() {
        AtomicLong t = new AtomicLong();
        TokenBucket b = new TokenBucket(5, 2, t::get);
        assertTrue(b.tryAcquire(5));
        t.addAndGet(S);                                   // +2 tokens
        assertTrue(b.tryAcquire(2));
        assertFalse(b.tryAcquire(1));
        t.addAndGet(100 * S);                             // long idle: capped at 5
        assertTrue(b.tryAcquire(5));
        assertFalse(b.tryAcquire(1));
    }

    @Test void fractionalRefillAccumulates() {
        AtomicLong t = new AtomicLong();
        TokenBucket b = new TokenBucket(1, 0.5, t::get);
        assertTrue(b.tryAcquire(1));
        for (int i = 0; i < 4; i++) { t.addAndGet(S / 2); if (i < 3) assertFalse(b.tryAcquire(1), "at " + (i + 1) * 0.5 + " s"); }
        assertTrue(b.tryAcquire(1), "one token after 2 s at 0.5/s");
    }

    @Test void manySmallClockStepsStillRefill() {
        // frequent calls with tiny elapsed time: truncating refill to whole tokens per call never refills
        AtomicLong t = new AtomicLong();
        TokenBucket b = new TokenBucket(10, 10, t::get);
        assertTrue(b.tryAcquire(10));
        for (int i = 0; i < 1000; i++) { t.addAndGet(S / 1000); b.tryAcquire(11); }   // more than capacity: always false, but time passes between calls
        assertTrue(b.tryAcquire(10), "1 s at 10/s in 1 ms steps must give 10 tokens");
    }

    @Test void negativeAndWrappingClock() {
        AtomicLong t = new AtomicLong(Long.MAX_VALUE - S / 2);
        TokenBucket b = new TokenBucket(2, 1, t::get);
        assertTrue(b.tryAcquire(2));
        t.addAndGet(S);                                   // wraps past Long.MAX_VALUE, as nanoTime may
        assertTrue(b.tryAcquire(1));
        AtomicLong n = new AtomicLong(-5 * S);
        TokenBucket c = new TokenBucket(1, 1, n::get);
        assertTrue(c.tryAcquire(1));
        n.addAndGet(S);
        assertTrue(c.tryAcquire(1));
    }

    @Test void rejectsBadArguments() {
        assertThrows(IllegalArgumentException.class, () -> new TokenBucket(0, 1, () -> 0));
        assertThrows(IllegalArgumentException.class, () -> new TokenBucket(1, 0, () -> 0));
        assertThrows(IllegalArgumentException.class, () -> new TokenBucket(1, -1, () -> 0));
        TokenBucket b = new TokenBucket(3, 1, () -> 0);
        assertThrows(IllegalArgumentException.class, () -> b.tryAcquire(0));
        assertFalse(b.tryAcquire(4));
        assertTrue(b.tryAcquire(3));
    }

    @Test void threadSafeUnderContention() throws Exception {
        AtomicLong t = new AtomicLong();
        TokenBucket b = new TokenBucket(10_000, 1, t::get);
        AtomicInteger granted = new AtomicInteger();
        Thread[] ts = new Thread[8];
        for (int i = 0; i < ts.length; i++) {
            ts[i] = new Thread(() -> { for (int j = 0; j < 5_000; j++) if (b.tryAcquire(1)) granted.incrementAndGet(); });
            ts[i].start();
        }
        for (Thread th : ts) th.join();
        assertEquals(10_000, granted.get(), "exactly capacity permits may be granted with the clock stopped");
    }
}
