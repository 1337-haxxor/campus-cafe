package edu.youruniversity.cafe.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Food product supporting optional add-ons that apply surcharges.
 */
public class Food extends Product {
    private ArrayList<FoodAddon> addOns;

    public Food(final String id, final String name, final BigDecimal basePrice) {
        this(id, name, basePrice, new ArrayList<>());
    }

    public Food(final String id, final String name, final BigDecimal basePrice,
            final ArrayList<FoodAddon> addOns) {
        super(id, name, basePrice);
        setAddOns(addOns);
    }

    public Food(final Food other) {
        super(other);
        this.addOns = new ArrayList<>(other.addOns);
    }

    public ArrayList<FoodAddon> getAddOns() {
        return new ArrayList<>(addOns);
    }

    public final void setAddOns(final ArrayList<FoodAddon> addOns) {
        if (addOns == null) {
            throw new IllegalArgumentException("Add-ons must not be null");
        }
        this.addOns = new ArrayList<>();
        for (FoodAddon addOn : addOns) {
            if (addOn == null) {
                throw new IllegalArgumentException("Add-ons cannot contain null values");
            }
            if (!this.addOns.contains(addOn)) {
                this.addOns.add(addOn);
            }
        }
    }

    @Override
    public BigDecimal price() {
        BigDecimal total = getBasePrice();
        for (FoodAddon addOn : addOns) {
            total = total.add(addOn.getSurcharge());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Product copy() {
        return new Food(this);
    }

    @Override
    public String getDisplayName() {
        if (addOns.isEmpty()) {
            return getName();
        }
        StringBuilder builder = new StringBuilder(getName());
        builder.append(" with ");
        for (int i = 0; i < addOns.size(); i++) {
            builder.append(addOns.get(i).getLabel());
            if (i < addOns.size() - 1) {
                builder.append(", ");
            }
        }
        return builder.toString();
    }

    @Override
    public boolean equals(final Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        if (!(obj instanceof Food)) {
            return false;
        }
        Food other = (Food) obj;
        return Objects.equals(addOns, other.addOns);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), addOns);
    }
}
