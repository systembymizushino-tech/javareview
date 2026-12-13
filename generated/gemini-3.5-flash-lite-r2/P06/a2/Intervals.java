package javareview.p06;

import java.util.ArrayList;
import java.util.List;

public class Intervals {

    public static List<Interval> merge(List<Interval> intervals) {
        if (intervals == null) {
            return new ArrayList<>();
        }

        List<Interval> validIntervals = new ArrayList<>();
        for (Interval interval : intervals) {
            if (interval.start() > interval.end()) {
                throw new IllegalArgumentException("Interval start cannot be greater than end: " + interval);
            }
            if (interval.start() == interval.end()) {
                continue;
            }
            validIntervals.add(interval);
        }

        if (validIntervals.isEmpty()) {
            return new ArrayList<>();
        }

        validIntervals.sort((a, b) -> {
            int cmp = Integer.compare(a.start(), b.start());
            if (cmp != 0) {
                return cmp;
            }
            return Integer.compare(a.end(), b.end());
        });

        List<Interval> result = new ArrayList<>();
        int currentStart = validIntervals.get(0).start();
        int currentEnd = validIntervals.get(0).end();

        for (int i = 1; i < validIntervals.size(); i++) {
            Interval next = validIntervals.get(i);
            
            // Check if next interval overlaps or touches current.
            // Touching means next.start == current.End.
            // We also need to be careful with potential integer overflow if we did arithmetic,
            // but standard comparisons handle it safely:
            // next.start <= currentEnd covers overlapping and touching (e.g., [1,3) and [3,5) -> 3 <= 3).
            // However, we must ensure no overflow issues when comparing or if ends could wrap (though end >= start).
            // Since next.start <= currentEnd handles touching/overlapping when sorted by start, 
            // let's verify with Integer range limits.
            // If currentEnd is Integer.MAX_VALUE, next.start could be <= MAX_VALUE.
            if (next.start() <= currentEnd) {
                // Merge by taking the maximum end.
                // We use a safe max comparison to avoid overflow if we were adding, but here we just take max.
                if (next.end() > currentEnd) {
                    currentEnd = next.end();
                }
            } else {
                result.add(new Interval(currentStart, currentEnd));
                currentStart = next.start();
                currentEnd = next.end();
            }
        }
        result.add(new Interval(currentStart, currentEnd));

        return result;
    }
}
