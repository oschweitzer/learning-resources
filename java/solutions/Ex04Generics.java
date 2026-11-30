import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Module 5: generics.
 * Run: java java/exercises/Ex04Generics.java
 */
public class Ex04Generics {

    /**
     * Task 1. A generic record. Implement swap() and mapSecond().
     * The Function parameter uses wildcards so callers can pass a wider function.
     */
    record Pair<A, B>(A first, B second) {
        Pair<B, A> swap() {
            return new Pair<>(second, first);
        }

        <C> Pair<A, C> mapSecond(Function<? super B, ? extends C> f) {
            return new Pair<>(first, f.apply(second));
        }
    }

    /**
     * Task 2. Return the largest element. Throw NoSuchElementException on an empty list.
     * Why `Comparable<? super T>` and not `Comparable<T>`? LocalDate implements
     * Comparable<ChronoLocalDate>, not Comparable<LocalDate>. The check below uses dates.
     */
    static <T extends Comparable<? super T>> T max(List<? extends T> items) {
        if (items.isEmpty()) throw new NoSuchElementException("empty list");
        T best = items.getFirst();
        for (T item : items) {
            if (item.compareTo(best) > 0) best = item;
        }
        return best;
    }

    /**
     * Task 3. Copy every element of src into dest (PECS: Producer Extends, Consumer Super).
     * This signature lets you copy a List<Integer> into a List<Number> or a List<Object>.
     */
    static <T> void copy(List<? super T> dest, List<? extends T> src) {
        for (T item : src) dest.add(item); // read from an `extends` list, write to a `super` list
    }

    /**
     * Task 4. Sum any collection of numbers as a double.
     * TS reflex: List<Integer> is NOT a subtype of List<Number> in Java (generics are invariant),
     * so a parameter typed List<Number> would reject a List<Integer>.
     */
    static double sum(Collection<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) total += n.doubleValue();
        return total;
    }

    /**
     * Task 5. Turn a list into a typed array.
     * Type parameters are erased at runtime, so `new T[n]` does not compile.
     * The caller passes a constructor reference such as String[]::new instead.
     */
    static <T> T[] toArray(List<T> list, IntFunction<T[]> newArray) {
        return list.toArray(newArray.apply(0)); // or list.toArray(newArray) since Java 11
    }

    public static void main(String[] args) {
        Check.task("1 Pair", () -> {
            var pair = new Pair<>("age", 41);
            Check.eq(new Pair<>(41, "age"), pair.swap());
            Check.eq(new Pair<>("age", "41 years"), pair.mapSecond(n -> n + " years"));
        });
        Check.task("2 max", () -> {
            Check.eq(9, max(List.of(3, 9, 2)));
            Check.eq("pear", max(List.of("apple", "pear", "fig")));
            Check.eq(LocalDate.of(2026, 1, 1), max(List.of(LocalDate.of(2025, 6, 1), LocalDate.of(2026, 1, 1))));
            Check.throwsA(NoSuchElementException.class, () -> max(List.<Integer>of()));
        });
        Check.task("3 copy", () -> {
            List<Number> numbers = new ArrayList<>(List.of(0.5));
            copy(numbers, List.of(1, 2));
            Check.eq(List.of(0.5, 1, 2), numbers);
        });
        Check.task("4 sum", () -> {
            List<Integer> ints = List.of(1, 2, 3);
            Check.eq(6.0, sum(ints));
            Check.eq(6.5, sum(List.of(1, 2.5, 3L)));
        });
        Check.task("5 toArray", () -> {
            String[] array = toArray(List.of("a", "b"), String[]::new);
            Check.eq(2, array.length);
            Check.eq("b", array[1]);
        });
        Check.summary();
    }
}
