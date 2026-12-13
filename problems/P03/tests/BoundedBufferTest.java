package javareview.p03;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class BoundedBufferTest {
    @Test void fifo() throws Exception {
        BoundedBuffer<Integer> b = new BoundedBuffer<>(3);
        b.put(1); b.put(2); b.put(3);
        assertEquals(3, b.size());
        assertEquals(1, b.take()); assertEquals(2, b.take()); assertEquals(3, b.take());
        assertEquals(0, b.size());
    }

    @Test void rejectsBadArguments() {
        assertThrows(IllegalArgumentException.class, () -> new BoundedBuffer<String>(0));
        assertThrows(NullPointerException.class, () -> new BoundedBuffer<String>(1).put(null));
    }

    @Test @Timeout(10) void putBlocksWhenFullUntilTake() throws Exception {
        BoundedBuffer<Integer> b = new BoundedBuffer<>(1);
        b.put(1);
        Thread producer = new Thread(() -> { try { b.put(2); } catch (InterruptedException ignored) { } });
        producer.start();
        producer.join(300);
        assertTrue(producer.isAlive(), "put returned on a full buffer");
        assertEquals(1, b.take());
        producer.join(5000);
        assertFalse(producer.isAlive());
        assertEquals(2, b.take());
    }

    @Test @Timeout(10) void blockedTakeRespondsToInterrupt() throws Exception {
        BoundedBuffer<Integer> b = new BoundedBuffer<>(1);
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        Thread consumer = new Thread(() -> { try { b.take(); } catch (Throwable t) { thrown.set(t); } });
        consumer.start();
        Thread.sleep(200);
        consumer.interrupt();
        consumer.join(5000);
        assertFalse(consumer.isAlive());
        assertInstanceOf(InterruptedException.class, thrown.get());
    }

    @Test @Timeout(60) void manyProducersAndConsumersLoseNothing() throws Exception {
        // capacity 1 with several producers and consumers is where notify() instead of notifyAll() deadlocks
        BoundedBuffer<Integer> b = new BoundedBuffer<>(1);
        int producers = 4, consumers = 4, perProducer = 20_000;
        ConcurrentLinkedQueue<Integer> got = new ConcurrentLinkedQueue<>();
        List<Thread> threads = new ArrayList<>();
        for (int p = 0; p < producers; p++) {
            int base = p * perProducer;
            threads.add(new Thread(() -> {
                try { for (int i = 0; i < perProducer; i++) b.put(base + i); } catch (InterruptedException ignored) { }
            }));
        }
        for (int c = 0; c < consumers; c++) {
            threads.add(new Thread(() -> {
                try { for (int i = 0; i < perProducer; i++) got.add(b.take()); } catch (InterruptedException ignored) { }
            }));
        }
        java.util.concurrent.atomic.AtomicInteger maxSeen = new java.util.concurrent.atomic.AtomicInteger();
        java.util.concurrent.atomic.AtomicBoolean done = new java.util.concurrent.atomic.AtomicBoolean();
        Thread sampler = new Thread(() -> { while (!done.get()) maxSeen.accumulateAndGet(b.size(), Math::max); });
        sampler.start();
        threads.forEach(Thread::start);
        for (Thread t : threads) {
            t.join(TimeUnit.SECONDS.toMillis(50));
            assertFalse(t.isAlive(), "a thread is stuck: lost wake-up or deadlock");
        }
        done.set(true);
        sampler.join();
        assertTrue(maxSeen.get() <= 1, "buffer held " + maxSeen.get() + " items with capacity 1 (wait() not in a loop?)");
        List<Integer> all = new ArrayList<>(got);
        Collections.sort(all);
        assertEquals(producers * perProducer, all.size());
        for (int i = 0; i < all.size(); i++) assertEquals(i, all.get(i));
    }
}
