package dev.zaidnilawfer.pricing;

import java.math.BigDecimal;

/** The result of pricing an order. All amounts are rounded to 2 decimals. */
public record Quote(
        int quantity,
        BigDecimal subtotal,
        BigDecimal discountRate,
        BigDecimal discountAmount,
        BigDecimal total) {
}
