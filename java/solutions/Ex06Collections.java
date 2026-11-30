import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * Module 7: collections.
 * Run: java java/exercises/Ex06Collections.java
 */
public class Ex06Collections {

    /**
     * Task 1. Count each word, case-insensitive. Words are separated by anything that is
     * not a letter or digit. Use Map.merge, one line inside the loop.
     * TS reflex: map.set(w, (map.get(w) ?? 0) + 1) becomes counts.merge(w, 1, Integer::sum).
     */
    static Map<String, Integer> wordFrequency(String text) {
        Map<String, Integer> counts = new HashMap<>();
        for (String word : text.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
            if (!word.isEmpty()) counts.merge(word, 1, Integer::sum);
        }
        return counts;
    }

    /** Grade thresholds, kept sorted by a TreeMap. Do not edit. */
    static final NavigableMap<Integer, String> GRADES =
            new TreeMap<>(Map.of(0, "F", 50, "D", 60, "C", 70, "B", 85, "A"));

    /**
     * Task 2. Return the grade for a score: the entry with the greatest threshold <= score.
     * One call on the NavigableMap does it, no loop.
     */
    static String gradeFor(int score) {
        return GRADES.floorEntry(score).getValue();
    }

    /**
     * Task 3. Return a Map that keeps at most `capacity` entries and evicts the least
     * recently used one. Build it from LinkedHashMap: access order + removeEldestEntry.
     */
    static <K, V> Map<K, V> lruCache(int capacity) {
        return new LinkedHashMap<>(16, 0.75f, true) { // true = iterate in access order, not insertion order
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }

    /**
     * Task 4. Return true when (), [] and {} are balanced in s. Ignore other characters.
     * Use an ArrayDeque as a stack (push, pop, isEmpty).
     * TS reflex: the legacy java.util.Stack class exists but is synchronised and discouraged.
     */
    static boolean balanced(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '(' -> stack.push(')');
                case '[' -> stack.push(']');
                case '{' -> stack.push('}');
                case ')', ']', '}' -> {
                    if (stack.isEmpty() || stack.pop() != c) return false;
                }
                default -> {}
            }
        }
        return stack.isEmpty();
    }

    record Person(String name, int age) {}

    /**
     * Task 5. Return the people sorted by age, then by name, as a new list.
     * The input comes from List.of, which is immutable: people.sort(...) would throw
     * UnsupportedOperationException. Build the comparator with Comparator.comparing.
     */
    static List<Person> byAgeThenName(List<Person> people) {
        return people.stream()
                .sorted(Comparator.comparingInt(Person::age).thenComparing(Person::name))
                .toList();
    }

    /**
     * Task 6. Events are stored oldest first in a LinkedHashSet (unique, insertion order).
     * Return the newest event and the list of all events newest first.
     * Sequenced collections (Java 21) give getFirst, getLast and reversed on lists, deques,
     * LinkedHashSet and LinkedHashMap.
     */
    static String newest(LinkedHashSet<String> events) {
        return events.getLast();
    }

    static List<String> newestFirst(LinkedHashSet<String> events) {
        return List.copyOf(events.reversed()); // reversed() is a view, copy it to detach
    }

    public static void main(String[] args) {
        Check.task("1 wordFrequency", () -> {
            var counts = wordFrequency("The cat saw the dog. THE END, the end!");
            Check.eq(4, counts.get("the"));
            Check.eq(2, counts.get("end"));
            Check.eq(1, counts.get("cat"));
            Check.eq(5, counts.size());
        });
        Check.task("2 gradeFor", () -> {
            Check.eq("F", gradeFor(0));
            Check.eq("D", gradeFor(59));
            Check.eq("B", gradeFor(72));
            Check.eq("A", gradeFor(100));
        });
        Check.task("3 lruCache", () -> {
            Map<String, Integer> cache = lruCache(2);
            cache.put("a", 1);
            cache.put("b", 2);
            cache.get("a");
            cache.put("c", 3);
            Check.eq(List.of("a", "c"), List.copyOf(cache.keySet()));
        });
        Check.task("4 balanced", () -> {
            Check.that(balanced("f(a[i]) { return {x: [1, 2]}; }"), "should be balanced");
            Check.that(!balanced("(]"), "(] is not balanced");
            Check.that(!balanced("(("), "(( is not balanced");
            Check.that(!balanced(")"), ") is not balanced");
        });
        Check.task("5 byAgeThenName", () -> {
            var people = List.of(new Person("Zoe", 30), new Person("Ada", 36), new Person("Bob", 30));
            Check.eq(List.of(new Person("Bob", 30), new Person("Zoe", 30), new Person("Ada", 36)),
                    byAgeThenName(people));
            Check.throwsA(UnsupportedOperationException.class, () -> people.add(new Person("Eve", 20)));
        });
        Check.task("6 sequenced collections", () -> {
            var events = new LinkedHashSet<>(List.of("created", "paid", "shipped"));
            Check.eq("shipped", newest(events));
            Check.eq(List.of("shipped", "paid", "created"), newestFirst(events));
        });
        Check.summary();
    }
}
