package javareview.p05;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class SalesReport {

    public static Map<String, List<String>> topProducts(List<Sale> sales, int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n must be at least 1");
        }
        if (sales == null || sales.isEmpty()) {
            return Collections.emptyMap();
        }

        // 1. Group sales by category, then by product, and sum up the revenues
        // Map<Category, Map<Product, TotalRevenue>>
        Map<String, Map<String, BigDecimal>> categoryProductRevenue = sales.stream()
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

        // 2. Process each category to filter, sort, and limit products, keeping categories sorted alphabetically via TreeMap
        Map<String, List<String>> result = new TreeMap<>();

        for (var categoryEntry : categoryProductRevenue.entrySet()) {
            String category = categoryEntry.getKey();
            Map<String, BigDecimal> productRevenues = categoryEntry.getValue();

            List<String> topNProducts = productRevenues.entrySet().stream()
                    // Products whose total revenue is zero or negative are left out
                    .filter(entry -> entry.getValue().compareTo(BigDecimal.ZERO) > 0)
                    // Sort by revenue descending, then by product name ascending
                    .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder())
                            .thenComparing(Map.Entry.comparingByKey()))
                    .limit(n)
                    .map(Map.Entry::getKey)
                    .toList();

            // A category with no product left is omitted
            if (!topNProducts.isEmpty()) {
                result.put(category, topNProducts);
            }
        }

        return result;
    }
}
