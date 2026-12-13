package javareview.p05;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SalesReport {

    public static Map<String, List<String>> topProducts(List<Sale> sales, int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n must be at least 1");
        }

        if (sales == null) {
            return Map.of();
        }

        // Group sales by category, then by product, summing the revenue (quantity * unitPrice)
        Map<String, Map<String, BigDecimal>> revenueByCategoryAndProduct = sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::category,
                        Collectors.groupingBy(
                                Sale::product,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        sale -> sale.unitPrice().multiply(BigDecimal.valueOf(sale.quantity())),
                                        BigDecimal::add
                                )
                        )
                ));

        // For each category, filter out products with revenue <= 0, sort by revenue desc then product asc, and limit to n
        return revenueByCategoryAndProduct.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().entrySet().stream()
                                .filter(e -> e.getValue().compareTo(BigDecimal.ZERO) > 0)
                                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder())
                                        .thenComparing(Map.Entry.comparingByKey()))
                                .limit(n)
                                .map(Map.Entry::getKey)
                                .collect(Collectors.toList()),
                        (v1, v2) -> v1,
                        java.util.TreeMap::new
                ))
                .entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (v1, v2) -> v1,
                        java.util.TreeMap::new
                ));
    }
}
