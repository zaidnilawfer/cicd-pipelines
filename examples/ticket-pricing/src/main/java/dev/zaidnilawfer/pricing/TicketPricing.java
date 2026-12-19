package dev.zaidnilawfer.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Calculates order totals for event tickets.
 *
 * <p>Money is handled with {@link BigDecimal} and banker's rounding
 * ({@link RoundingMode#HALF_EVEN}). {@code double} cannot represent values
 * like 0.10 exactly, which makes totals drift by a cent.
 */
public final class TicketPricing {

    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;

    private final PricingPolicy policy;

    public TicketPricing(PricingPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    public TicketPricing() {
        this(PricingPolicy.DEFAULT);
    }

    /**
     * Price an order.
     *
     * @param unitPrice price of one ticket, must be positive
     * @param quantity  number of tickets, must be at least 1
     * @param orderDate date the order is placed
     * @param eventDate date of the event, must not be before the order date
     */
    public Quote quote(BigDecimal unitPrice, int quantity, LocalDate orderDate, LocalDate eventDate) {
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(orderDate, "orderDate");
        Objects.requireNonNull(eventDate, "eventDate");
        if (unitPrice.signum() <= 0) {
            throw new IllegalArgumentException("unitPrice must be positive");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1");
        }
        if (eventDate.isBefore(orderDate)) {
            throw new IllegalArgumentException("cannot order tickets for a past event");
        }

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal rate = discountRate(quantity, ChronoUnit.DAYS.between(orderDate, eventDate));
        BigDecimal discount = subtotal.multiply(rate).setScale(MONEY_SCALE, ROUNDING);
        BigDecimal roundedSubtotal = subtotal.setScale(MONEY_SCALE, ROUNDING);

        return new Quote(quantity, roundedSubtotal, rate, discount, roundedSubtotal.subtract(discount));
    }

    /** Discounts add up but never exceed the policy's combined cap. */
    BigDecimal discountRate(int quantity, long daysBeforeEvent) {
        BigDecimal rate = BigDecimal.ZERO;
        if (quantity >= policy.bulkThreshold()) {
            rate = rate.add(policy.bulkDiscount());
        }
        if (daysBeforeEvent >= policy.earlyBirdDays()) {
            rate = rate.add(policy.earlyBirdDiscount());
        }
        return rate.min(policy.maxCombinedDiscount());
    }
}
