import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Module 9: concurrency.
 * Run: java java/exercises/Ex08Concurrency.java
 * TS reflex: there is no event loop. Code runs on real threads in parallel, so shared
 * mutable state needs atomics, concurrent collections or locks.
 */
public class Ex08Concurrency {

    /** Simulates a blocking HTTP call that takes 100 ms. Do not edit. */
    static String slowFetch(String url) throws InterruptedException {
        Thread.sleep(100);
        return "body of " + url;
    }

    /**
     * Task 1. Fetch every url concurrently, one virtual thread per url, and return the
     * bodies in the same order as the input. 200 urls must finish well under 2 seconds.
     * Use Executors.newVirtualThreadPerTaskExecutor() in a try-with-resources:
     * close() waits for every task to finish.
     */
    static List<String> fetchAll(List<String> urls) {
        List<Future<String>> futures = new ArrayList<>();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (String url : urls) futures.add(executor.submit(() -> slowFetch(url)));
        } // close() blocks until all tasks are done
        return futures.stream().map(Future::resultNow).toList();
    }

    /**
     * Task 2. Combine two independent async results: price * (100 + rate) / 100.
     * TS reflex: Promise.all([price, rate]).then(([p, r]) => ...) becomes thenCombine.
     */
    static CompletableFuture<Long> priceWithTax(CompletableFuture<Long> price, CompletableFuture<Integer> ratePercent) {
        return price.thenCombine(ratePercent, (p, r) -> p * (100 + r) / 100);
    }

    record User(String id, String cityId) {}

    static CompletableFuture<User> findUser(String id) {
        return id.equals("missing")
                ? CompletableFuture.failedFuture(new IllegalArgumentException("no user " + id))
                : CompletableFuture.supplyAsync(() -> new User(id, "c-" + id));
    }

    static CompletableFuture<String> findCityName(String cityId) {
        return CompletableFuture.supplyAsync(() -> "City " + cityId);
    }

    /**
     * Task 3. Chain the two async calls: find the user, then its city name.
     * If anything fails, complete with "unknown" instead.
     * TS reflex: `.then` that returns a Promise is thenCompose, `.then` that returns a value
     * is thenApply, `.catch` is exceptionally.
     */
    static CompletableFuture<String> cityOfUser(String userId) {
        return findUser(userId)
                .thenCompose(user -> findCityName(user.cityId())) // flattens CompletableFuture<CompletableFuture<String>>
                .exceptionally(error -> "unknown");
    }

    /**
     * Task 4. Start `threads` threads that each increment a shared counter `perThread` times,
     * wait for all of them, and return the final value. It must be exact every time.
     * A plain `int count` with count++ loses updates here, because ++ is read, add, write.
     */
    static int safeCount(int threads, int perThread) throws InterruptedException {
        var count = new AtomicInteger();
        List<Thread> started = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            started.add(Thread.ofPlatform().start(() -> {
                for (int i = 0; i < perThread; i++) count.incrementAndGet();
            }));
        }
        for (Thread thread : started) thread.join();
        return count.get();
    }

    /**
     * Task 5. Count words over many lines, one virtual thread per line, all writing into
     * the same ConcurrentHashMap. Words are separated by spaces.
     */
    static Map<String, Integer> countWordsConcurrently(List<String> lines) {
        Map<String, Integer> counts = new ConcurrentHashMap<>();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (String line : lines) {
                executor.submit(() -> {
                    for (String word : line.split(" ")) counts.merge(word, 1, Integer::sum); // merge is atomic here
                });
            }
        }
        return counts;
    }

    public static void main(String[] args) {
        Check.task("1 fetchAll", () -> {
            List<String> urls = java.util.stream.IntStream.range(0, 200).mapToObj(i -> "https://example.org/" + i).toList();
            long start = System.nanoTime();
            List<String> bodies = fetchAll(urls);
            long millis = (System.nanoTime() - start) / 1_000_000;
            Check.eq(200, bodies.size());
            Check.eq("body of https://example.org/199", bodies.get(199));
            Check.that(millis < 2000, "took " + millis + " ms, the calls are not concurrent");
        });
        Check.task("2 priceWithTax", () ->
                Check.eq(1200L, priceWithTax(CompletableFuture.supplyAsync(() -> 1000L),
                        CompletableFuture.supplyAsync(() -> 20)).join()));
        Check.task("3 cityOfUser", () -> {
            Check.eq("City c-42", cityOfUser("42").join());
            Check.eq("unknown", cityOfUser("missing").join());
        });
        Check.task("4 safeCount", () -> Check.eq(80_000, safeCount(8, 10_000)));
        Check.task("5 countWordsConcurrently", () -> {
            List<String> lines = java.util.Collections.nCopies(1000, "to be or not to be");
            var counts = countWordsConcurrently(lines);
            Check.eq(2000, counts.get("to"));
            Check.eq(1000, counts.get("or"));
        });
        Check.summary();
    }
}
