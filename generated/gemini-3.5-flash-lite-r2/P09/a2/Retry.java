package javareview.p09;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

public class Retry {

    public static <T> T call(Callable<T> task,
                             int maxAttempts,
                             Duration initialDelay,
                             Predicate<Exception> retryable,
                             Sleeper sleeper) throws Exception {

        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        if (initialDelay == null || initialDelay.isNegative()) {
            throw new IllegalArgumentException("initialDelay cannot be null or negative");
        }
        if (task == null) {
            throw new IllegalArgumentException("task cannot be null");
        }
        if (retryable == null) {
            throw new IllegalArgumentException("retryable cannot be null");
        }
        if (sleeper == null) {
            throw new IllegalArgumentException("sleeper cannot be null");
        }

        List<Exception> suppressedExceptions = new ArrayList<>();
        Duration currentDelay = initialDelay;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return task.call();
            } catch (Error e) {
                throw e;
            } catch (Exception e) {
                if (attempt == maxAttempts || !retryable.test(e)) {
                    for (Exception suppressed : suppressedExceptions) {
                        e.addSuppressed(suppressed);
                    }
                    throw e;
                }

                suppressedExceptions.add(e);

                try {
                    sleeper.sleep(currentDelay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    ie.addSuppressed(e);
                    throw ie;
                }

                // Double the delay for the next attempt, preventing overflow issues by capping or just multiplying
                currentDelay = currentDelay.multipliedBy(2);
            }
        }

        // Should not reach here due to the loop structure, but just in case:
        return null;
    }
}
