package edu.youruniversity.cafe.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Represents a product that can be ordered from the cafe menu.
 */
public abstract class Product {
    private String id;
    private String name;
    private BigDecimal basePrice;

    protected Product(final String id, final String name, final BigDecimal basePrice) {
        setId(id);
        setName(name);
        setBasePrice(basePrice);
    }

    protected Product(final Product other) {
        this(other.id, other.name, other.basePrice);
    }

    public String getId() {
        return id;
    }

    public final void setId(final String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product id must not be blank");
        }
        this.id = id.trim();
    }

    public String getName() {
        return name;
    }

    public final void setName(final String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        this.name = name.trim();
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public final void setBasePrice(final BigDecimal basePrice) {
        if (basePrice == null) {
            throw new IllegalArgumentException("Base price must not be null");
        }
        if (basePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Base price must be zero or positive");
        }
        this.basePrice = basePrice.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns a formatted display name used for menu presentation.
     * Subclasses may override to append configuration details.
     *
     * @return display-friendly name
     */
    public String getDisplayName() {
        return getName();
    }

    /**
     * Calculates the price for this product with any subclass specific adjustments.
     *
     * @return price as a {@link BigDecimal}
     */
    public abstract BigDecimal price();

    /**
     * Creates a deep copy of this product.
     *
     * @return a new {@link Product} instance with the same state
     */
    public abstract Product copy();

    @Override
    public String toString() {
        return getDisplayName() + " - $" + price();
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        final Product other = (Product) obj;
        return Objects.equals(id, other.id) && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}
