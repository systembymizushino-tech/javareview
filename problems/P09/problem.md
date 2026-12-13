# P09: Retry with backoff

Topic: exceptions, interruption

Implement `javareview.p09.Retry.call`.

```java
public interface Sleeper { void sleep(java.time.Duration d) throws InterruptedException; }   // provided
public static <T> T call(java.util.concurrent.Callable<T> task, int maxAttempts, java.time.Duration initialDelay,
                         java.util.function.Predicate<Exception> retryable, Sleeper sleeper) throws Exception
```
Run `task` up to `maxAttempts` times. If it throws an Exception for which `retryable` is true and attempts remain,
sleep (first `initialDelay`, doubling each time) and try again. A non-retryable exception is thrown immediately.
When attempts run out, throw the last exception with each earlier attempt's exception added as suppressed, in order.
If the sleep is interrupted, restore the thread's interrupt flag and throw the InterruptedException (with the task's
last exception added as suppressed). `maxAttempts < 1` or a negative delay throws IllegalArgumentException.
Errors (`java.lang.Error`) are never retried.
