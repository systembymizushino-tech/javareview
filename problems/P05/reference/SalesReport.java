package javareview.p05;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class SalesReport {
    private SalesReport() {}

    public static Map<String, List<String>> topProducts(List<Sale> sales, int n) {
        if (n < 1) throw new IllegalArgumentException("n must be at least 1");
        Map<String, Map<String, BigDecimal>> revenue = sales.stream().collect(Collectors.groupingBy(
                Sale::category, TreeMap::new,
                Collectors.groupingBy(Sale::product, Collectors.reducing(BigDecimal.ZERO,
                        s -> s.unitPrice().multiply(BigDecimal.valueOf(s.quantity())), BigDecimal::add))));
        Map<String, List<String>> out = new TreeMap<>();
        revenue.forEach((category, products) -> {
            List<String> top = products.entrySet().stream()
                    .filter(e -> e.getValue().signum() > 0)
                    .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder())
                            .thenComparing(Map.Entry.comparingByKey()))
                    .limit(n)
                    .map(Map.Entry::getKey)
                    .toList();
            if (!top.isEmpty()) out.put(category, top);
        });
        return out;
    }
}
