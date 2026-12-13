# P04: Token bucket rate limiter

Topic: concurrency, time, numeric edge cases

Implement `javareview.p04.TokenBucket`, thread-safe.

```java
public TokenBucket(long capacity, double refillPerSecond, java.util.function.LongSupplier nanoClock)
public boolean tryAcquire(int permits)
```
The bucket starts full. Tokens refill continuously at `refillPerSecond`, based on `nanoClock` (nanoseconds, like
`System.nanoTime`, may start at any value including negative), and never exceed `capacity`. `tryAcquire` takes
`permits` tokens and returns true if enough are available, otherwise takes nothing and returns false.
`capacity < 1`, `refillPerSecond <= 0` or `permits < 1` throw IllegalArgumentException. Requests for more than
`capacity` permits always return false. Fractional tokens accumulate (at 0.5 tokens/s, one token is available
after 2 s).
