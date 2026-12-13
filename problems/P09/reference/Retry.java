package javareview.p09;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Predicate;

public final class Retry {
    private Retry() {}

    public static <T> T call(Callable<T> task, int maxAttempts, Duration initialDelay,
                             Predicate<Exception> retryable, Sleeper sleeper) throws Exception {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(retryable, "retryable");
        Objects.requireNonNull(sleeper, "sleeper");
        if (maxAttempts < 1) throw new IllegalArgumentException("maxAttempts must be at least 1");
        if (initialDelay.isNegative()) throw new IllegalArgumentException("negative delay");
        List<Exception> earlier = new ArrayList<>();
        Duration delay = initialDelay;
        for (int attempt = 1; ; attempt++) {
            try {
                return task.call();                    // Errors propagate untouched: never retried
            } catch (Exception e) {
                boolean retry = retryable.test(e);    // evaluated once: the predicate may have side effects
                if (!retry) throw e;
                if (attempt == maxAttempts) {
                    earlier.forEach(e::addSuppressed);
                    throw e;
                }
                earlier.add(e);
                try {
                    sleeper.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    ie.addSuppressed(e);
                    throw ie;
                }
                delay = delay.multipliedBy(2);
            }
        }
    }
}
