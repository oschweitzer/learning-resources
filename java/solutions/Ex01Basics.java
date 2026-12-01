import java.time.DayOfWeek;

/**
 * Module 2: syntax, types and strings.
 * Run: java java/exercises/Ex01Basics.java
 * Replace each `throw new UnsupportedOperationException("TODO")` with your code.
 */
public class Ex01Basics {

    /**
     * Task 1. Return the average of the values as a double.
     * Throw IllegalArgumentException when the array is empty.
     * TS reflex: `a / b` on two ints is integer division in Java (7 / 2 == 3),
     * and summing big ints can overflow silently.
     */
    static double average(int[] values) {
        if (values.length == 0) throw new IllegalArgumentException("no values");
        long sum = 0; // long, because two big ints added as int would wrap around
        for (int v : values) sum += v;
        return (double) sum / values.length;
    }

    /**
     * Task 2. Add two ints, but throw ArithmeticException instead of overflowing.
     * TS reflex: a JS number never wraps, Java's int does: Integer.MAX_VALUE + 1 == Integer.MIN_VALUE.
     * Hint: look at the Math class.
     */
    static int safeAdd(int a, int b) {
        return Math.addExact(a, b);
    }

    /**
     * Task 3. Compare two strings by content. Either one may be null.
     * TS reflex: `===` compares string values in JS. In Java `==` compares references,
     * so two equal strings built at runtime are usually not `==`.
     */
    static boolean sameText(String a, String b) {
        return java.util.Objects.equals(a, b); // null-safe a.equals(b)
    }

    /**
     * Task 4. Return the initials of a full name, upper case, each followed by a dot.
     * "  ada   lovelace " gives "A.L.". Use a StringBuilder.
     * TS reflex: String.split takes a regular expression in Java, not a plain string.
     */
    static String initials(String fullName) {
        var sb = new StringBuilder();
        for (String part : fullName.strip().split("\\s+")) {
            sb.append(Character.toUpperCase(part.charAt(0))).append('.');
        }
        return sb.toString();
    }

    /**
     * Task 5. Return "weekend" for Saturday and Sunday, "weekday" otherwise,
     * with a switch expression (arrow labels, no break, no default needed).
     */
    static String dayType(DayOfWeek day) {
        return switch (day) {
            case SATURDAY, SUNDAY -> "weekend";
            case MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY -> "weekday"; // all constants listed, so no default
        };
    }

    /**
     * Task 6. Return this JSON with a text block and String.formatted:
     * {
     *   "name": "Ada",
     *   "tags": ["java", "ts"]
     * }
     * No trailing newline. TS reflex: there is no `${}` interpolation in Java strings.
     */
    static String jsonCard(String name) {
        // The closing """ on the last content line means no trailing newline.
        return """
                {
                  "name": "%s",
                  "tags": ["java", "ts"]
                }""".formatted(name);
    }

    public static void main(String[] args) {
        Check.task("1 average", () -> {
            Check.eq(1.5, average(new int[] {1, 2}));
            Check.eq((double) Integer.MAX_VALUE, average(new int[] {Integer.MAX_VALUE, Integer.MAX_VALUE}));
            Check.throwsA(IllegalArgumentException.class, () -> average(new int[0]));
        });
        Check.task("2 safeAdd", () -> {
            Check.eq(5, safeAdd(2, 3));
            Check.throwsA(ArithmeticException.class, () -> safeAdd(Integer.MAX_VALUE, 1));
        });
        Check.task("3 sameText", () -> {
            String built = new StringBuilder("hi").toString();
            Check.that(built != "hi", "the strings should be two different objects");
            Check.that(sameText(built, "hi"), "same content should be equal");
            Check.that(sameText(null, null), "two nulls should be equal");
            Check.that(!sameText(null, "hi"), "null is not \"hi\"");
        });
        Check.task("4 initials", () -> {
            Check.eq("A.L.", initials("  ada   lovelace "));
            Check.eq("G.M.H.", initials("Grace Murray Hopper"));
        });
        Check.task("5 dayType", () -> {
            Check.eq("weekend", dayType(DayOfWeek.SUNDAY));
            Check.eq("weekday", dayType(DayOfWeek.WEDNESDAY));
        });
        Check.task("6 jsonCard", () ->
                Check.eq("{\n  \"name\": \"Ada\",\n  \"tags\": [\"java\", \"ts\"]\n}", jsonCard("Ada")));
        Check.summary();
    }
}
