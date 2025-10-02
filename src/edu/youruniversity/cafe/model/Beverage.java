package edu.youruniversity.cafe.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Beverage product supporting configurable sizes.
 */
public class Beverage extends Product {
    private Size size;

    public Beverage(final String id, final String name, final BigDecimal basePrice, final Size size) {
        super(id, name, basePrice);
        setSize(size);
    }

    public Beverage(final String id, final String name, final BigDecimal basePrice) {
        this(id, name, basePrice, Size.MEDIUM);
    }

    public Beverage(final Beverage other) {
        super(other);
        this.size = other.size;
    }

    public Size getSize() {
        return size;
    }

    public final void setSize(final Size size) {
        if (size == null) {
            throw new IllegalArgumentException("Size must not be null");
        }
        this.size = size;
    }

    @Override
    public BigDecimal price() {
        return getBasePrice()
                .multiply(size.getMultiplier())
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Product copy() {
        return new Beverage(this);
    }

    @Override
    public String getDisplayName() {
        return getName() + " (" + size.name().substring(0, 1) + size.name().substring(1).toLowerCase() + ")";
    }

    @Override
    public boolean equals(final Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        if (!(obj instanceof Beverage other)) {
            return false;
        }
        return Objects.equals(size, other.size);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), size);
    }
}
