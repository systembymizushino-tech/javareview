package javareview.p09;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class RetryTest {
    final List<Duration> sleeps = new ArrayList<>();
    final Sleeper recorder = sleeps::add;

    @AfterEach void clearInterrupt() { Thread.interrupted(); }

    @Test void succeedsAfterRetriesWithDoublingDelays() throws Exception {
        AtomicInteger n = new AtomicInteger();
        String r = Retry.call(() -> { if (n.incrementAndGet() < 4) throw new IOException("x"); return "ok"; },
                5, Duration.ofMillis(100), e -> e instanceof IOException, recorder);
        assertEquals("ok", r);
        assertEquals(List.of(Duration.ofMillis(100), Duration.ofMillis(200), Duration.ofMillis(400)), sleeps);
    }

    @Test void exhaustedAttemptsThrowLastWithEarlierSuppressed() {
        AtomicInteger n = new AtomicInteger();
        IOException last = assertThrows(IOException.class, () -> Retry.call(
                () -> { throw new IOException("attempt " + n.incrementAndGet()); }, 3, Duration.ZERO, e -> true, recorder));
        assertEquals("attempt 3", last.getMessage());
        assertEquals(List.of("attempt 1", "attempt 2"), java.util.Arrays.stream(last.getSuppressed()).map(Throwable::getMessage).toList());
        assertEquals(2, sleeps.size(), "no sleep after the last attempt");
    }

    @Test void nonRetryableThrownImmediately() {
        AtomicInteger n = new AtomicInteger();
        assertThrows(IllegalStateException.class, () -> Retry.call(
                () -> { n.incrementAndGet(); throw new IllegalStateException(); }, 5, Duration.ofSeconds(1),
                e -> e instanceof IOException, recorder));
        assertEquals(1, n.get());
        assertTrue(sleeps.isEmpty());
    }

    @Test void errorsAreNeverRetried() {
        AtomicInteger n = new AtomicInteger();
        assertThrows(AssertionError.class, () -> Retry.call(
                () -> { n.incrementAndGet(); throw new AssertionError("bug"); }, 5, Duration.ZERO, e -> true, recorder));
        assertEquals(1, n.get());
    }

    @Test void interruptedSleepRestoresFlagAndKeepsCause() {
        IOException cause = new IOException("first");
        Sleeper interrupting = d -> { throw new InterruptedException("stop"); };
        InterruptedException ie = assertThrows(InterruptedException.class, () -> Retry.call(
                () -> { throw cause; }, 5, Duration.ofMillis(1), e -> true, interrupting));
        assertTrue(Thread.currentThread().isInterrupted(), "interrupt flag must be restored");
        assertEquals(List.of(cause), List.of(ie.getSuppressed()));
    }

    @Test void predicateCalledOncePerFailure() throws Exception {
        AtomicInteger checks = new AtomicInteger(), n = new AtomicInteger();
        Retry.call(() -> { if (n.incrementAndGet() < 3) throw new IOException(); return 1; },
                5, Duration.ZERO, e -> { checks.incrementAndGet(); return true; }, recorder);
        assertEquals(2, checks.get());
    }

    @Test void delayDoublingDoesNotOverflow() throws Exception {
        AtomicInteger n = new AtomicInteger();
        Retry.call(() -> { if (n.incrementAndGet() < 3) throw new IOException(); return 1; },
                3, Duration.ofDays(1), e -> true, recorder);
        assertEquals(List.of(Duration.ofDays(1), Duration.ofDays(2)), sleeps);
    }

    @Test void rejectsBadArguments() {
        assertThrows(IllegalArgumentException.class, () -> Retry.call(() -> 1, 0, Duration.ZERO, e -> true, recorder));
        assertThrows(IllegalArgumentException.class, () -> Retry.call(() -> 1, 1, Duration.ofMillis(-1), e -> true, recorder));
    }
}
