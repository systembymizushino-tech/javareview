package javareview.p04;

import java.util.function.LongSupplier;

public class TokenBucket {
    private final long capacity;
    private final double refillPerSecond;
    private final LongSupplier nanoClock;

    private double availableTokens;
    private long lastRefillTimeNanos;

    public TokenBucket(long capacity, double refillPerSecond, LongSupplier nanoClock) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1");
        }
        if (refillPerSecond <= 0) {
            throw new IllegalArgumentException("Refill rate must be positive");
        }
        if (nanoClock == null) {
            throw new IllegalArgumentException("nanoClock cannot be null");
        }

        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.nanoClock = nanoClock;
        this.availableTokens = capacity;
        this.lastRefillTimeNanos = nanoClock.getAsLong();
    }

    public synchronized boolean tryAcquire(int permits) {
        if (permits < 1) {
            throw new IllegalArgumentException("Permits must be at least 1");
        }

        if (permits > capacity) {
            return false;
        }

        refill();

        if (availableTokens >= permits) {
            availableTokens -= permits;
            return true;
        }

        return false;
    }

    private void refill() {
        long now = nanoClock.getAsLong();
        long elapsedNanos = now - lastRefillTimeNanos;

        if (elapsedNanos > 0) {
            lastRefillTimeNanos = now;
            double newlyGenerated = (elapsedNanos / 1_000_000_000.0) * refillPerSecond;
            availableTokens = Math.min(capacity, availableTokens + newlyGenerated);
        } else if (elapsedNanos < 0) {
            // Clock went backwards, just reset the baseline safely
            lastRefillTimeNanos = now;
        }
    }
}
