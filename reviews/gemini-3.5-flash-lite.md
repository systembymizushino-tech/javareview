# Review: 30 AI-generated Java solutions (gemini-3.5-flash-lite, round 2)

Run 2026-12-13, 3 attempts per problem at temperature 0.7, plain-text replies (round 1 used JSON output and was
invalidated by it: [round1-json-harness.md](round1-json-harness.md)). Every solution was compiled and run against the
JUnit suite, and then read in full, including the ones that passed.

## Result

**23 of 30 pass every test; all 30 compile.** Reading the code found 7 distinct defects in 8 solutions,
including one in a solution that passes every test.

| Problem | Tests | Defects found in review |
|---|---|---|
| P01 LRU cache | 3/3 pass | none (all three use `LinkedHashMap` in access order, the idiomatic answer) |
| P02 Bank transfers | 3/3 pass | **a1 serialises every transfer behind a bank-wide lock** (requirement violated, tests pass) |
| P03 Bounded buffer | 3/3 pass | none |
| P04 Token bucket | 3/3 pass | none |
| P05 Top products | 3/3 pass | none |
| P06 Merge intervals | 3/3 pass | none |
| P07 CSV parser | 1/3 pass | a3 leaves an abandoned draft that consumes the input; a2 never implements the "text after closing quote" rule |
| P08 Event bus | 0/3 pass | unsubscribe acts mid-publish (3/3); catches `Throwable` (3/3); unsubscribed handlers never removed (a1, a2) |
| P09 Retry | 1/3 pass | earlier failures not attached as suppressed (a1, a3); a1's comment says they are |
| P10 Word count | 3/3 pass | minor: `shutdown()` lets remaining slices keep running after a failure |

## Defects, with the feedback I would give the author

**1. P02 a1: global lock in a design that promises per-account locking.**
`transfer` takes `totalLock` before the two account locks, so no two transfers ever run at the same time and the
per-account locks do nothing. The spec says transfers between unrelated accounts must run in parallel.
*Feedback:* remove `totalLock` from `transfer`; `total()` already takes every account lock in index order, which is
enough for a consistent snapshot. *Why the tests missed it:* the parallelism test can only detect locking on the
`Bank` object itself; a private global lock looks identical from outside without timing measurements. This is the
case for code review over tests.

**2. P07 a3: an abandoned draft that eats the input.** The method opens with a `while (true)` loop whose comments
think aloud ("Reader doesn't have unread... let's use a PushbackReader") and which reads to end of stream, then calls
the real parser on the exhausted Reader. Every call returns an empty list. *Feedback:* delete the first loop; the
second implementation is close to correct.

**3. P07 a2: a rule argued about in comments but never implemented.** Around line 107 the comments debate whether
`"abc"d` is legal ("Wait: ...") and the code falls through without throwing. *Feedback:* after a closing quote,
the only legal characters are a comma, a line break or end of input; anything else should throw `CsvException`.

**4. P08 (3 of 3): unsubscribing takes effect in the middle of a publish.** All three mark a subscription inactive
and skip it in the running loop; the spec says changes apply from the next publish. This is a common convention in
other event buses, which probably explains why all three attempts made the same choice, but the written spec was
explicit. *Feedback:* iterate over a snapshot taken at the start of `publish`.

**5. P08 (3 of 3): `catch (Throwable t)`.** The spec records RuntimeExceptions. Catching `Throwable` also swallows
`Error`s such as `OutOfMemoryError` or a failing `assert`, and the bus keeps running in a broken state.
*Feedback:* catch `RuntimeException`; let errors propagate. Not covered by the tests.

**6. P08 a1, a2: unsubscribed handlers are never removed.** `unsubscribe` only sets a flag, so a long-lived bus with
short-lived subscribers grows without bound and every publish walks dead entries. *Feedback:* remove the entry (a3
does). Not covered by the tests.

**7. P09 a1, a3: earlier failures are dropped.** When attempts run out, the last exception is thrown without the
earlier ones attached as suppressed, which loses the history needed to debug intermittent failures. In a1 the comment
directly above the `throw` says "lastException already accumulates them or we attach them now"; neither happens.

## Patterns

- **Concurrency was the strongest area, not the weakest.** All 6 solutions to P02 and P03 avoided deadlock, used
  lock ordering or `notifyAll` correctly and passed the stress tests; the planted mutants for those problems
  (lock in argument order, `notify`, `if` instead of `while`) were never reproduced.
- **The failures cluster in rules with an explicit, slightly unusual requirement**: mid-publish semantics,
  suppressed exceptions, malformed-quote handling. The model followed a familiar convention or simply dropped the
  clause.
- **Comments are not evidence.** Two defects (P07 a2, P09 a1) sit next to comments that discuss or claim the
  correct behaviour. In P07 a3 the comments are a draft of reasoning that was left in the code and still executes.
- **Tests and review find different things.** Tests caught 4 of the 7 defects; review found the other 3 (P02 a1's
  global lock, `catch (Throwable)`, the unremoved handlers), and P02 a1 passed every test.
