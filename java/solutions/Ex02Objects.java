import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Module 3: classes, interfaces and the object model.
 * Run: java java/exercises/Ex02Objects.java
 */
public class Ex02Objects {

    /**
     * Task 1. A bank account with private state.
     * - The constructor rejects a null or blank id with IllegalArgumentException.
     * - deposit and withdraw reject amounts <= 0 with IllegalArgumentException.
     * - withdraw throws IllegalStateException when the balance is too low.
     * TS reflex: `private` here is enforced by the compiler and the JVM, not only by tooling.
     */
    static final class Account {
        private final String id;
        private long balanceCents;

        Account(String id) {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("id is required");
            this.id = id;
        }

        void deposit(long cents) {
            requirePositive(cents);
            balanceCents += cents;
        }

        void withdraw(long cents) {
            requirePositive(cents);
            if (cents > balanceCents) throw new IllegalStateException("insufficient funds on " + id);
            balanceCents -= cents;
        }

        long balanceCents() {
            return balanceCents;
        }

        private static void requirePositive(long cents) {
            if (cents <= 0) throw new IllegalArgumentException("amount must be positive: " + cents);
        }
    }

    /**
     * Task 2. Implement the default method: price plus VAT, in cents, using integer maths.
     * priceWithVat(20) on a 1000 cent item returns 1200.
     * Priced has a single abstract method, so a lambda can implement it.
     */
    interface Priced {
        long priceCents();

        default long priceWithVat(int ratePercent) {
            return priceCents() * (100 + ratePercent) / 100;
        }
    }

    /**
     * Task 3. Template method with an abstract class.
     * send() is final and calls format(). Implement format() in both subclasses:
     * - EmailNotifier: "To: <user> | <message>"
     * - SmsNotifier: "<user>: <message>", cut to at most 20 characters.
     */
    abstract static class Notifier {
        final List<String> sent = new ArrayList<>();

        final void send(String user, String message) {
            sent.add(format(user, message));
        }

        protected abstract String format(String user, String message);
    }

    static final class EmailNotifier extends Notifier {
        @Override
        protected String format(String user, String message) {
            return "To: " + user + " | " + message;
        }
    }

    static final class SmsNotifier extends Notifier {
        @Override
        protected String format(String user, String message) {
            String text = user + ": " + message;
            return text.length() <= 20 ? text : text.substring(0, 20);
        }
    }

    /**
     * Task 4. Make two Points with the same coordinates equal, so a HashSet keeps only one.
     * Implement equals AND hashCode (the contract: equal objects must have equal hash codes).
     * TS reflex: there is no structural equality. Without these methods, equals is identity.
     * (Records generate both for you, see module 4. Here you write them by hand once.)
     */
    static final class Point {
        private final int x;
        private final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Point other && x == other.x && y == other.y; // pattern matching instanceof
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(x, y);
        }

        @Override
        public String toString() {
            return "Point(" + x + ", " + y + ")";
        }
    }

    /**
     * Task 5. Static factories and a private constructor.
     * Temperature stores Kelvin. Write ofCelsius, ofFahrenheit and celsius().
     * C = K - 273.15 and F = C * 9 / 5 + 32.
     * TS reflex: typing is nominal. An object with a `kelvin` field is not a Temperature,
     * only `new Temperature(...)` is, and only this class can call it.
     */
    static final class Temperature {
        private final double kelvin;

        private Temperature(double kelvin) {
            this.kelvin = kelvin;
        }

        static Temperature ofCelsius(double celsius) {
            return new Temperature(celsius + 273.15);
        }

        static Temperature ofFahrenheit(double fahrenheit) {
            return ofCelsius((fahrenheit - 32) * 5 / 9);
        }

        double celsius() {
            return kelvin - 273.15;
        }
    }

    public static void main(String[] args) {
        Check.task("1 Account", () -> {
            var account = new Account("FR76-01");
            account.deposit(10_000);
            account.withdraw(2_500);
            Check.eq(7_500L, account.balanceCents());
            Check.throwsA(IllegalStateException.class, () -> account.withdraw(1_000_000));
            Check.throwsA(IllegalArgumentException.class, () -> account.deposit(-5));
            Check.throwsA(IllegalArgumentException.class, () -> new Account(" "));
        });
        Check.task("2 Priced default method", () -> {
            Priced book = () -> 1000;
            Check.eq(1200L, book.priceWithVat(20));
            Check.eq(1000L, book.priceWithVat(0));
        });
        Check.task("3 Notifier template method", () -> {
            Notifier email = new EmailNotifier();
            Notifier sms = new SmsNotifier();
            email.send("ada", "build is green");
            sms.send("ada", "build is green again");
            Check.eq(List.of("To: ada | build is green"), email.sent);
            Check.eq(List.of("ada: build is green "), sms.sent);
        });
        Check.task("4 Point equals and hashCode", () -> {
            var set = new HashSet<>(List.of(new Point(1, 2), new Point(1, 2), new Point(2, 1)));
            Check.eq(2, set.size());
            Check.that(set.contains(new Point(1, 2)), "set should contain Point(1, 2)");
            Check.that(!new Point(1, 2).equals("Point(1, 2)"), "a String is never a Point");
        });
        Check.task("5 Temperature factories", () -> {
            Check.near(100.0, Temperature.ofFahrenheit(212).celsius());
            Check.near(-40.0, Temperature.ofCelsius(-40).celsius());
        });
        Check.summary();
    }
}
