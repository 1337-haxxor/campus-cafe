package edu.youruniversity.cafe.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

/**
 * Represents a customer's order comprised of line items.
 */
public class Order {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.0725");

    private final ArrayList<LineItem> lineItems = new ArrayList<>();

    public void addItem(final Product product, final int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        for (LineItem item : lineItems) {
            if (item.getProduct().equals(product)) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        lineItems.add(new LineItem(product.copy(), quantity));
    }

    public ArrayList<LineItem> viewItems() {
        return new ArrayList<>(lineItems);
    }

    public boolean isEmpty() {
        return lineItems.isEmpty();
    }

    public BigDecimal subtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (LineItem item : lineItems) {
            subtotal = subtotal.add(item.lineTotal());
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal tax() {
        return subtotal().multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal total() {
        return subtotal().add(tax()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTaxRate() {
        return TAX_RATE;
    }

    public void clear() {
        lineItems.clear();
    }
}
