# P06: Merge intervals

Topic: sorting, edge cases

Implement `javareview.p06.Intervals.merge`.

```java
public record Interval(int start, int end) {}   // provided; half-open [start, end)
public static java.util.List<Interval> merge(java.util.List<Interval> intervals)
```
Return the union as a list of non-overlapping intervals sorted by start. Overlapping **and touching** intervals merge
(`[1,3)` and `[3,5)` become `[1,5)`). Empty intervals (`start == end`) are dropped. An interval with `start > end`
throws IllegalArgumentException. Works for the full `int` range, including `Integer.MIN_VALUE` and
`Integer.MAX_VALUE`. The input list must not be modified.
