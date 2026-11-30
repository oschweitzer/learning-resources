import java.util.Objects;

/** Tiny test harness shared by every exercise. You do not need to edit it. */
final class Check {
    @FunctionalInterface
    interface Body {
        void run() throws Exception;
    }

    private static int passed, todo, total;

    private Check() {}

    /** Runs one task's checks and prints PASS, FAIL or TODO. Never lets an exception escape. */
    static void task(String name, Body body) {
        total++;
        try {
            body.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (Throwable e) {
            if (isTodo(e)) {
                todo++;
                System.out.println("TODO " + name);
            } else {
                System.out.println("FAIL " + name + ": " + e);
            }
        }
    }

    static void summary() {
        System.out.printf("%n%d/%d passed, %d still TODO%n", passed, total, todo);
    }

    static void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but got <" + actual + ">");
        }
    }

    /** Compares doubles with a small tolerance, for results of floating-point maths. */
    static void near(double expected, double actual) {
        if (Math.abs(expected - actual) > 1e-9) {
            throw new AssertionError("expected <" + expected + "> but got <" + actual + ">");
        }
    }

    static void that(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    /** Passes when body throws an exception of the given type (or a subtype). */
    static void throwsA(Class<? extends Throwable> type, Body body) throws Exception {
        try {
            body.run();
        } catch (Throwable e) {
            if (isTodo(e)) throw (UnsupportedOperationException) e;
            if (type.isInstance(e)) return;
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + e);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static boolean isTodo(Throwable e) {
        for (; e != null; e = e.getCause()) {
            if (e instanceof UnsupportedOperationException && "TODO".equals(e.getMessage())) return true;
        }
        return false;
    }
}
