package javareview.bench;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.openjdk.jmh.annotations.*;

/**
 * Sum of squares of the even numbers in a list, four ways. The question is what boxing costs:
 * List<Integer> + Stream<Integer> unboxes and re-boxes; int[] + IntStream or a loop does not.
 * Run with -prof gc to see bytes allocated per operation.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class BoxingBench {
    @Param({"100000"})
    int size;

    List<Integer> boxed;
    int[] primitive;

    @Setup
    public void setup() {
        Random r = new Random(7);
        primitive = new int[size];
        boxed = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            primitive[i] = r.nextInt(1000);   // above the Integer cache (-128..127): boxing really allocates
            boxed.add(primitive[i]);
        }
    }

    @Benchmark
    public long boxedStreamMapToBoxed() {                  // Integer -> Long objects on every map step
        return boxed.stream().filter(x -> x % 2 == 0).map(x -> (long) x * x).reduce(0L, Long::sum);
    }

    @Benchmark
    public long boxedStreamMapToLong() {                   // unbox once, then stay primitive
        return boxed.stream().filter(x -> x % 2 == 0).mapToLong(x -> (long) x * x).sum();
    }

    @Benchmark
    public long intStream() {
        return IntStream.of(primitive).filter(x -> x % 2 == 0).mapToLong(x -> (long) x * x).sum();
    }

    @Benchmark
    public long loop() {
        long sum = 0;
        for (int x : primitive) if (x % 2 == 0) sum += (long) x * x;
        return sum;
    }

    @Benchmark
    public long loopBranchless() {                         // same result, no data-dependent branch
        long sum = 0;
        for (int x : primitive) sum += (long) x * x * (1 - (x & 1));
        return sum;
    }

    @Benchmark
    public long loopSortedInput() {                        // same branch, but predictable: input sorted by parity
        long sum = 0;
        for (int x : byParity) if (x % 2 == 0) sum += (long) x * x;
        return sum;
    }

    int[] byParity;

    @Setup
    public void setupSorted() {
        byParity = IntStream.of(primitive).boxed().sorted((a, b) -> Integer.compare(a & 1, b & 1))
                .mapToInt(Integer::intValue).toArray();
    }
}
