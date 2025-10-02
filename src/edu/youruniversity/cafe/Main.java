package edu.youruniversity.cafe;

import edu.youruniversity.cafe.data.Menu;
import edu.youruniversity.cafe.data.Menu.MenuItemView;
import edu.youruniversity.cafe.model.Beverage;
import edu.youruniversity.cafe.model.Food;
import edu.youruniversity.cafe.model.FoodAddon;
import edu.youruniversity.cafe.model.LineItem;
import edu.youruniversity.cafe.model.Order;
import edu.youruniversity.cafe.model.Product;
import edu.youruniversity.cafe.model.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

/**
 * Console entry point for the Campus Cafe POS application.
 */
public final class Main {
    private static final Locale LOCALE = Locale.US;
    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(LOCALE);

    private Main() {
        // Utility class
    }

    public static void main(final String[] args) {
        final Menu menu = new Menu();
        Order order = new Order();
        BigDecimal totalSales = BigDecimal.ZERO;

        System.out.println("Welcome to the Campus Café POS!");
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu(menu);
                final String input = prompt(scanner,
                        "Enter an item code to add, C to checkout, or Q to quit: ");
                if (input.isBlank()) {
                    continue;
                }
                final String normalized = input.trim().toUpperCase(Locale.ROOT);
                if ("C".equals(normalized)) {
                    if (order.isEmpty()) {
                        System.out.println("Your order is empty. Add something before checking out.");
                    } else {
                        printReceipt(order);
                        totalSales = totalSales.add(order.total());
                        order.clear();
                        System.out.println("Start a new order whenever you're ready.\n");
                    }
                } else if ("Q".equals(normalized)) {
                    if (!order.isEmpty()) {
                        final String confirm = prompt(scanner,
                                "You have an open order. Checkout before leaving? (Y/N): ");
                        if (confirm.trim().equalsIgnoreCase("Y")) {
                            printReceipt(order);
                            totalSales = totalSales.add(order.total());
                            order.clear();
                        }
                    }
                    running = false;
                } else if (!menu.hasCode(normalized)) {
                    System.out.println("Unknown code. Please try again.\n");
                } else {
                    final Product product = menu.createProduct(normalized);
                    customizeIfNeeded(scanner, product);
                    final int quantity = promptForQuantity(scanner);
                    order.addItem(product, quantity);
                    System.out.printf("Added %d x %s to your order.%n%n", quantity,
                            product.getDisplayName());
                }
            }
        }
        if (totalSales.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Session summary: total sales " + formatCurrency(totalSales));
        }
        System.out.println("Thanks for visiting the Campus Café! Goodbye.");
    }

    private static void printMenu(final Menu menu) {
        System.out.println();
        System.out.println("========== MENU ==========");
        for (String category : menu.getCategories()) {
            System.out.println(category.toUpperCase(LOCALE));
            for (MenuItemView item : menu.getItemsByCategory(category)) {
                System.out.printf("  %-3s %-28s %s%n", item.code(), item.name(), item.prettyPrice());
            }
            System.out.println();
        }
    }

    private static String prompt(final Scanner scanner, final String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private static void customizeIfNeeded(final Scanner scanner, final Product product) {
        if (Beverage.class.isInstance(product)) {
            final Beverage beverage = Beverage.class.cast(product);
            beverage.setSize(promptForSize(scanner));
        } else if (Food.class.isInstance(product)) {
            final Food food = Food.class.cast(product);
            food.setAddOns(promptForAddOns(scanner));
        }
    }

    private static Size promptForSize(final Scanner scanner) {
        while (true) {
            System.out.println("Choose a size:");
            for (Size size : Size.values()) {
                System.out.printf("  %s (%s)%n", size.name().charAt(0), formatSizeLabel(size));
            }
            final String input = prompt(scanner, "Enter S, M, or L: ").trim().toUpperCase(Locale.ROOT);
            if (input.isBlank()) {
                continue;
            }
            final char ch = input.charAt(0);
            for (Size size : Size.values()) {
                if (size.name().charAt(0) == ch) {
                    return size;
                }
            }
            System.out.println("Invalid size. Please try again.\n");
        }
    }

    private static String formatSizeLabel(final Size size) {
        final String name = size.name().toLowerCase(Locale.ROOT);
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }

    private static ArrayList<FoodAddon> promptForAddOns(final Scanner scanner) {
        final FoodAddon[] addOns = FoodAddon.values();
        if (addOns.length == 0) {
            return new ArrayList<>();
        }
        while (true) {
            System.out.println("Available add-ons (enter numbers separated by commas, or 0 for none):");
            for (int i = 0; i < addOns.length; i++) {
                System.out.printf("  %d) %s (+%s)%n", i + 1, addOns[i].getLabel(),
                        formatCurrency(addOns[i].getSurcharge()));
            }
            final String input = prompt(scanner, "Selection: ").trim();
            if (input.isBlank() || input.equals("0")) {
                return new ArrayList<>();
            }
            final String[] tokens = input.split(",");
            final ArrayList<FoodAddon> selected = new ArrayList<>();
            boolean valid = true;
            for (String token : tokens) {
                final String trimmed = token.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    final int index = Integer.parseInt(trimmed) - 1;
                    if (index < 0 || index >= addOns.length) {
                        System.out.println("Invalid add-on selection: " + trimmed);
                        valid = false;
                        break;
                    }
                    FoodAddon choice = addOns[index];
                    if (!selected.contains(choice)) {
                        selected.add(choice);
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("Invalid number: " + trimmed);
                    valid = false;
                    break;
                }
            }
            if (valid) {
                return selected;
            }
            System.out.println("Let's try that again.\n");
        }
    }

    private static int promptForQuantity(final Scanner scanner) {
        while (true) {
            final String input = prompt(scanner, "Quantity: ").trim();
            try {
                final int quantity = Integer.parseInt(input);
                if (quantity <= 0) {
                    System.out.println("Quantity must be positive.\n");
                    continue;
                }
                return quantity;
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a whole number.\n");
            }
        }
    }

    private static void printReceipt(final Order order) {
        System.out.println();
        System.out.println("========== RECEIPT ==========");
        for (LineItem item : order.viewItems()) {
            final Product product = item.getProduct();
            final BigDecimal unitPrice = product.price();
            final BigDecimal lineTotal = item.lineTotal();
            System.out.printf("%-3d x %-28s %10s%n", item.getQuantity(), product.getDisplayName(),
                    formatCurrency(lineTotal));
            System.out.printf("      @ %s each%n", formatCurrency(unitPrice));
        }
        System.out.println("------------------------------");
        final BigDecimal subtotal = order.subtotal();
        final BigDecimal tax = order.tax();
        final BigDecimal total = order.total();
        final BigDecimal taxPercentage = order.getTaxRate().multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        System.out.printf("Subtotal: %20s%n", formatCurrency(subtotal));
        System.out.printf("Tax (%s%%): %18s%n", taxPercentage.toPlainString(), formatCurrency(tax));
        System.out.printf("Total: %23s%n", formatCurrency(total));
        System.out.println("==============================\n");
    }

    private static String formatCurrency(final BigDecimal amount) {
        return CURRENCY.format(amount);
    }
}
