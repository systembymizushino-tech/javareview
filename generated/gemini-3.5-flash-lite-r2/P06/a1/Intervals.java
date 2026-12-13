package javareview.p06;

import java.util.ArrayList;
import java.util.List;

public class Intervals {

    public static List<Interval> merge(List<Interval> intervals) {
        if (intervals == null || intervals.isEmpty()) {
            return new ArrayList<>();
        }

        List<Interval> validIntervals = new ArrayList<>();
        for (Interval interval : intervals) {
            if (interval.start() > interval.end()) {
                throw new IllegalArgumentException("Interval start cannot be greater than end: " + interval);
            }
            if (interval.start() == interval.end()) {
                continue; // Drop empty intervals
            }
            validIntervals.add(interval);
        }

        if (validIntervals.isEmpty()) {
            return new ArrayList<>();
        }

        // Sort by start using Long comparison to prevent overflow during subtraction,
        // and sort by end descending if starts are equal to group overlapping/touching intervals cleanly.
        validIntervals.sort((a, b) -> {
            int cmp = Integer.compare(a.start(), b.start());
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(b.end(), a.end());
        });

        List<Interval> merged = new ArrayList<>();
        int currentStart = validIntervals.get(0).start();
        int currentEnd = validIntervals.get(0).end();

        for (int i = 1; i < validIntervals.size(); i++) {
            Interval next = validIntervals.get(i);

            // Check for overlap or touching.
            // Touching means next.start == currentEnd.
            // Since we need to handle full int range safely, we check if next.start <= currentEnd.
            // However, we must be careful with integer overflow if we did arithmetic.
            // Using standard comparison: next.start < currentEnd means strict overlap.
            // next.start == currentEnd means touching.
            // What if currentEnd is Integer.MAX_VALUE? If currentEnd == MAX_VALUE, next.start can at most be MAX_VALUE.
            // To avoid overflow issues, we can compare:
            // next.start <= currentEnd
            // Special care: if currentEnd is MAX_VALUE, next.start <= MAX_VALUE is always true.
            // Wait, is it possible that next.start < currentEnd or next.start == currentEnd?
            // Let's use standard integer comparisons:
            if (next.start() < currentEnd || next.start() == currentEnd) {
                // Merge by taking the max of the ends.
                // We must be careful if currentEnd is MAX_VALUE or close to it, but Math.max works correctly for ints.
                if (next.end() > currentEnd) {
                    currentEnd = next.end();
                }
            } else {
                merged.add(new Interval(currentStart, currentEnd));
                currentStart = next.start();
                currentEnd = next.end();
            }
        }
        merged.add(new Interval(currentStart, currentEnd));

        return merged;
    }
}
