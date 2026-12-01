import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Capstone: a small order-processing domain that mixes records, sealed types,
 * pattern matching, streams, Optional, checked exceptions and collections.
 * Run: java java/exercises/Ex09Capstone.java
 * Amounts are in cents (long). Never use double for money.
 */
public class Ex09Capstone {

    record Customer(String id, String name) {}

    record Line(String sku, int qty, long unitCents) {}

    record Order(String id, String customerId, List<Line> lines) {}

    /** Discount rules, modelled as a closed hierarchy. */
    sealed interface Discount permits Percent, Fixed, FreeItem {}

    /** Takes `percent` % off the subtotal (integer maths, rounded down). */
    record Percent(int percent) implements Discount {}

    /** Takes a fixed amount off, but never below zero. */
    record Fixed(long cents) implements Discount {}

    /** One unit of `sku` is free if the order contains it, otherwise no effect. */
    record FreeItem(String sku) implements Discount {}

    static class InvalidOrderException extends Exception {
        InvalidOrderException(String orderId, String reason) {
            super("order " + orderId + " rejected: " + reason);
        }
    }

    /**
     * Task 1. Validate an order and return its customer.
     * Throw InvalidOrderException when the customer is unknown, the order has no lines,
     * or a line has qty <= 0 or unitCents < 0.
     */
    static Customer validate(Order order, Map<String, Customer> customers) throws InvalidOrderException {
        Customer customer = customers.get(order.customerId());
        if (customer == null) throw new InvalidOrderException(order.id(), "unknown customer " + order.customerId());
        if (order.lines().isEmpty()) throw new InvalidOrderException(order.id(), "no lines");
        for (Line line : order.lines()) {
            if (line.qty() <= 0 || line.unitCents() < 0) throw new InvalidOrderException(order.id(), "bad line " + line);
        }
        return customer;
    }

    /** Task 2. Sum qty * unitCents over the lines, with a stream. */
    static long subtotal(Order order) {
        return order.lines().stream().mapToLong(l -> l.qty() * l.unitCents()).sum();
    }

    /**
     * Task 3. Return the total after applying ONE discount, with an exhaustive switch.
     * For FreeItem, find the line with that sku (stream, filter, findFirst gives an Optional)
     * and subtract its unit price, or nothing when the sku is absent.
     */
    static long applyDiscount(Order order, Discount discount) {
        long subtotal = subtotal(order);
        return switch (discount) {
            case Percent(int p) -> subtotal - subtotal * p / 100;
            case Fixed(long cents) -> Math.max(0, subtotal - cents);
            case FreeItem(String sku) -> subtotal - order.lines().stream()
                    .filter(l -> l.sku().equals(sku))
                    .findFirst()
                    .map(Line::unitCents)
                    .orElse(0L);
        };
    }

    /**
     * Task 4. The customer gets the best single discount: return the lowest total among
     * all discounts, or the subtotal when there are none.
     */
    static long bestTotal(Order order, List<Discount> discounts) {
        return discounts.stream()
                .mapToLong(d -> applyDiscount(order, d))
                .min()
                .orElse(subtotal(order)); // OptionalLong: empty when there are no discounts
    }

    record Report(Map<String, Long> revenueByCustomerName, List<String> rejectedOrderIds) {}

    /**
     * Task 5. Build the report: for each valid order, add bestTotal to its customer's
     * revenue (keyed by customer name, names sorted). Invalid orders are skipped and their
     * ids listed in rejectedOrderIds, in input order.
     * Note: a checked exception cannot escape a lambda passed to a stream, so a plain
     * for loop with try/catch is the honest choice here.
     */
    static Report report(List<Order> orders, Map<String, Customer> customers, List<Discount> discounts) {
        Map<String, Long> revenue = new TreeMap<>();
        List<String> rejected = new ArrayList<>();
        for (Order order : orders) {
            try {
                Customer customer = validate(order, customers);
                revenue.merge(customer.name(), bestTotal(order, discounts), Long::sum);
            } catch (InvalidOrderException e) {
                rejected.add(order.id());
            }
        }
        return new Report(revenue, List.copyOf(rejected));
    }

    static final Map<String, Customer> CUSTOMERS = Map.of(
            "c1", new Customer("c1", "Ada"),
            "c2", new Customer("c2", "Grace"));

    static final Order BOOKS = new Order("o1", "c1", List.of(new Line("BOOK", 2, 2500), new Line("PEN", 3, 200)));
    static final Order LAPTOP = new Order("o2", "c2", List.of(new Line("LAPTOP", 1, 120_000)));
    static final Order MORE_PENS = new Order("o3", "c1", List.of(new Line("PEN", 10, 200)));
    static final Order GHOST = new Order("o4", "c9", List.of(new Line("PEN", 1, 200)));
    static final Order EMPTY = new Order("o5", "c2", List.of());
    static final Order NEGATIVE = new Order("o6", "c2", List.of(new Line("PEN", -1, 200)));

    public static void main(String[] args) {
        List<Discount> discounts = List.of(new Percent(10), new Fixed(1000), new FreeItem("BOOK"));
        Check.task("1 validate", () -> {
            Check.eq(CUSTOMERS.get("c1"), validate(BOOKS, CUSTOMERS));
            Check.throwsA(InvalidOrderException.class, () -> validate(GHOST, CUSTOMERS));
            Check.throwsA(InvalidOrderException.class, () -> validate(EMPTY, CUSTOMERS));
            Check.throwsA(InvalidOrderException.class, () -> validate(NEGATIVE, CUSTOMERS));
        });
        Check.task("2 subtotal", () -> {
            Check.eq(5600L, subtotal(BOOKS));
            Check.eq(120_000L, subtotal(LAPTOP));
        });
        Check.task("3 applyDiscount", () -> {
            Check.eq(5040L, applyDiscount(BOOKS, new Percent(10)));
            Check.eq(4600L, applyDiscount(BOOKS, new Fixed(1000)));
            Check.eq(0L, applyDiscount(BOOKS, new Fixed(10_000)));
            Check.eq(3100L, applyDiscount(BOOKS, new FreeItem("BOOK")));
            Check.eq(5600L, applyDiscount(BOOKS, new FreeItem("MUG")));
        });
        Check.task("4 bestTotal", () -> {
            Check.eq(3100L, bestTotal(BOOKS, discounts));
            Check.eq(108_000L, bestTotal(LAPTOP, discounts));
            Check.eq(5600L, bestTotal(BOOKS, List.of()));
        });
        Check.task("5 report", () -> {
            var report = report(List.of(BOOKS, LAPTOP, GHOST, MORE_PENS, EMPTY, NEGATIVE), CUSTOMERS, discounts);
            // Ada: 3100 (o1) + 1000 (o3: 2000 minus the 1000 fixed discount). Grace: 108000 (o2).
            Check.eq(Map.of("Ada", 4100L, "Grace", 108_000L), report.revenueByCustomerName());
            Check.eq(List.of("Ada", "Grace"), List.copyOf(report.revenueByCustomerName().keySet()));
            Check.eq(List.of("o4", "o5", "o6"), report.rejectedOrderIds());
        });
        Check.summary();
    }
}
