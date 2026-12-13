package javareview.p09;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

public class Retry {

    public static <T> T call(
            Callable<T> task,
            int maxAttempts,
            Duration initialDelay,
            Predicate<Exception> retryable,
            Sleeper sleeper
    ) throws Exception {
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        if (initialDelay == null || initialDelay.isNegative()) {
            throw new IllegalArgumentException("initialDelay cannot be null or negative");
        }

        Exception lastException = null;
        Duration currentDelay = initialDelay;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return task.call();
            } catch (Error e) {
                // Errors are never retried
                throw e;
            } catch (Exception e) {
                lastException = e;

                // Check if we should retry: must have attempts remaining and exception must be retryable
                boolean hasMoreAttempts = attempt < maxAttempts;
                if (!hasMoreAttempts || !retryable.test(e)) {
                    // Add all suppressed exceptions from previous attempts in order
                    // (lastException already accumulates them or we attach them now)
                    throw lastException;
                }

                // Try to sleep before next attempt
                try {
                    sleeper.sleep(currentDelay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    ie.addSuppressed(lastException);
                    throw ie;
                }

                // Double the delay for the next iteration
                currentDelay = currentDelay.multipliedBy(2);
            }
        }

        // Fallback, should not be reached normally
        throw lastException;
    }
}
