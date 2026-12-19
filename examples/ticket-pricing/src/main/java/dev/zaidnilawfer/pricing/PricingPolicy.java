package dev.zaidnilawfer.pricing;

import java.math.BigDecimal;

/**
 * Discount rules, kept separate from the calculator so they can be
 * changed per event or loaded from configuration.
 *
 * @param bulkThreshold       minimum quantity for the bulk discount
 * @param bulkDiscount        bulk discount as a fraction, e.g. 0.10
 * @param earlyBirdDays       minimum days before the event for early-bird pricing
 * @param earlyBirdDiscount   early-bird discount as a fraction, e.g. 0.15
 * @param maxCombinedDiscount cap on the combined discount, e.g. 0.20
 */
public record PricingPolicy(
        int bulkThreshold,
        BigDecimal bulkDiscount,
        int earlyBirdDays,
        BigDecimal earlyBirdDiscount,
        BigDecimal maxCombinedDiscount) {

    public static final PricingPolicy DEFAULT = new PricingPolicy(
            10, new BigDecimal("0.10"),
            30, new BigDecimal("0.15"),
            new BigDecimal("0.20"));

    public PricingPolicy {
        if (bulkThreshold < 1) {
            throw new IllegalArgumentException("bulkThreshold must be at least 1");
        }
        if (earlyBirdDays < 0) {
            throw new IllegalArgumentException("earlyBirdDays must not be negative");
        }
        requireFraction("bulkDiscount", bulkDiscount);
        requireFraction("earlyBirdDiscount", earlyBirdDiscount);
        requireFraction("maxCombinedDiscount", maxCombinedDiscount);
    }

    private static void requireFraction(String name, BigDecimal value) {
        if (value == null || value.signum() < 0 || value.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(name + " must be between 0 and 1");
        }
    }
}
