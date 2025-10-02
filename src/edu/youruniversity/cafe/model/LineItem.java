package edu.youruniversity.cafe.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Represents a single entry on an order.
 */
public final class LineItem {
    private Product product;
    private int quantity;

    public LineItem(final Product product, final int quantity) {
        setProduct(product);
        setQuantity(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(final Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(final int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.quantity = quantity;
    }

    public BigDecimal lineTotal() {
        return product.price()
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof LineItem other)) {
            return false;
        }
        return Objects.equals(product, other.product) && quantity == other.quantity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(product, quantity);
    }
}
