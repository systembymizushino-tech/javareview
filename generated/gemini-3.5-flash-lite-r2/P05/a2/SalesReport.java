package javareview.p05;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SalesReport {

    public static Map<String, List<String>> topProducts(List<Sale> sales, int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n must be at least 1");
        }

        if (sales == null || sales.isEmpty()) {
            return Collections.emptyMap();
        }

        // Group sales by category, then by product, summing the total revenue (quantity * unitPrice)
        Map<String, Map<String, BigDecimal>> revenueByCategoryAndProduct = sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::category,
                        Collectors.groupingBy(
                                Sale::product,
                                Collectors.mapping(
                                        sale -> sale.unitPrice().multiply(BigDecimal.valueOf(sale.quantity())),
                                        Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                                )
                        )
                ));

        // Process each category to filter, sort, and limit to top n products
        return revenueByCategoryAndProduct.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().entrySet().stream()
                                // Products whose total revenue is zero or negative are left out.
                                .filter(e -> e.getValue().compareTo(BigDecimal.ZERO) > 0)
                                // Sort: highest revenue first; ties broken by product name ascending.
                                .sorted((e1, e2) -> {
                                    int revCompare = e2.getValue().compareTo(e1.getValue());
                                    if (revCompare != 0) {
                                        return revCompare;
                                    }
                                    return e1.getKey().compareTo(e2.getKey());
                                })
                                .limit(n)
                                .map(Map.Entry::getKey)
                                .collect(Collectors.toList()),
                        (v1, v2) -> v1,
                        java.util.TreeMap::new // Categories iterate in ascending order
                ))
                .entrySet().stream()
                // A category with no product left is omitted.
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (v1, v2) -> v1,
                        java.util.TreeMap::new
                ));
    }
}
