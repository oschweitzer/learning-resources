import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Module 6: exceptions, null and Optional.
 * Run: java java/exercises/Ex05Errors.java
 */
public class Ex05Errors {

    /** A checked exception: callers must catch it or declare it with `throws`. */
    static class InsufficientStockException extends Exception {
        InsufficientStockException(String sku, int requested, int available) {
            super("cannot reserve " + requested + " x " + sku + ", only " + available + " left");
        }
    }

    /**
     * Task 1. Reserve qty units of sku by decrementing the stock map.
     * - qty <= 0 or an unknown sku is a programming error: throw IllegalArgumentException (unchecked).
     * - Not enough stock is an expected business case: throw InsufficientStockException (checked).
     * TS reflex: the `throws` clause is part of the signature and the compiler enforces it.
     */
    static void reserve(Map<String, Integer> stock, String sku, int qty) throws InsufficientStockException {
        if (qty <= 0) throw new IllegalArgumentException("qty must be positive: " + qty);
        Integer available = stock.get(sku);
        if (available == null) throw new IllegalArgumentException("unknown sku: " + sku);
        if (available < qty) throw new InsufficientStockException(sku, qty, available);
        stock.put(sku, available - qty);
    }

    /** Logs when it opens and closes. Do not edit. */
    record Resource(String name, List<String> log) implements AutoCloseable {
        Resource {
            log.add("open " + name);
        }

        @Override
        public void close() {
            log.add("close " + name);
        }
    }

    /**
     * Task 2. Open Resource "a" then Resource "b" in ONE try-with-resources statement,
     * add "work" to the log inside the block, then, if fail is true, throw
     * IllegalStateException("boom") from inside the block.
     * Watch the close order in the checks, and note that close still runs on failure.
     * TS reflex: this replaces try/finally cleanup (and is what `using` in TS 5.2 copied).
     */
    static void useTwo(List<String> log, boolean fail) {
        try (var a = new Resource("a", log); var b = new Resource("b", log)) {
            log.add("work");
            if (fail) throw new IllegalStateException("boom");
        } // closed in reverse order: b, then a
    }

    record Address(String city) {}

    /** A user may have no address: the accessor returns an Optional instead of null. */
    record User(String name, Address addressOrNull) {
        Optional<Address> address() {
            return Optional.ofNullable(addressOrNull);
        }
    }

    static Optional<User> findUser(Map<String, User> users, String id) {
        return Optional.ofNullable(users.get(id));
    }

    /**
     * Task 3. Return the user's city in upper case, or "UNKNOWN" when the user,
     * the address or the city is missing. No `if`, no null check: chain Optional calls.
     * TS reflex: you would write users[id]?.address?.city?.toUpperCase() ?? "UNKNOWN".
     * Hint: map when the function returns a plain value, flatMap when it returns an Optional.
     */
    static String cityOf(Map<String, User> users, String id) {
        return findUser(users, id)
                .flatMap(User::address) // address() already returns an Optional
                .map(Address::city)     // map wraps a null result into an empty Optional
                .map(String::toUpperCase)
                .orElse("UNKNOWN");
    }

    /**
     * Task 4. Parse a TCP port. Return Optional.empty() for null, non-numeric input,
     * or a value outside 1..65535.
     * TS reflex: parseInt("80abc") returns 80 in JS. Integer.parseInt throws NumberFormatException.
     */
    static Optional<Integer> parsePort(String raw) {
        if (raw == null) return Optional.empty();
        try {
            int port = Integer.parseInt(raw.strip());
            return port >= 1 && port <= 65535 ? Optional.of(port) : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    public static void main(String[] args) {
        Check.task("1 reserve", () -> {
            Map<String, Integer> stock = new HashMap<>(Map.of("BOOK", 3));
            reserve(stock, "BOOK", 2);
            Check.eq(1, stock.get("BOOK"));
            Check.throwsA(InsufficientStockException.class, () -> reserve(stock, "BOOK", 5));
            Check.throwsA(IllegalArgumentException.class, () -> reserve(stock, "PEN", 1));
            Check.throwsA(IllegalArgumentException.class, () -> reserve(stock, "BOOK", 0));
            Check.eq(1, stock.get("BOOK"));
        });
        Check.task("2 try-with-resources", () -> {
            List<String> ok = new ArrayList<>();
            useTwo(ok, false);
            Check.eq(List.of("open a", "open b", "work", "close b", "close a"), ok);
            List<String> failed = new ArrayList<>();
            Check.throwsA(IllegalStateException.class, () -> useTwo(failed, true));
            Check.eq(List.of("open a", "open b", "work", "close b", "close a"), failed);
        });
        Check.task("3 cityOf", () -> {
            Map<String, User> users = Map.of(
                    "u1", new User("Ada", new Address("London")),
                    "u2", new User("Linus", null),
                    "u3", new User("Grace", new Address(null)));
            Check.eq("LONDON", cityOf(users, "u1"));
            Check.eq("UNKNOWN", cityOf(users, "u2"));
            Check.eq("UNKNOWN", cityOf(users, "u3"));
            Check.eq("UNKNOWN", cityOf(users, "nobody"));
        });
        Check.task("4 parsePort", () -> {
            Check.eq(Optional.of(8080), parsePort("8080"));
            Check.eq(Optional.of(443), parsePort(" 443 "));
            Check.eq(Optional.empty(), parsePort("80abc"));
            Check.eq(Optional.empty(), parsePort("70000"));
            Check.eq(Optional.empty(), parsePort(null));
        });
        Check.summary();
    }
}
