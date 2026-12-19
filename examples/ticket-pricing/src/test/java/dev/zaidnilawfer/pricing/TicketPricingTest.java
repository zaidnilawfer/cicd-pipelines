package dev.zaidnilawfer.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TicketPricingTest {

    private static final LocalDate ORDER = LocalDate.of(2026, 12, 1);
    private final TicketPricing pricing = new TicketPricing();

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    @Test
    @DisplayName("no discount for a small order close to the event")
    void noDiscount() {
        Quote quote = pricing.quote(money("2500.00"), 2, ORDER, ORDER.plusDays(5));

        assertEquals(money("5000.00"), quote.subtotal());
        assertEquals(money("0.00"), quote.discountAmount());
        assertEquals(money("5000.00"), quote.total());
    }

    @ParameterizedTest(name = "qty={0}, days={1} -> rate {2}")
    @CsvSource({
        "1,  0,  0",
        "9,  29, 0",
        "10, 0,  0.10",     // bulk only
        "1,  30, 0.15",     // early bird only
        "10, 30, 0.20",     // 0.25 combined, capped at 0.20
        "50, 90, 0.20",
    })
    @DisplayName("discount rate for quantity and days before event")
    void discountRate(int quantity, long days, String expected) {
        assertEquals(0, money(expected).compareTo(pricing.discountRate(quantity, days)));
    }

    @Test
    @DisplayName("combined discounts are capped and totals are exact")
    void cappedCombinedDiscount() {
        Quote quote = pricing.quote(money("1000.00"), 10, ORDER, ORDER.plusDays(45));

        assertEquals(money("10000.00"), quote.subtotal());
        assertEquals(money("2000.00"), quote.discountAmount());
        assertEquals(money("8000.00"), quote.total());
    }

    @Test
    @DisplayName("small amounts keep two-decimal precision")
    void roundsHalfEven() {
        // 10 x 0.05 = 0.50; bulk 10% of 0.50 = 0.050 -> 0.05
        Quote quote = pricing.quote(money("0.05"), 10, ORDER, ORDER.plusDays(1));

        assertEquals(money("0.05"), quote.discountAmount()); // bulk 10% of 0.50
        assertEquals(money("0.45"), quote.total());
    }

    @Test
    @DisplayName("custom policies change thresholds")
    void customPolicy() {
        PricingPolicy policy = new PricingPolicy(2, money("0.05"), 7, money("0.05"), money("0.50"));
        Quote quote = new TicketPricing(policy).quote(money("100"), 2, ORDER, ORDER.plusDays(7));

        assertEquals(money("20.00"), quote.discountAmount());
        assertEquals(money("180.00"), quote.total());
    }

    @Test
    void rejectsInvalidOrders() {
        assertThrows(IllegalArgumentException.class,
                () -> pricing.quote(money("0"), 1, ORDER, ORDER));
        assertThrows(IllegalArgumentException.class,
                () -> pricing.quote(money("10"), 0, ORDER, ORDER));
        assertThrows(IllegalArgumentException.class,
                () -> pricing.quote(money("10"), 1, ORDER, ORDER.minusDays(1)));
        assertThrows(NullPointerException.class,
                () -> pricing.quote(null, 1, ORDER, ORDER));
    }

    @Test
    void rejectsInvalidPolicies() {
        assertThrows(IllegalArgumentException.class,
                () -> new PricingPolicy(0, money("0.1"), 1, money("0.1"), money("0.2")));
        assertThrows(IllegalArgumentException.class,
                () -> new PricingPolicy(1, money("1.5"), 1, money("0.1"), money("0.2")));
        assertThrows(IllegalArgumentException.class,
                () -> new PricingPolicy(1, money("0.1"), -1, money("0.1"), money("0.2")));
        assertThrows(IllegalArgumentException.class,
                () -> new PricingPolicy(1, money("0.1"), 1, null, money("0.2")));
    }
}
