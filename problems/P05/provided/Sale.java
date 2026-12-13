package javareview.p05;

import java.math.BigDecimal;

public record Sale(String category, String product, int quantity, BigDecimal unitPrice) {}
