import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Module 8: lambdas and streams.
 * Run: java java/exercises/Ex07Streams.java
 */
public class Ex07Streams {

    record Employee(String name, String dept, int salary, List<String> skills) {}

    static final List<Employee> STAFF = List.of(
            new Employee("Ada", "eng", 5000, List.of("java", "sql")),
            new Employee("Linus", "eng", 4500, List.of("c", "git")),
            new Employee("Grace", "ops", 4000, List.of("cobol", "sql")),
            new Employee("Ken", "ops", 3000, List.of("c", "unix")),
            new Employee("Barbara", "pm", 3500, List.of("java")));

    /** Your own functional interface: one abstract method, so lambdas and method references fit. */
    @FunctionalInterface
    interface SalaryRule {
        int adjust(Employee e);
    }

    /**
     * Task 1. Sum the adjusted salary of the employees that match `who`.
     * filter, then mapToInt, then sum. The checks call it with a lambda and a method reference.
     * TS reflex: a lambda only fits a functional interface type. There is no bare function type.
     */
    static int payroll(List<Employee> staff, Predicate<Employee> who, SalaryRule rule) {
        return staff.stream().filter(who).mapToInt(rule::adjust).sum(); // IntStream avoids boxing
    }

    /** Task 2. Count employees per department. */
    static Map<String, Long> headcountByDept(List<Employee> staff) {
        return staff.stream().collect(Collectors.groupingBy(Employee::dept, Collectors.counting()));
    }

    /** Task 3. List the names per department (in input order), with keys sorted (use a TreeMap). */
    static Map<String, List<String>> namesByDept(List<Employee> staff) {
        return staff.stream().collect(Collectors.groupingBy(
                Employee::dept,
                java.util.TreeMap::new, // map factory: which Map implementation to build
                Collectors.mapping(Employee::name, Collectors.toList())));
    }

    /** Task 4. Every skill held by anyone, without duplicates, sorted alphabetically. */
    static List<String> distinctSkills(List<Employee> staff) {
        return staff.stream().flatMap(e -> e.skills().stream()).distinct().sorted().toList();
    }

    /** Task 5. Split names into two lists: salary >= threshold (key true) and the rest (key false). */
    static Map<Boolean, List<String>> splitByPay(List<Employee> staff, int threshold) {
        return staff.stream().collect(Collectors.partitioningBy(
                e -> e.salary() >= threshold,
                Collectors.mapping(Employee::name, Collectors.toList())));
    }

    /**
     * Task 6. FizzBuzz from 1 to n as one comma-separated string, with no loop:
     * IntStream.rangeClosed, mapToObj, Collectors.joining.
     */
    static String fizzBuzz(int n) {
        return IntStream.rangeClosed(1, n)
                .mapToObj(i -> i % 15 == 0 ? "FizzBuzz" : i % 3 == 0 ? "Fizz" : i % 5 == 0 ? "Buzz" : String.valueOf(i))
                .collect(Collectors.joining(","));
    }

    public static void main(String[] args) {
        Check.task("1 payroll", () -> {
            Check.eq(9500, payroll(STAFF, e -> e.dept().equals("eng"), Employee::salary));
            Check.eq(20500, payroll(STAFF, e -> true, e -> e.salary() + 100));
        });
        Check.task("2 headcountByDept", () ->
                Check.eq(Map.of("eng", 2L, "ops", 2L, "pm", 1L), headcountByDept(STAFF)));
        Check.task("3 namesByDept", () -> {
            var byDept = namesByDept(STAFF);
            Check.eq(List.of("eng", "ops", "pm"), List.copyOf(byDept.keySet()));
            Check.eq(List.of("Grace", "Ken"), byDept.get("ops"));
        });
        Check.task("4 distinctSkills", () ->
                Check.eq(List.of("c", "cobol", "git", "java", "sql", "unix"), distinctSkills(STAFF)));
        Check.task("5 splitByPay", () -> {
            var split = splitByPay(STAFF, 4000);
            Check.eq(List.of("Ada", "Linus", "Grace"), split.get(true));
            Check.eq(List.of("Ken", "Barbara"), split.get(false));
        });
        Check.task("6 fizzBuzz", () -> Check.eq("1,2,Fizz,4,Buzz,Fizz,7,8,Fizz,Buzz,11,Fizz,13,14,FizzBuzz", fizzBuzz(15)));
        Check.summary();
    }
}
