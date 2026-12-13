package javareview.p06;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class IntervalsTest {
    static Interval i(int a, int b) { return new Interval(a, b); }

    @Test void mergesOverlappingAndSorts() {
        assertEquals(List.of(i(1, 6), i(8, 10)), Intervals.merge(List.of(i(8, 10), i(1, 3), i(2, 6))));
    }

    @Test void touchingIntervalsMerge() {
        assertEquals(List.of(i(1, 5)), Intervals.merge(List.of(i(3, 5), i(1, 3))));
    }

    @Test void containedIntervalDoesNotShrinkTheOuterOne() {
        assertEquals(List.of(i(1, 10)), Intervals.merge(List.of(i(1, 10), i(2, 3), i(4, 5))));
    }

    @Test void emptyIntervalsDropped() {
        assertEquals(List.of(i(1, 2)), Intervals.merge(List.of(i(5, 5), i(1, 2), i(0, 0))));
        assertEquals(List.of(), Intervals.merge(List.of()));
        assertEquals(List.of(), Intervals.merge(List.of(i(3, 3))));
    }

    @Test void emptyIntervalInsideAGapDoesNotBridgeIt() {
        assertEquals(List.of(i(1, 3), i(4, 6)), Intervals.merge(List.of(i(1, 3), i(3, 3), i(4, 6))));
    }

    @Test void fullIntRange() {
        // a comparator written as a.start - b.start overflows here
        List<Interval> in = List.of(i(Integer.MAX_VALUE - 1, Integer.MAX_VALUE), i(Integer.MIN_VALUE, Integer.MIN_VALUE + 1), i(0, 1));
        assertEquals(List.of(i(Integer.MIN_VALUE, Integer.MIN_VALUE + 1), i(0, 1), i(Integer.MAX_VALUE - 1, Integer.MAX_VALUE)),
                Intervals.merge(in));
        assertEquals(List.of(i(Integer.MIN_VALUE, Integer.MAX_VALUE)),
                Intervals.merge(List.of(i(0, Integer.MAX_VALUE), i(Integer.MIN_VALUE, 0))));
    }

    @Test void inputUntouchedAndInvalidRejected() {
        List<Interval> in = new ArrayList<>(List.of(i(5, 6), i(1, 2)));
        Intervals.merge(in);
        assertEquals(List.of(i(5, 6), i(1, 2)), in);
        assertThrows(IllegalArgumentException.class, () -> Intervals.merge(List.of(i(3, 1))));
    }
}
