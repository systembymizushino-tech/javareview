# P05: Top products per category

Topic: streams, BigDecimal

Implement `javareview.p05.SalesReport.topProducts`.

```java
public record Sale(String category, String product, int quantity, java.math.BigDecimal unitPrice) {} // provided
public static java.util.Map<String, java.util.List<String>> topProducts(java.util.List<Sale> sales, int n)
```
Revenue of a sale is `quantity * unitPrice`; quantity may be negative (a return). For each category, total revenue
per product, then return the names of the `n` products with the highest revenue, highest first; ties are broken by
product name ascending. Products whose total revenue is zero or negative are left out. The map iterates categories in
ascending order; a category with no product left is omitted. `n < 1` throws IllegalArgumentException.
The input list must not be modified.
