package javareview.p02;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class BankTest {
    @Test void simpleTransfer() throws Exception {
        Bank b = new Bank(2, 100);
        b.transfer(0, 1, 30);
        assertEquals(70, b.balance(0)); assertEquals(130, b.balance(1)); assertEquals(200, b.total());
    }

    @Test void insufficientFundsChangesNothing() {
        Bank b = new Bank(2, 100);
        assertThrows(InsufficientFundsException.class, () -> b.transfer(0, 1, 101));
        assertEquals(100, b.balance(0)); assertEquals(100, b.balance(1));
    }

    @Test void rejectsBadArguments() {
        Bank b = new Bank(2, 100);
        assertThrows(IllegalArgumentException.class, () -> b.transfer(0, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> b.transfer(0, 1, -5));
        assertThrows(IllegalArgumentException.class, () -> b.transfer(1, 1, 5));
        assertThrows(IndexOutOfBoundsException.class, () -> b.transfer(0, 2, 5));
        assertThrows(IndexOutOfBoundsException.class, () -> b.balance(-1));
    }

    @Test @Timeout(20) void oppositeTransfersNeverDeadlock() throws Exception {
        Bank b = new Bank(2, 1_000_000);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<?>> fs = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            int from = t % 2, to = 1 - from;
            fs.add(pool.submit(() -> { for (int i = 0; i < 50_000; i++) b.transfer(from, to, 1); return null; }));
        }
        for (Future<?> f : fs) f.get(15, TimeUnit.SECONDS);
        pool.shutdown();
        assertEquals(2_000_000, b.total());
    }

    @Test @Timeout(30) void moneyIsConservedAndTotalNeverSeesHalfTransfers() throws Exception {
        int n = 10;
        Bank b = new Bank(n, 1_000);
        AtomicBoolean done = new AtomicBoolean(), badTotal = new AtomicBoolean();
        Thread auditor = new Thread(() -> { while (!done.get()) if (b.total() != 10_000) badTotal.set(true); });
        auditor.start();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<?>> fs = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            long seed = t;
            fs.add(pool.submit(() -> {
                Random r = new Random(seed);
                for (int i = 0; i < 100_000; i++) {
                    int from = r.nextInt(n), to = r.nextInt(n);
                    if (from == to) continue;
                    try { b.transfer(from, to, 1 + r.nextInt(50)); } catch (InsufficientFundsException ignored) { }
                }
                return null;
            }));
        }
        for (Future<?> f : fs) f.get(25, TimeUnit.SECONDS);
        done.set(true);
        auditor.join();
        pool.shutdown();
        assertEquals(10_000, b.total());
        for (int i = 0; i < n; i++) assertTrue(b.balance(i) >= 0);
        assertFalse(badTotal.get(), "total() observed a transfer half-done");
    }

    @Test @Timeout(20) void unrelatedTransfersRunInParallel() throws Exception {
        // While one thread is blocked inside a transfer between accounts 0 and 1 (its balance() call on account 0 is
        // the hook), a transfer between 2 and 3 must still complete. A single bank-wide lock fails this.
        Bank b = new Bank(4, 100);
        CountDownLatch inside = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            synchronized (b) { inside.countDown(); try { Thread.sleep(3000); } catch (InterruptedException ignored) { } }
        });
        holder.start();
        inside.await();
        long start = System.nanoTime();
        b.transfer(2, 3, 10);
        long ms = (System.nanoTime() - start) / 1_000_000;
        holder.join();
        assertTrue(ms < 2000, "transfer waited " + ms + " ms behind a lock on the whole bank");
        assertEquals(90, b.balance(2));
    }
}
