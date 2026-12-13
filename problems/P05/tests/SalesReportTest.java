package javareview.p05;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SalesReportTest {
    static Sale s(String c, String p, int q, String price) { return new Sale(c, p, q, new BigDecimal(price)); }

    @Test void topNPerCategoryByRevenue() {
        List<Sale> sales = List.of(s("audio", "speaker", 2, "50.00"), s("audio", "headset", 1, "80.00"),
                s("audio", "cable", 10, "1.00"), s("audio", "speaker", 1, "50.00"), s("video", "camera", 1, "300"));
        Map<String, List<String>> r = SalesReport.topProducts(sales, 2);
        assertEquals(List.of("audio", "video"), new ArrayList<>(r.keySet()));
        assertEquals(List.of("speaker", "headset"), r.get("audio"));
        assertEquals(List.of("camera"), r.get("video"));
    }

    @Test void tiesBrokenByNameAndBigDecimalScaleIgnored() {
        // 10.0 and 10.00 are equal revenue: compareTo, not equals
        List<Sale> sales = List.of(s("x", "beta", 1, "10.0"), s("x", "alpha", 2, "5.00"), s("x", "gamma", 1, "9.99"));
        assertEquals(List.of("alpha", "beta"), SalesReport.topProducts(sales, 2).get("x"));
    }

    @Test void manyTiesComeOutInNameOrder() {
        // with only two tied names a hash map may return them sorted by luck; twenty cannot all be
        List<Sale> sales = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (int k = 0; k < 20; k++) { String n = "item" + (char) ('t' - k) + k; names.add(n); sales.add(s("x", n, 1, "7")); }
        java.util.Collections.sort(names);
        assertEquals(names.subList(0, 15), SalesReport.topProducts(sales, 15).get("x"));
    }

    @Test void returnsReduceRevenueAndNonPositiveProductsAreDropped() {
        List<Sale> sales = List.of(s("x", "a", 3, "10"), s("x", "a", -3, "10"), s("x", "b", 1, "1"),
                s("y", "c", -1, "5"));
        Map<String, List<String>> r = SalesReport.topProducts(sales, 5);
        assertEquals(List.of("b"), r.get("x"));
        assertFalse(r.containsKey("y"));
    }

    @Test void categoriesInAscendingOrderAndInputUntouched() {
        List<Sale> sales = new ArrayList<>(List.of(s("zeta", "p", 1, "1"), s("alpha", "q", 1, "1"), s("mid", "r", 1, "1")));
        List<Sale> copy = List.copyOf(sales);
        assertEquals(List.of("alpha", "mid", "zeta"), new ArrayList<>(SalesReport.topProducts(sales, 1).keySet()));
        assertEquals(copy, sales);
    }

    @Test void exactArithmetic() {
        // 0.1 * 3 must equal 0.3 exactly, otherwise double-based solutions misorder these
        List<Sale> sales = List.of(s("x", "a", 3, "0.1"), s("x", "b", 1, "0.3"));
        assertEquals(List.of("a", "b"), SalesReport.topProducts(sales, 2).get("x"));
    }

    @Test void rejectsBadN() {
        assertThrows(IllegalArgumentException.class, () -> SalesReport.topProducts(List.of(), 0));
        assertTrue(SalesReport.topProducts(List.of(), 3).isEmpty());
    }
}
