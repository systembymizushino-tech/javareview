package javareview.p06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Intervals {
    private Intervals() {}

    public static List<Interval> merge(List<Interval> intervals) {
        List<Interval> sorted = new ArrayList<>();
        for (Interval i : intervals) {
            if (i.start() > i.end()) throw new IllegalArgumentException("start > end: " + i);
            if (i.start() < i.end()) sorted.add(i);
        }
        sorted.sort(Comparator.comparingInt(Interval::start));   // no subtraction: safe for the full int range
        List<Interval> out = new ArrayList<>();
        for (Interval i : sorted) {
            if (!out.isEmpty() && i.start() <= out.get(out.size() - 1).end()) {
                Interval last = out.remove(out.size() - 1);
                out.add(new Interval(last.start(), Math.max(last.end(), i.end())));
            } else {
                out.add(i);
            }
        }
        return out;
    }
}
