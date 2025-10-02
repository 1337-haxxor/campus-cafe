package edu.youruniversity.cafe.data;

import edu.youruniversity.cafe.model.Beverage;
import edu.youruniversity.cafe.model.Food;
import edu.youruniversity.cafe.model.Product;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

/**
 * Stores the cafe's menu and supplies products on demand.
 */
public class Menu {
    private final ArrayList<MenuItem> items = new ArrayList<>();

    public Menu() {
        seedDefaultItems();
    }

    public ArrayList<String> getCategories() {
        ArrayList<String> categories = new ArrayList<>();
        for (MenuItem item : items) {
            if (!categories.contains(item.category)) {
                categories.add(item.category);
            }
        }
        return categories;
    }

    public ArrayList<MenuItemView> getItemsByCategory(final String category) {
        ArrayList<MenuItemView> views = new ArrayList<>();
        for (MenuItem item : items) {
            if (item.category.equals(category)) {
                views.add(item.toView());
            }
        }
        return views;
    }

    public boolean hasCode(final String code) {
        if (code == null) {
            return false;
        }
        String normalized = normalize(code);
        for (MenuItem item : items) {
            if (item.code.equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    public Product createProduct(final String code) {
        String normalized = normalize(code);
        for (MenuItem item : items) {
            if (item.code.equals(normalized)) {
                return item.createProduct();
            }
        }
        throw new IllegalArgumentException("Unknown menu code: " + code);
    }

    private void seedDefaultItems() {
        register("Beverages", "B1", new Beverage("BEV-001", "Drip Coffee", new BigDecimal("2.50")));
        register("Beverages", "B2", new Beverage("BEV-002", "Cold Brew", new BigDecimal("3.00")));
        register("Beverages", "B3", new Beverage("BEV-003", "Chai Latte", new BigDecimal("3.75")));

        register("Food", "F1", new Food("FOOD-001", "Breakfast Sandwich", new BigDecimal("4.95")));
        register("Food", "F2", new Food("FOOD-002", "Veggie Wrap", new BigDecimal("5.75")));
        register("Food", "F3", new Food("FOOD-003", "Chocolate Muffin", new BigDecimal("2.85")));
    }

    private void register(final String category, final String code, final Product sample) {
        String normalizedCode = normalize(code);
        for (MenuItem existing : items) {
            if (existing.code.equals(normalizedCode)) {
                throw new IllegalStateException("Duplicate menu code: " + code);
            }
        }
        items.add(new MenuItem(category, normalizedCode, sample));
    }

    private String normalize(final String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private static final class MenuItem {
        private final String category;
        private final String code;
        private final Product sample;
        private final String displayName;
        private final BigDecimal previewPrice;

        private MenuItem(final String category, final String code, final Product sample) {
            this.category = Objects.requireNonNull(category, "category");
            this.code = Objects.requireNonNull(code, "code");
            this.sample = Objects.requireNonNull(sample, "sample");
            this.displayName = sample.getName();
            this.previewPrice = sample.price();
        }

        private Product createProduct() {
            return sample.copy();
        }

        private MenuItemView toView() {
            return new MenuItemView(category, code, displayName, previewPrice);
        }
    }

    public static final class MenuItemView {
        private final String category;
        private final String code;
        private final String name;
        private final BigDecimal previewPrice;

        private MenuItemView(final String category, final String code, final String name,
                final BigDecimal previewPrice) {
            this.category = category;
            this.code = code;
            this.name = name;
            this.previewPrice = previewPrice;
        }

        public String category() {
            return category;
        }

        public String code() {
            return code;
        }

        public String name() {
            return name;
        }

        public BigDecimal previewPrice() {
            return previewPrice;
        }

        public String prettyPrice() {
            return NumberFormat.getCurrencyInstance(Locale.US).format(previewPrice);
        }
    }
}
