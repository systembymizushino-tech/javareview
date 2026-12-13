package javareview.p06;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Intervals {

    public static List<Interval> merge(List<Interval> intervals) {
        if (intervals == null || intervals.isEmpty()) {
            return Collections.emptyList();
        }

        List<Interval> validIntervals = new ArrayList<>();
        for (Interval interval : intervals) {
            if (interval.start() > interval.end()) {
                throw new IllegalArgumentException("Interval start cannot be greater than end: " + interval);
            }
            if (interval.start() == interval.end()) {
                continue; // drop empty intervals
            }
            validIntervals.add(interval);
        }

        if (validIntervals.isEmpty()) {
            return Collections.emptyList();
        }

        // Sort by start using Long comparison to avoid integer overflow issues
        validIntervals.sort(Comparator.comparingLong(Interval::start));

        List<Interval> result = new ArrayList<>();
        long currentStart = validIntervals.get(0).start();
        long currentEnd = validIntervals.get(0).end();

        for (int i = 1; i < validIntervals.size(); i++) {
            Interval next = validIntervals.get(i);
            long nextStart = next.start();
            long nextEnd = next.end();

            // Overlapping or touching intervals (using <= because intervals are half-open [start, end))
            if (nextStart <= currentEnd) {
                currentEnd = Math.max(currentEnd, nextEnd);
            } else {
                result.add(new Interval((int) currentStart, (int) currentEnd));
                currentStart = nextStart;
                currentEnd = nextEnd;
            }
        }
        result.add(new Interval((int) currentStart, (int) currentEnd));

        return result;
    }
}
