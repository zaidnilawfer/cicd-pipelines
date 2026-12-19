# ticket-pricing

A small Java 17 library that prices ticket orders with bulk and early-bird
discounts, capped at a combined maximum. Money uses `BigDecimal` with
half-even rounding. It's the example target for the reusable
[Maven workflow](../../.github/workflows/reusable-maven-ci.yml).

```bash
mvn verify   # compile, test, JaCoCo report, fail if line coverage < 90%
open target/site/jacoco/index.html
```
