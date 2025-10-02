package edu.youruniversity.cafe.model;

import java.math.BigDecimal;

/**
 * Represents available beverage sizes and their associated price multipliers.
 */
public enum Size {
    SMALL(new BigDecimal("0.90")),
    MEDIUM(BigDecimal.ONE),
    LARGE(new BigDecimal("1.25"));

    private final BigDecimal multiplier;

    Size(final BigDecimal multiplier) {
        this.multiplier = multiplier;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }
}
