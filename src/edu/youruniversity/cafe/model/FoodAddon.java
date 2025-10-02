package edu.youruniversity.cafe.model;

import java.math.BigDecimal;

/**
 * Available add-ons that can be applied to food items.
 */
public enum FoodAddon {
    EXTRA_CHEESE("Extra Cheese", new BigDecimal("0.75")),
    GLUTEN_FREE_WRAP("Gluten-Free Wrap", new BigDecimal("1.00")),
    AVOCADO_SPREAD("Avocado Spread", new BigDecimal("1.25"));

    private final String label;
    private final BigDecimal surcharge;

    FoodAddon(final String label, final BigDecimal surcharge) {
        this.label = label;
        this.surcharge = surcharge;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getSurcharge() {
        return surcharge;
    }

    @Override
    public String toString() {
        return label;
    }
}
