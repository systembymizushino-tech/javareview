# JavaReview: AI-Generated Java Solutions, Tested and Reviewed

Ten Java 21 problems covering OOP design, generics, streams, exception handling and concurrency, each with a precise
spec, my reference solution and a JUnit 5 test suite including concurrency stress tests. AI-generated solutions are
compiled, run against the tests, and then read in full, because tests and review find different defects.

Built with an AI coding assistant; every number below was produced by running the code.

## Results (gemini-3.5-flash-lite, 3 attempts per problem)

- **23 of 30 solutions pass every test.** Review found **7 distinct defects in 8 solutions**, including one in a
  solution that passes every test ([full review](reviews/gemini-3.5-flash-lite.md)).
- **The defect the tests could not see:** P02 a1 puts every transfer behind a bank-wide lock, silently serialising
  a design that promises per-account locking. It passes all 6 tests.
- **Concurrency was the model's strongest area:** all 6 solutions to the bank and blocking-buffer problems used lock
  ordering and `notifyAll` correctly. Failures clustered in explicit but slightly unusual rules (mid-publish
  semantics in an event bus, suppressed exceptions in retry, malformed CSV quotes).
- **Comments are not evidence:** two defects sit beside comments that discuss or claim the correct behaviour, and in
  one CSV parser an abandoned draft left in the code reads the whole input before the real parser runs.
- **Round 1 was a harness artifact.** Asking for code inside JSON made the model put whole files on one line, so the
  first `//` comment hid the rest: 10 of 30 failed to compile for that reason alone. Fixed and regenerated
  ([details](reviews/round1-json-harness.md)).

## How good are the tests?

`tools/validate.py` checks every reference solution passes (67 tests) and that each of **20 mutants**, a reference
with one classic mistake planted, fails at least one test. Examples: locking accounts in argument order (deadlock),
`notify` instead of `notifyAll`, `if` instead of `while` around `wait()`, a subtraction comparator that overflows,
truncating fractional refill, closing the caller's Reader, dropping the interrupt flag.

The first run caught 18 of 20. The two misses were real gaps in my tests: the buffer stress test never checked that
the buffer stayed within capacity, and the tie-breaking test had only two tied names, which a hash map happened to
return in order. Both tests were strengthened; 20 of 20 are now caught, and the concurrency results were stable over
repeated runs.

## Benchmark: what boxing costs, and what cost more

`bench/javareview/bench/BoxingBench.java` (JMH 1.37, `-prof gc`, 100,000 random ints, sum of squares of the even
ones). Numbers from a 2-core cloud VM; raw output in `bench/results/`.

| Variant | Time per call | Allocated per call |
|---|---|---|
| `List<Integer>` stream, mapped to `Long` objects | 938 µs | 2,389,502 B |
| `List<Integer>` stream, `mapToLong` | 668 µs | 310 B |
| `IntStream` over `int[]` | 488 µs | 291 B |
| `for` loop over `int[]` | 392 µs | 3 B |
| same loop, input sorted by parity | **49 µs** | 0 B |
| branchless loop | **21 µs** | 0 B |

Boxing every element allocates 2.4 MB per call and costs about 2.4x against the loop. But on random data the
largest cost was not boxing: `x % 2 == 0` is unpredictable, and the same loop on input ordered by parity (same work,
predictable branch) runs 8x faster. The branchless version is faster still, probably also helped by the JIT
vectorising it.

## Run it

Needs JDK 21 and Python 3.10+. `fetch_jars.bat` / `python tools/fetch_jars.py` downloads JUnit 5 and JMH from Maven
Central into `lib/`, verifying each SHA-1.

```
python tools/run.py all                                  # every reference solution
python tools/validate.py                                 # references pass, all 20 mutants fail
python tools/run.py P02 path/to/solution_dir             # test one solution
python tools/generate.py --attempts 3 --tag r3           # ask Gemini (GEMINI_API_KEY in .env)
python tools/evaluate.py generated/<model>-r3
```

## Layout

```
problems/PNN/    problem.md, provided/ (types given to the solver), reference/, tests/, mutants/
generated/       model solutions per round with results.json (r1-json is the invalid round)
reviews/         per-solution review and the round 1 note
bench/           JMH benchmark and results
tools/           runner, validator, mutant maker, generator, evaluator, jar fetcher
```
