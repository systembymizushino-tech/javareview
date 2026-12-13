package javareview.p04;

import java.util.function.LongSupplier;

/** Refill is computed lazily from elapsed clock time; elapsed time uses subtraction, so negative clocks are fine. */
public class TokenBucket {
    private final long capacity;
    private final double refillPerNano;
    private final LongSupplier clock;
    private double tokens;
    private long last;

    public TokenBucket(long capacity, double refillPerSecond, LongSupplier nanoClock) {
        if (capacity < 1) throw new IllegalArgumentException("capacity must be at least 1");
        if (!(refillPerSecond > 0) || Double.isInfinite(refillPerSecond)) {
            throw new IllegalArgumentException("refillPerSecond must be positive and finite");
        }
        this.capacity = capacity;
        this.refillPerNano = refillPerSecond / 1e9;
        this.clock = java.util.Objects.requireNonNull(nanoClock, "nanoClock");
        this.tokens = capacity;
        this.last = nanoClock.getAsLong();
    }

    public synchronized boolean tryAcquire(int permits) {
        if (permits < 1) throw new IllegalArgumentException("permits must be at least 1");
        long now = clock.getAsLong();
        long elapsed = now - last;                    // overflow-safe for nanoTime-style clocks
        if (elapsed > 0) {
            tokens = Math.min(capacity, tokens + Math.floor(elapsed * refillPerNano));
            last = now;
        }
        if (permits > tokens + 1e-9) return false;    // tolerance for floating-point refill error
        tokens = Math.max(0, tokens - permits);
        return true;
    }
}
