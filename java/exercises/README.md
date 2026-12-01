# Java exercises

Nine single-file programs, one per module of the course plus a capstone. Each file contains the tasks, the checks and a `main` method, so there is no build tool to set up. You only need JDK 25.

## How to run

From the repository root:

```bash
java java/exercises/Ex01Basics.java
```

The source launcher compiles the file in memory and runs it, together with `Check.java` from the same folder (the small test harness every exercise uses). Each task prints one line:

```text
PASS 1 average
FAIL 2 safeAdd: java.lang.AssertionError: expected <5> but got <6>
TODO 3 sameText
```

A task stays `TODO` until you replace its `throw new UnsupportedOperationException("TODO")` with your code. An untouched file runs and prints only `TODO` lines, so you can start anywhere.

When you are done, or stuck, compare with the matching file in [`../solutions`](../solutions). It has the same checks and prints only `PASS`:

```bash
java java/solutions/Ex01Basics.java
```

The comments marked "TS reflex" point at the places where a JavaScript or TypeScript habit gives the wrong answer in Java. Read them before you write the code.

## Exercises

| File | Course module | Topics | Time |
| --- | --- | --- | --- |
| [`Ex01Basics.java`](Ex01Basics.java) | 2. Syntax, types and strings | Integer division and overflow, `equals` versus `==`, `StringBuilder`, switch expressions, text blocks, arrays | 15 min |
| [`Ex02Objects.java`](Ex02Objects.java) | 3. Classes, interfaces and the object model | Encapsulation, constructors, default methods, abstract classes, `equals` and `hashCode`, static factories, nominal typing | 20 min |
| [`Ex03ModernTypes.java`](Ex03ModernTypes.java) | 4. Records, enums, sealed types and pattern matching | Compact constructors, enums with behaviour, a TS discriminated union ported to sealed records, guards, unnamed patterns | 20 min |
| [`Ex04Generics.java`](Ex04Generics.java) | 5. Generics | Generic records, bounded type parameters, wildcards and PECS, invariance, type erasure | 20 min |
| [`Ex05Errors.java`](Ex05Errors.java) | 6. Exceptions, null and Optional | Checked and unchecked exceptions, try-with-resources close order, `Optional` chaining, parsing with a fallback | 20 min |
| [`Ex06Collections.java`](Ex06Collections.java) | 7. Collections | `Map.merge`, `NavigableMap`, an LRU cache with `LinkedHashMap`, `ArrayDeque` as a stack, immutable lists, comparators, sequenced collections | 25 min |
| [`Ex07Streams.java`](Ex07Streams.java) | 8. Lambdas and streams | Custom functional interfaces, method references, `groupingBy`, `partitioningBy`, `flatMap`, `IntStream`, `joining` | 20 min |
| [`Ex08Concurrency.java`](Ex08Concurrency.java) | 9. Concurrency | Virtual threads, `CompletableFuture` as a Promise, atomics, `ConcurrentHashMap` | 25 min |
| [`Ex09Capstone.java`](Ex09Capstone.java) | All modules | An order-processing domain with records, sealed discount rules, streams, `Optional`, checked exceptions and collections | 30 min |

Total: about three and a half hours on top of the reading.

## Working in an IDE

The files have no package declaration, so you can also open them in IntelliJ IDEA or VS Code (with the Java extension pack) and run `main` from the gutter. Mark `exercises` as a source folder, not `solutions` at the same time, because both folders define the same class names and the IDE would report duplicates.
