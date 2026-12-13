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
            Sleeper sleeper) throws Exception {

        if (maxAttempts < 1) {
            throw new IllegalArgumentException("maxAttempts must be at least 1");
        }
        if (initialDelay == null || initialDelay.isNegative()) {
            throw new IllegalArgumentException("initialDelay cannot be negative or null");
        }
        if (task == null || retryable == null || sleeper == null) {
            throw new IllegalArgumentException("task, retryable, and sleeper must not be null");
        }

        Exception lastException = null;
        Duration currentDelay = initialDelay;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return task.call();
            } catch (Error e) {
                throw e;
            } catch (Exception e) {
                lastException = e;

                boolean isLastAttempt = (attempt == maxAttempts);
                boolean isRetryable = retryable.test(e);

                if (isLastAttempt || !isRetryable) {
                    throw lastException;
                }

                try {
                    sleeper.sleep(currentDelay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    ie.addSuppressed(lastException);
                    throw ie;
                }

                // Double the delay for the next attempt
                currentDelay = currentDelay.multipliedBy(2);
            }
        }

        // Fallback, should generally not be reached due to loop structure
        throw lastException;
    }
}
