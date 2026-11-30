import java.util.List;

/**
 * Module 4: records, enums, sealed types and pattern matching.
 * Run: java java/exercises/Ex03ModernTypes.java
 */
public class Ex03ModernTypes {

    /**
     * Task 1. A record with validation in its compact constructor.
     * Strip and lower-case the value, and reject anything without an '@' (IllegalArgumentException).
     * The record gives you equals, hashCode, toString and the value() accessor for free.
     */
    record Email(String value) {
        Email {
            if (value == null || !value.contains("@")) throw new IllegalArgumentException("invalid email: " + value);
            value = value.strip().toLowerCase(); // assigns the parameter, the field is set after this block
        }
    }

    /**
     * Task 2. An enum with a field and behaviour.
     * apply() computes the operation. fromSymbol() finds a constant by symbol and
     * throws IllegalArgumentException for an unknown one.
     * TS reflex: an enum constant is a full object (singleton), it can carry fields and methods.
     */
    enum Op {
        PLUS("+"), MINUS("-"), TIMES("*");

        final String symbol;

        Op(String symbol) {
            this.symbol = symbol;
        }

        int apply(int a, int b) {
            return switch (this) {
                case PLUS -> a + b;
                case MINUS -> a - b;
                case TIMES -> a * b;
            };
        }

        static Op fromSymbol(String symbol) {
            for (Op op : values()) {
                if (op.symbol.equals(symbol)) return op;
            }
            throw new IllegalArgumentException("unknown operator: " + symbol);
        }
    }

    /*
     * The TypeScript you would write:
     *   type Shape =
     *     | { kind: "circle"; radius: number }
     *     | { kind: "rect"; width: number; height: number }
     *     | { kind: "triangle"; base: number; height: number };
     * The Java port: a sealed interface plus one record per case. The record type is the tag.
     */
    sealed interface Shape permits Circle, Rect, Triangle {}

    record Circle(double radius) implements Shape {}

    record Rect(double width, double height) implements Shape {}

    record Triangle(double base, double height) implements Shape {}

    /**
     * Task 3. Return the area with a switch on the shape using record patterns.
     * No default branch: the compiler checks that every permitted type is handled,
     * like a TS `never` check.
     */
    static double area(Shape shape) {
        return switch (shape) {
            case Circle(double r) -> Math.PI * r * r;
            case Rect(double w, double h) -> w * h;
            case Triangle(double b, double h) -> b * h / 2;
        };
    }

    /**
     * Task 4. Use guards (`when`) to classify a shape:
     * "big circle" when radius > 10, "square" when width == height,
     * "circle", "rectangle" or "triangle" otherwise.
     */
    static String classify(Shape shape) {
        return switch (shape) {
            case Circle c when c.radius() > 10 -> "big circle";
            case Circle _ -> "circle"; // `_` says we do not need the variable
            case Rect(double w, double h) when w == h -> "square";
            case Rect _ -> "rectangle";
            case Triangle _ -> "triangle";
        };
    }

    sealed interface Event permits Paid, Refunded, Failed {}

    record Paid(String id, long cents) implements Event {}

    record Refunded(String id, long cents, String reason) implements Event {}

    record Failed(String id, String error) implements Event {}

    /**
     * Task 5. Return the net amount: paid minus refunded. Failed events count for nothing.
     * Use a switch with record patterns and ignore the components you do not need with `_`.
     */
    static long netCents(List<Event> events) {
        long total = 0;
        for (Event event : events) {
            total += switch (event) {
                case Paid(_, long cents) -> cents;
                case Refunded(_, long cents, _) -> -cents;
                case Failed _ -> 0;
            };
        }
        return total;
    }

    public static void main(String[] args) {
        Check.task("1 Email record", () -> {
            var email = new Email("  Ada@Example.COM ");
            Check.eq("ada@example.com", email.value());
            Check.eq(new Email("ada@example.com"), email);
            Check.throwsA(IllegalArgumentException.class, () -> new Email("nope"));
        });
        Check.task("2 Op enum", () -> {
            Check.eq(42, Op.fromSymbol("*").apply(6, 7));
            Check.eq(-1, Op.MINUS.apply(1, 2));
            Check.eq(Op.PLUS, Op.valueOf("PLUS"));
            Check.throwsA(IllegalArgumentException.class, () -> Op.fromSymbol("%"));
        });
        Check.task("3 area", () -> {
            Check.eq(Math.PI, area(new Circle(1)));
            Check.eq(6.0, area(new Rect(2, 3)));
            Check.eq(6.0, area(new Triangle(4, 3)));
        });
        Check.task("4 classify", () -> {
            Check.eq("big circle", classify(new Circle(11)));
            Check.eq("circle", classify(new Circle(1)));
            Check.eq("square", classify(new Rect(2, 2)));
            Check.eq("rectangle", classify(new Rect(2, 3)));
            Check.eq("triangle", classify(new Triangle(1, 1)));
        });
        Check.task("5 netCents", () -> Check.eq(700L, netCents(List.of(
                new Paid("p1", 1000), new Failed("p2", "card declined"),
                new Refunded("p1", 300, "damaged"), new Paid("p3", 0)))));
        Check.summary();
    }
}
