---
tags:
  - java
  - course
status: to-review
source: personal
---

# Java for TypeScript developers

A fast track to modern Java (JDK 25 LTS) for someone who already writes JavaScript and TypeScript for a living and knows object-oriented design. It skips what you already know (loops, classes, what an interface is) and spends the time on what Java does differently, and on the places where TS habits produce wrong Java.

Plan about ten hours of reading and exercises, Spring Boot included, plus the Anki deck afterwards. The fastest way through is one module, its exercise, then its Anki tag, in that order.

| # | Module | Reading | Exercise | Anki tag |
| --- | --- | --- | --- | --- |
| 1 | [Toolchain and the JVM](#1-toolchain-and-the-jvm) | 20 min | none | `toolchain` |
| 2 | [Syntax, types and strings](#2-syntax-types-and-strings) | 30 min | `Ex01Basics` | `syntax` |
| 3 | [Classes, interfaces and the object model](#3-classes-interfaces-and-the-object-model) | 40 min | `Ex02Objects` | `oop` |
| 4 | [Records, enums, sealed types and pattern matching](#4-records-enums-sealed-types-and-pattern-matching) | 30 min | `Ex03ModernTypes` | `modern-types` |
| 5 | [Generics](#5-generics) | 25 min | `Ex04Generics` | `generics` |
| 6 | [Exceptions, null and Optional](#6-exceptions-null-and-optional) | 25 min | `Ex05Errors` | `errors` |
| 7 | [Collections](#7-collections) | 30 min | `Ex06Collections` | `collections` |
| 8 | [Lambdas and streams](#8-lambdas-and-streams) | 35 min | `Ex07Streams` | `streams` |
| 9 | [Concurrency](#9-concurrency) | 35 min | `Ex08Concurrency` | `concurrency` |
| 10 | [Projects, tests and the standard library](#10-projects-tests-and-the-standard-library) | 25 min | `Ex09Capstone` | `ecosystem` |
| 11 | [Spring Boot](#11-spring-boot) | 50 min | [`spring-boot-demo`](spring-boot-demo/EXERCISE.md), about 2 h | `spring` |
| | [TS habits that break in Java](#ts-habits-that-break-in-java) | 10 min | | `pitfalls` |

Exercises live in [`exercises/`](exercises/README.md), solutions in `solutions/`, the Spring Boot project in [`spring-boot-demo/`](spring-boot-demo/EXERCISE.md), and the Anki deck in [`anki/`](anki/README.md).

- [Java for TypeScript developers](#java-for-typescript-developers)
  - [1. Toolchain and the JVM](#1-toolchain-and-the-jvm)
  - [2. Syntax, types and strings](#2-syntax-types-and-strings)
  - [3. Classes, interfaces and the object model](#3-classes-interfaces-and-the-object-model)
  - [4. Records, enums, sealed types and pattern matching](#4-records-enums-sealed-types-and-pattern-matching)
  - [5. Generics](#5-generics)
  - [6. Exceptions, null and Optional](#6-exceptions-null-and-optional)
  - [7. Collections](#7-collections)
  - [8. Lambdas and streams](#8-lambdas-and-streams)
  - [9. Concurrency](#9-concurrency)
  - [10. Projects, tests and the standard library](#10-projects-tests-and-the-standard-library)
  - [11. Spring Boot](#11-spring-boot)
  - [TS habits that break in Java](#ts-habits-that-break-in-java)
  - [Where to go next](#where-to-go-next)

## 1. Toolchain and the JVM

### The mental model

In TypeScript, `tsc` checks types and then throws them away. What runs is JavaScript, on V8, and V8 knows nothing about your interfaces.

Java keeps more. `javac` compiles `.java` source into `.class` files containing bytecode, and the bytecode still carries class names, method signatures, field types and access modifiers. The JVM loads those classes, verifies them, interprets the bytecode at first and then compiles hot methods to machine code with its JIT (just-in-time) compiler. Types are real at runtime: a `String` field can never hold a number, and a cast that lies fails immediately with `ClassCastException`.

The one big exception is generics, which are erased (module 5). That is the only place where Java feels like TS.

| TS / Node | Java |
| --- | --- |
| `node`, V8 | `java`, the JVM (HotSpot) |
| `tsc` | `javac` |
| `.js` output | `.class` bytecode |
| `npm` / `package.json` | Maven `pom.xml` or Gradle `build.gradle.kts` |
| npm registry | Maven Central |
| `node_modules` | `~/.m2/repository` (shared local cache, not per project) |
| a bundle | a JAR (a zip of `.class` files plus a manifest) |
| `nvm` | SDKMAN!, or your OS package manager |
| `ts-node file.ts` | `java File.java` (source launcher) |
| Node REPL | `jshell` |

JDK means Java Development Kit (compiler, tools and runtime). A new feature release ships every six months (March and September). Every two years one of them is a long-term support (LTS) release: 17, 21 and 25 (September 2025). Use the latest LTS unless a project pins something else. Distributions (Temurin, Corretto, Microsoft, Oracle OpenJDK) are all built from the same OpenJDK source, so pick any.

### Running code

```bash
java --version            # check you have 25
jshell                    # REPL, try expressions here
java Hello.java           # compile in memory and run, no .class on disk
javac Hello.java && java Hello   # the classic two-step
```

Since JDK 25, a source file does not even need a class around `main`. This is a compact source file, handy for scripts and for learning:

```java
// Hello.java
void main() {
    String name = IO.readln("Name? ");
    IO.println("Hello " + name);
}
```

Real projects still use the classic form, which you will read everywhere:

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello " + args.length);
    }
}
```

`public static void main(String[] args)` is the entry point. `static` means it belongs to the class, not to an instance, so the JVM can call it without creating an object.

### Files, classes and packages

- A public top-level class `Foo` must live in `Foo.java`. One public top-level type per file.
- A package is a namespace that maps to folders: `package com.acme.billing;` means the file lives under `com/acme/billing/`. Package names are reversed domain names in lower case.
- `import com.acme.billing.Invoice;` imports one type. There are no default exports and no relative imports. `java.lang` (String, Integer, Math, System) is imported automatically.
- `import static java.lang.Math.max;` imports a static member, the closest thing to `import { max } from`.

### Naming conventions

Java naming is enforced by culture, and code review will flag every deviation.

| Element | Convention | Example |
| --- | --- | --- |
| Class, interface, record, enum | PascalCase | `OrderService` |
| Method, variable | camelCase | `computeTotal` |
| Constant (`static final`) | UPPER_SNAKE | `MAX_RETRIES` |
| Package | lower case, no underscores | `com.acme.orders` |
| Type parameter | single capital letter | `T`, `K`, `V`, `E` |

No `I` prefix on interfaces (`Repository`, not `IRepository`). Implementations often get a suffix like `JdbcRepository` or, less nicely, `RepositoryImpl`.

## 2. Syntax, types and strings

Most statements look like TypeScript with semicolons that are compulsory. The differences are in the types.

### Primitives and references

Java has eight primitive types that are not objects and can never be `null`:

| Type | Size | Notes |
| --- | --- | --- |
| `byte` | 8 bits | signed, -128 to 127 |
| `short` | 16 bits | |
| `int` | 32 bits | the default integer type, about ±2.1 billion |
| `long` | 64 bits | literal suffix `L`: `10_000_000_000L` |
| `float` | 32 bits | literal suffix `f` |
| `double` | 64 bits | the default decimal type, same as a JS `number` |
| `char` | 16 bits | one UTF-16 code unit, single quotes `'a'` |
| `boolean` | | `true` / `false`, no truthiness |

Everything else is a reference to an object, and references can be `null`. Each primitive has a wrapper class (`Integer`, `Long`, `Double`, `Boolean`, `Character`...) because generics only accept objects: you write `List<Integer>`, never `List<int>`. The compiler converts between them automatically (autoboxing and unboxing), which causes two classic bugs:

```java
Integer a = 1000, b = 1000;
a == b;            // false: two different Integer objects (== compares references)
a.equals(b);       // true

Integer missing = map.get("nope");   // null
int n = missing;                     // NullPointerException during unboxing
```

`Integer` caches the values -128 to 127, so `==` happens to work for small numbers and then breaks in production. Compare wrappers with `equals`, always.

### Numbers do not behave like JS numbers

```java
7 / 2          // 3, integer division truncates
7 / 2.0        // 3.5
-7 / 2         // -3 (towards zero), -7 % 2 is -1
Integer.MAX_VALUE + 1   // -2147483648, silent overflow
Math.addExact(Integer.MAX_VALUE, 1)  // throws ArithmeticException
1 / 0          // ArithmeticException, no Infinity for integers
1.0 / 0        // Infinity
0.1 + 0.2      // 0.30000000000000004, same IEEE 754 doubles as JS
```

For money, use `BigDecimal` (built from strings, `new BigDecimal("19.99")`) or integer cents in a `long`. Never `double`.

Conversions that may lose data need an explicit cast: `int i = (int) 3.9;` gives 3. Widening (int to long, int to double) is implicit.

### Variables, `var` and `final`

```java
int count = 0;              // explicit type
var names = new ArrayList<String>();   // local type inference, like const x = ...
final int max = 10;         // cannot be reassigned, like const
```

`var` only works for local variables with an initialiser. Fields, parameters and return types always state their type. `final` prevents reassignment of the variable, not mutation of the object, exactly like `const` in JS.

### Strings

Strings are immutable objects. Three rules matter:

1. Compare with `equals`, never `==`. `==` checks whether both sides are the same object, and it sometimes works because of string interning, which makes the bug intermittent. `"a".equals(s)` is also safe when `s` is null.
2. Concatenating in a loop creates a new string each time. Use `StringBuilder` (or `String.join`, or `Collectors.joining`).
3. `char` is not a one-character `String`. `'a'` and `"a"` are different types.

```java
String s = "Hello";
s.length();  s.charAt(0);  s.substring(1, 3);  s.toUpperCase();
s.isBlank(); s.strip(); s.split(","); s.repeat(3); s.contains("ell");
String.join("-", List.of("a", "b"));          // "a-b"
"Total: %d items, %.2f EUR".formatted(3, 9.5); // printf-style, no template literals

var sb = new StringBuilder();
for (int i = 0; i < 3; i++) sb.append(i).append(',');
sb.toString();   // "0,1,2,"

String json = """
    {
      "name": "Ada",
      "age": 36
    }
    """;   // text block: multi-line, indentation stripped to the closing """
```

Java has no string interpolation. String templates were previewed in JDK 21 and 22 and then withdrawn, so use `+`, `formatted` or `String.format`.

### Arrays

Arrays have a fixed length and are rarely used directly in business code, where `List` is the norm.

```java
int[] nums = {3, 1, 2};
int[] zeros = new int[5];          // filled with 0 (false, null for other types)
nums.length;                       // a field, not a method
Arrays.sort(nums);
Arrays.toString(nums);             // "[1, 2, 3]" (printing nums gives "[I@1b6d3586")
nums[10];                          // ArrayIndexOutOfBoundsException, never undefined
```

### Control flow

`if`, `while`, `do/while`, `for (int i = 0; ...)`, `break`, `continue` are as in TS. Conditions must be `boolean`: `if (list.size())` does not compile, there is no truthiness at all.

The for-each loop is `for (String name : names)`, the equivalent of `for...of`. There is no `for...in`.

The modern `switch` is an expression with arrows and no fall-through:

```java
String label = switch (day) {
    case SATURDAY, SUNDAY -> "weekend";
    case FRIDAY -> {
        log("almost there");
        yield "nearly weekend";      // yield returns a value from a block
    }
    default -> "weekday";
};
```

The old `case X:` form with `break` still exists and still falls through. Prefer arrows.

### Operators worth knowing

- `==` on objects compares references. There is no `===`.
- Logical operators `&&`, `||`, `!` only take booleans and return booleans. `a || "default"` is not a thing, use `Objects.requireNonNullElse(a, "default")` or `Optional`.
- There is no `?.` and no `??`. Module 6 shows what replaces them.
- The ternary `cond ? a : b` works as in TS.
- `instanceof` has a pattern form: `if (obj instanceof String s && !s.isEmpty()) { ... }`.

## 3. Classes, interfaces and the object model

### A class in full

```java
package com.acme.bank;

import java.util.Objects;

public class Account {
    private static int created = 0;          // shared by every instance
    public static final String CURRENCY = "EUR";

    private final String id;                 // set once, in the constructor
    private long balanceCents;

    public Account(String id) {
        this(id, 0);                         // calls the other constructor
    }

    public Account(String id, long initialCents) {
        if (initialCents < 0) throw new IllegalArgumentException("negative");
        this.id = Objects.requireNonNull(id);
        this.balanceCents = initialCents;
        created++;
    }

    public void deposit(long cents) {
        if (cents <= 0) throw new IllegalArgumentException("cents must be > 0");
        balanceCents += cents;
    }

    public long getBalanceCents() { return balanceCents; }
    public String getId() { return id; }
    public static int created() { return created; }
}
```

Things that differ from TS:

- Fields are declared in the class body with their type. There are no parameter properties (`constructor(private id: string)`), but records (module 4) cover most of that need.
- Overloading is real: two constructors or methods with the same name and different parameter types are separate methods, chosen at compile time. There are no optional or default parameters, so overloads replace them.
- `this.` is optional when there is no ambiguity.
- Getters are plain methods named `getX()` / `isX()` by convention (the JavaBeans convention that frameworks like Jackson and Spring rely on). There is no `get x()` syntax.
- `private` really is private: enforced by the compiler and by the JVM.

### Access modifiers

| Modifier | Visible from |
| --- | --- |
| `public` | everywhere |
| `protected` | same package and subclasses |
| (none) | same package only, called package-private |
| `private` | the same top-level class only |

The default with no modifier is package-private, not public. This is the opposite of TS, where members are public unless stated otherwise. It is also useful: package-private classes are invisible outside their package, which is how Java code hides implementation details.

### Inheritance and polymorphism

```java
public abstract class Shape {
    public abstract double area();
    public String describe() { return getClass().getSimpleName() + " " + area(); }
}

public class Circle extends Shape {
    private final double r;
    public Circle(double r) { this.r = r; }

    @Override
    public double area() { return Math.PI * r * r; }
}
```

- Single inheritance of classes with `extends`, any number of interfaces with `implements`.
- `super(...)` calls the parent constructor. Since JDK 25 statements can come before it, as long as they do not touch `this` (handy for validating arguments first).
- `@Override` is optional for the compiler but always written. If you misspell the method or get a parameter type wrong, the annotation turns a silent new method into a compile error.
- All instance methods are virtual (dynamically dispatched) unless `final`, `private` or `static`.
- `final class` cannot be extended (`String` is final). `final` method cannot be overridden.

### Interfaces

```java
public interface PaymentGateway {
    Receipt charge(Money amount);              // abstract, implicitly public

    default Receipt chargeTwice(Money amount) {  // default method with a body
        charge(amount);
        return charge(amount);
    }

    static PaymentGateway fake() {             // static factory on the interface
        return amount -> new Receipt("fake", amount);
    }
}
```

Interfaces can hold abstract methods, `default` methods, `static` methods, `private` helper methods and constants. They cannot hold instance state. An interface with exactly one abstract method is a functional interface and can be implemented by a lambda (module 8), as `fake()` does above.

Abstract class or interface? Use an interface for a capability or contract. Use an abstract class only when subclasses must share state or constructor logic.

### Nominal typing, the big shift

TypeScript is structural: any object with the right shape satisfies an interface. Java is nominal: a class is a `PaymentGateway` only if it declares `implements PaymentGateway`. Two interfaces with identical methods are unrelated types.

```java
interface Named { String name(); }
record Person(String name) {}          // has name() but does not implement Named

Named n = new Person("Ada");           // compile error
```

This is why Java code declares more interfaces up front, and why adapters exist. On the plus side, renaming a method in an interface finds every real implementation, never an accidental look-alike.

### Object, equals, hashCode and toString

Every class extends `java.lang.Object`, which provides `equals`, `hashCode`, `toString` and `getClass`. The defaults use identity: two `Account` objects with the same fields are not `equals` and print as `Account@6d06d69c`.

If you override `equals`, you must override `hashCode` with the same fields. Hash-based collections (`HashMap`, `HashSet`) first look up the bucket by `hashCode`, then compare with `equals`. Break the contract and `set.contains(x)` returns false for an object that is in the set.

```java
@Override
public boolean equals(Object o) {
    return o instanceof Money m && cents == m.cents && currency.equals(m.currency);
}

@Override
public int hashCode() { return Objects.hash(cents, currency); }

@Override
public String toString() { return cents + " " + currency; }
```

Writing these by hand is tedious and error-prone. For value objects, use a record, which generates all three.

The contract in one line: equal objects must have equal hash codes. Unequal objects may share a hash code. Also, do not mutate a field used in `hashCode` while the object is a key in a map.

### Static members and utility classes

`static` fields and methods belong to the class. A class with only static methods (`Math`, `Collections`, `Objects`) is a utility class: give it a private constructor so nobody instantiates it. Where TS would export a bare function, Java needs a class to put it in.

### Nested classes

- A static nested class (`static class Node`) is a normal class scoped inside another. Use this by default.
- An inner class (no `static`) holds a hidden reference to the enclosing instance. Useful sometimes, and a common source of memory leaks.
- A local or anonymous class is declared inside a method. Lambdas replaced most anonymous classes.

### Immutability by default

Java does not make objects immutable for you, so the habit is explicit: `private final` fields, no setters, defensive copies of mutable inputs (`this.items = List.copyOf(items)`), and records for data. Immutable objects are thread-safe for free, which matters a lot more on the JVM than in Node (module 9).

## 4. Records, enums, sealed types and pattern matching

This module is where modern Java catches up with the way you model data in TypeScript. If you remember one thing: sealed interface + records + `switch` is Java's discriminated union.

### Records

A record is an immutable data carrier. One line gives you a constructor, private final fields, accessors, `equals`, `hashCode` and `toString`.

```java
public record Money(long cents, String currency) {}

var price = new Money(1999, "EUR");
price.cents();          // accessor is cents(), not getCents()
price.equals(new Money(1999, "EUR"));   // true, compares fields
price.toString();       // "Money[cents=1999, currency=EUR]"
```

You can add validation in a compact constructor, extra methods and static factories:

```java
public record Money(long cents, String currency) {
    public Money {                                  // compact constructor, no parameter list
        if (cents < 0) throw new IllegalArgumentException("negative amount");
        currency = currency.toUpperCase();          // you may reassign the parameters
    }

    public static Money eur(long cents) { return new Money(cents, "EUR"); }

    public Money plus(Money other) {
        if (!currency.equals(other.currency)) throw new IllegalArgumentException("currency mismatch");
        return new Money(cents + other.cents, currency);   // "withers" return a new instance
    }
}
```

Records cannot extend a class (they implicitly extend `Record`) but can implement interfaces. Their fields are shallowly immutable: a `List` component can still be mutated, so copy it in the compact constructor with `List.copyOf`. Use records for DTOs, value objects, map keys, and multiple return values. Keep regular classes for things with identity and changing state (an entity, a connection).

### Enums

A Java enum is a full class with a fixed set of instances, far richer than a TS enum or a string union.

```java
public enum Plan {
    FREE(0), PRO(1_500), TEAM(4_900);

    private final int monthlyCents;
    Plan(int monthlyCents) { this.monthlyCents = monthlyCents; }
    public int monthlyCents() { return monthlyCents; }

    public boolean isPaid() { return this != FREE; }
}

Plan.valueOf("PRO");      // parse, throws IllegalArgumentException if unknown
Plan.PRO.name();          // "PRO"
Plan.values();            // all constants, in declaration order
Plan.PRO.ordinal();       // 1, do not persist this, reordering breaks it
```

Enums are compared with `==` (each constant is a singleton), can implement interfaces, and have dedicated fast collections: `EnumSet` and `EnumMap`. A `switch` over an enum with all constants covered needs no `default`.

### Sealed types

A sealed class or interface lists exactly which types may extend it. The compiler then knows the full set of subtypes, the same way TypeScript knows every member of a union.

```ts
// TypeScript
type Payment =
  | { kind: "card"; last4: string }
  | { kind: "transfer"; iban: string }
  | { kind: "cash" };
```

```java
// Java
public sealed interface Payment permits Card, Transfer, Cash {}
public record Card(String last4) implements Payment {}
public record Transfer(String iban) implements Payment {}
public record Cash() implements Payment {}
```

If all the permitted types are in the same file, you can drop the `permits` clause. Subtypes must be `final` (records are), `sealed` themselves, or explicitly `non-sealed`.

### Pattern matching

`instanceof` and `switch` can test a type and bind a variable at the same time, and record patterns destructure:

```java
String describe(Payment p) {
    return switch (p) {
        case Card(String last4) -> "card ending " + last4;
        case Transfer(var iban) when iban.startsWith("FR") -> "French transfer";
        case Transfer t -> "transfer " + t.iban();
        case Cash _ -> "cash";
    };
}
```

- No `default` is needed: the switch is exhaustive because `Payment` is sealed. Add a fourth payment type and every switch that does not handle it stops compiling. That is the Java version of TS's `never` check.
- `when` adds a guard. Cases are checked top to bottom, so put specific cases before general ones (the compiler rejects a case that can never match).
- `_` (JDK 22+) is an unnamed pattern or variable for things you do not use, also handy in `catch (Exception _)` and lambdas.
- A `switch` on a reference throws `NullPointerException` for `null` unless you add `case null ->`.
- Record patterns nest: `case Order(Customer(var name, _), var total) -> ...`.

Single-type checks use the `instanceof` pattern:

```java
if (obj instanceof Card(var last4)) { ... }
if (!(obj instanceof String s)) return;
s.length();   // s is in scope here because the method returned otherwise
```

This style (data in records, behaviour in functions that switch over sealed types) is called data-oriented programming. It complements classic OOP: use polymorphic methods when the set of operations is fixed and types grow, sealed types with switch when the set of types is fixed and operations grow.

## 5. Generics

The syntax will look familiar. The semantics differ in three ways that matter.

```java
public class Box<T> {
    private final T value;
    public Box(T value) { this.value = value; }
    public T get() { return value; }
    public <R> Box<R> map(Function<? super T, ? extends R> f) { return new Box<>(f.apply(value)); }
}

Box<String> b = new Box<>("hi");     // <> is the diamond: type argument inferred
public static <T extends Comparable<T>> T max(List<T> items) { ... }   // generic method
```

### Difference 1: type erasure

Like TS, generic types are erased after compilation. At runtime, a `List<String>` and a `List<Integer>` are both just `List`. Consequences:

- You cannot write `new T()`, `new T[10]`, `x instanceof List<String>`, or overload `f(List<String>)` with `f(List<Integer>)`.
- When code needs the type at runtime (JSON libraries, dependency injection), it takes a `Class<T>` parameter: `mapper.readValue(json, User.class)`.
- Raw types (`List` with no type argument) exist for backward compatibility with pre-2004 code. Never write them. The compiler warns with "unchecked" for a reason.

### Difference 2: no primitives

Type arguments must be reference types: `List<Integer>`, not `List<int>`. Every element is a boxed object, which costs memory. For large numeric work use arrays or `IntStream`.

### Difference 3: invariance and wildcards

In TS, arrays are covariant: a `Dog[]` is assignable to `Animal[]`. In Java, generics are invariant: `List<Dog>` is not a `List<Animal>`, even though `Dog` extends `Animal`. Otherwise you could add a `Cat` to a list of dogs.

Wildcards give back flexibility where it is safe:

| Wildcard | Means | You can |
| --- | --- | --- |
| `List<? extends Animal>` | a list of some subtype of Animal | read elements as `Animal`, not add |
| `List<? super Dog>` | a list of Dog or some supertype | add `Dog`s, read only as `Object` |
| `List<?>` | a list of something | read as `Object` |

The rule of thumb is PECS: producer `extends`, consumer `super`. If a parameter gives you values, use `extends`. If it receives values, use `super`. `Collections.copy` reads it best:

```java
public static <T> void copy(List<? super T> dest, List<? extends T> src)
```

Bounded type parameters restrict what `T` can be: `<T extends Number>` lets you call `doubleValue()` on a `T`. Multiple bounds use `&`: `<T extends Number & Comparable<T>>`.

Arrays, by the way, are covariant in Java, and pay for it at runtime: storing a `Cat` in an `Animal[]` that is really a `Dog[]` throws `ArrayStoreException`. One more reason to prefer lists.

## 6. Exceptions, null and Optional

### Checked and unchecked exceptions

Java splits exceptions into two families, which is new if you come from TS where anything can be thrown and nothing is declared.

```text
Throwable
├── Error                        JVM problems (OutOfMemoryError), never catch
└── Exception                    checked: must be caught or declared
    ├── IOException, SQLException...
    └── RuntimeException         unchecked: no obligation
        └── IllegalArgumentException, IllegalStateException,
            NullPointerException, ArithmeticException...
```

A checked exception is part of the method signature. The compiler refuses to compile a call unless you catch it or declare it with `throws`:

```java
String read(Path p) throws IOException {         // declared
    return Files.readString(p);
}

String readOrEmpty(Path p) {
    try {
        return Files.readString(p);
    } catch (NoSuchFileException e) {            // most specific first
        return "";
    } catch (IOException e) {
        throw new UncheckedIOException("cannot read " + p, e);   // wrap, keep the cause
    } finally {
        log("done");
    }
}
```

Modern guidance, which most frameworks follow: throw unchecked exceptions for programming errors and business rule violations (`IllegalArgumentException` for bad input, `IllegalStateException` for wrong state, your own `extends RuntimeException` for domain errors). Use checked exceptions only when the caller can realistically recover. Lambdas do not mix well with checked exceptions, because standard functional interfaces do not declare any.

Rules that save debugging time:

- Never swallow an exception with an empty `catch`. At minimum log it or rethrow it.
- When wrapping, pass the original as the cause (`new X("msg", e)`), otherwise you lose the stack trace.
- Catch `Exception` only at a boundary (a request handler, a main loop). Never catch `Throwable` or `Error`.
- `catch (A | B e)` handles several types in one block.

### try-with-resources

Anything that implements `AutoCloseable` (files, streams, sockets, database connections, locks you wrap) should be opened in a try-with-resources. It closes them automatically in reverse order, even when an exception is thrown, like `using` in TS 5.2 or a `finally` you never forget.

```java
try (var reader = Files.newBufferedReader(path);
     var writer = Files.newBufferedWriter(out)) {
    reader.lines().map(String::toUpperCase).forEach(line -> write(writer, line));
}   // writer closed first, then reader
```

If both the body and `close()` throw, the body's exception wins and the other is attached as a suppressed exception (`e.getSuppressed()`).

### Null

Any reference can be null, and the type system does not track it. There is no `string | null`, no `?.`, no `??`, no non-null assertion. The tools you have:

- Validate at the boundary: `this.name = Objects.requireNonNull(name, "name");`
- Defaults: `Objects.requireNonNullElse(value, "default")`, `map.getOrDefault(key, 0)`.
- Put the constant first in comparisons: `"admin".equals(role)`.
- Return empty collections, never `null` collections.
- Return `Optional<T>` when "no result" is a normal outcome.
- Annotations like `@Nullable` (JSpecify is becoming the standard set) let IDEs and tools such as NullAway check nullness, closer to `strictNullChecks`. They are not enforced by `javac` itself.

When a `NullPointerException` happens, the message tells you exactly which expression was null (`Cannot invoke "String.length()" because "user.name" is null`), which makes them quick to fix.

### Optional

`Optional<T>` is a box that holds a value or nothing. It is meant for return types, to force the caller to think about absence.

```java
Optional<User> findByEmail(String email);

String city = repo.findByEmail(email)
    .map(User::address)          // like ?.address
    .map(Address::city)
    .filter(c -> !c.isBlank())
    .orElse("unknown");          // like ?? "unknown"

User u = repo.findByEmail(email)
    .orElseThrow(() -> new UserNotFound(email));

repo.findByEmail(email).ifPresent(this::sendWelcome);
```

- `Optional.of(x)` throws if `x` is null. `Optional.ofNullable(x)` accepts null. `Optional.empty()` is the empty one.
- `orElse(compute())` always evaluates `compute()`. Use `orElseGet(() -> compute())` when the default is expensive.
- `flatMap` chains a function that itself returns an `Optional`.
- Do not use `Optional` for fields, parameters or collection elements, and never return `null` from a method declared to return `Optional`. `get()` without a check defeats the purpose, prefer `orElseThrow()`.

## 7. Collections

The Collections Framework replaces JS arrays, `Map`, `Set` and objects used as dictionaries. Program against the interfaces, choose the implementation once:

```java
List<String> names = new ArrayList<>();
Map<String, Integer> stock = new HashMap<>();
Set<String> tags = new HashSet<>();
Deque<Integer> stack = new ArrayDeque<>();
```

### Which implementation

| Interface | Default choice | Alternatives |
| --- | --- | --- |
| `List` | `ArrayList` (like a JS array) | `LinkedList`, almost never worth it |
| `Set` | `HashSet` (no order) | `LinkedHashSet` (insertion order), `TreeSet` (sorted) |
| `Map` | `HashMap` (no order) | `LinkedHashMap` (insertion order, like a JS `Map`), `TreeMap` (sorted by key) |
| `Queue` / `Deque` | `ArrayDeque` (stack and queue) | `PriorityQueue` (heap) |

Two surprises for JS developers. `HashMap` does not keep insertion order, while JS `Map` and object keys do. If order matters, use `LinkedHashMap`. And `TreeMap` gives you a sorted map with range queries (`firstKey`, `headMap`, `ceilingKey`), which JS has no built-in for.

### Immutable versus mutable

```java
List<String> fixed = List.of("a", "b");        // immutable
fixed.add("c");                                // UnsupportedOperationException at runtime
Map<String, Integer> m = Map.of("a", 1, "b", 2);   // immutable, rejects null keys and values
List<String> copy = List.copyOf(mutableList);  // immutable snapshot
List<String> view = Collections.unmodifiableList(list);  // read-only view, still changes if list does
List<String> legacy = Arrays.asList("a", "b"); // fixed size, set allowed, add throws
```

The `List` type does not say whether it is mutable, so the error comes at runtime. A common convention: return immutable collections from methods, and copy what you receive if you store it.

### Everyday operations

```java
list.add("x"); list.get(0); list.set(0, "y"); list.remove("y"); list.size(); list.isEmpty();
list.contains("x"); list.indexOf("x"); list.subList(0, 2); list.sort(Comparator.naturalOrder());
list.removeIf(s -> s.isBlank());
list.getFirst(); list.getLast(); list.reversed();    // sequenced collections, JDK 21

map.put("k", 1); map.get("k");                // get returns null if absent
map.getOrDefault("k", 0);
map.putIfAbsent("k", 1);
map.merge(word, 1, Integer::sum);             // counting in one line
map.computeIfAbsent(key, k -> new ArrayList<>()).add(value);   // multimap
for (var e : map.entrySet()) { e.getKey(); e.getValue(); }
map.containsKey("k"); map.keySet(); map.values(); map.remove("k");
```

`remove` on a `List<Integer>` is a trap: `list.remove(1)` removes the element at index 1, `list.remove(Integer.valueOf(1))` removes the value 1.

Modifying a collection while iterating over it with for-each throws `ConcurrentModificationException`. Use `removeIf`, an explicit `Iterator` with `it.remove()`, or build a new collection.

### Sorting and comparing

A class that has a natural order implements `Comparable<T>` (`String`, numbers, dates do). Anything else is sorted with a `Comparator`:

```java
people.sort(Comparator.comparing(Person::lastName)
        .thenComparing(Person::firstName)
        .thenComparing(Person::age, Comparator.reverseOrder()));
```

A hand-written comparator returns a negative number, zero or a positive number like in JS `sort`. Never return `a - b` for ints, it overflows. Use `Integer.compare(a, b)`.

`HashMap` and `HashSet` rely on `equals` and `hashCode`. `TreeMap` and `TreeSet` rely on `compareTo` or the comparator instead, so a comparator inconsistent with `equals` makes the set drop elements it thinks are duplicates.

## 8. Lambdas and streams

### Lambdas and functional interfaces

A lambda in Java is not a free-floating function value. It is an instance of a functional interface, an interface with exactly one abstract method. The target type decides which interface it becomes.

```java
Comparator<String> byLength = (a, b) -> Integer.compare(a.length(), b.length());
Runnable task = () -> System.out.println("run");
Function<String, Integer> len = s -> s.length();
```

You will use the standard ones from `java.util.function` all the time:

| Interface | Signature | TS equivalent |
| --- | --- | --- |
| `Function<T, R>` | `R apply(T t)` | `(t: T) => R` |
| `BiFunction<T, U, R>` | `R apply(T t, U u)` | `(t: T, u: U) => R` |
| `Supplier<T>` | `T get()` | `() => T` |
| `Consumer<T>` | `void accept(T t)` | `(t: T) => void` |
| `Predicate<T>` | `boolean test(T t)` | `(t: T) => boolean` |
| `UnaryOperator<T>` | `T apply(T t)` | `(t: T) => T` |
| `BinaryOperator<T>` | `T apply(T a, T b)` | `(a: T, b: T) => T` |
| `Runnable` | `void run()` | `() => void` |
| `Callable<V>` | `V call() throws Exception` | `() => V` (may throw) |

There are primitive versions (`IntFunction`, `ToIntFunction`, `IntPredicate`...) that avoid boxing. Calling a lambda means calling the interface method: `len.apply("abc")`, not `len("abc")`.

Function types compose: `f.andThen(g)`, `f.compose(g)`, `p.and(q)`, `p.negate()`, `Predicate.not(String::isBlank)`.

Method references are shorthand for lambdas that just call one method:

| Form | Example | Lambda equivalent |
| --- | --- | --- |
| Static method | `Integer::parseInt` | `s -> Integer.parseInt(s)` |
| Method of a given object | `System.out::println` | `x -> System.out.println(x)` |
| Method of the argument | `String::toUpperCase` | `s -> s.toUpperCase()` |
| Constructor | `ArrayList::new` | `() -> new ArrayList<>()` |

Lambdas can read local variables only if they are effectively final (never reassigned). This is the closure rule that surprises JS developers most:

```java
int count = 0;
list.forEach(x -> count++);        // compile error
```

Use a stream operation (`count()`, `sum()`) instead, or an `AtomicInteger` if you really need a mutable counter.

### Streams

A `Stream` is a lazy pipeline over a source, the Java version of chaining `.filter().map().reduce()` on an array, with three differences: it is lazy, it is single-use, and it ends with a terminal operation that produces the result.

```java
record Order(String customer, String status, long totalCents, List<String> items) {}

List<String> bigSpenders = orders.stream()
    .filter(o -> o.status().equals("PAID"))
    .collect(Collectors.groupingBy(Order::customer, Collectors.summingLong(Order::totalCents)))
    .entrySet().stream()
    .filter(e -> e.getValue() > 100_000)
    .map(Map.Entry::getKey)
    .sorted()
    .toList();
```

Nothing runs until the terminal operation. Intermediate operations (`filter`, `map`, `flatMap`, `distinct`, `sorted`, `limit`, `skip`, `peek`, `takeWhile`, `dropWhile`) build the pipeline. Terminal operations (`toList`, `collect`, `forEach`, `reduce`, `count`, `sum`, `min`, `max`, `anyMatch`, `allMatch`, `noneMatch`, `findFirst`) run it. A stream cannot be reused after its terminal operation, so create a new one from the collection each time.

| JS array method | Stream equivalent |
| --- | --- |
| `map` | `map` |
| `filter` | `filter` |
| `flatMap` | `flatMap` (the function returns a `Stream`) |
| `reduce` | `reduce` or, more often, a collector |
| `find` | `filter(...).findFirst()` (returns an `Optional`) |
| `some` / `every` | `anyMatch` / `allMatch` |
| `includes` | `anyMatch(x -> x.equals(y))`, or `collection.contains` |
| `join(", ")` | `collect(Collectors.joining(", "))` |
| `slice(0, 3)` | `limit(3)` |
| `Object.groupBy` | `collect(Collectors.groupingBy(...))` |
| `Array.from({length: n}, (_, i) => i)` | `IntStream.range(0, n)` |

Collectors you will need:

```java
Collectors.toList()  // prefer .toList() (immutable) unless you need a mutable list
Collectors.toSet()
Collectors.toMap(User::id, Function.identity())       // throws on duplicate keys
Collectors.toMap(User::city, u -> 1, Integer::sum)    // merge function for duplicates
Collectors.groupingBy(User::city)                     // Map<String, List<User>>
Collectors.groupingBy(User::city, Collectors.counting())          // Map<String, Long>
Collectors.groupingBy(User::city, Collectors.mapping(User::name, Collectors.toSet()))
Collectors.partitioningBy(u -> u.age() >= 18)         // Map<Boolean, List<User>>
Collectors.joining(", ", "[", "]")
Collectors.summingLong(...), averagingDouble(...), summarizingInt(...)
```

Primitive streams (`IntStream`, `LongStream`, `DoubleStream`) avoid boxing and add `sum`, `average`, `range`, `rangeClosed`. Convert with `mapToInt` and back with `boxed()`.

Streams are for transforming data. Keep side effects out of `map` and `filter`, and do not turn every `for` loop into a stream: a plain loop is fine when it is clearer, needs to break early on complex conditions, or throws checked exceptions. `parallelStream()` splits work across CPU cores, which helps only for large CPU-bound computations and hurts for small or I/O work. Leave it alone until you have measured.

JDK 24 added gatherers for custom intermediate operations. The built-in ones cover common needs such as `stream.gather(Gatherers.windowFixed(3))` for chunking.

## 9. Concurrency

This is the deepest change of mental model. Node runs your JavaScript on one thread with an event loop, so two callbacks never touch the same object at the same time. The JVM runs many threads truly in parallel, sharing the same heap. Any mutable object reachable from two threads is a potential race condition.

### Threads and executors

You rarely create a `Thread` yourself. You submit tasks to an `ExecutorService` and get `Future`s back:

```java
try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
    Future<Integer> f = pool.submit(() -> expensiveComputation());
    int result = f.get();           // blocks until done, like await
}   // close() waits for submitted tasks to finish (JDK 19+)
```

### Virtual threads

Platform threads map one to one to OS threads, cost about a megabyte of stack each, and a server can run a few thousand at most. That is why the Java world built thread pools and reactive frameworks.

Virtual threads (final in JDK 21) are lightweight threads managed by the JVM. When a virtual thread blocks on I/O, the JVM unmounts it and reuses the carrier OS thread for another one. You can run millions of them, and you write plain blocking code:

```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    List<Future<String>> pages = urls.stream()
        .map(url -> executor.submit(() -> httpGet(url)))   // one virtual thread per task
        .toList();
    for (var page : pages) process(page.get());
}

Thread.ofVirtual().start(() -> handle(request));
Thread.startVirtualThread(() -> handle(request));
```

This gives you the throughput of async I/O without `async`/`await` colouring every function. Rules of thumb: use virtual threads for I/O-bound work (HTTP calls, database queries), never pool them (create one per task), and keep CPU-bound work on a fixed pool sized to the number of cores. Spring Boot switches its request handling to virtual threads with one property (module 11).

### CompletableFuture, the Promise equivalent

When you do want a callback-style pipeline, `CompletableFuture` is Java's Promise:

```java
CompletableFuture<User> user = CompletableFuture.supplyAsync(() -> loadUser(id));
CompletableFuture<List<Order>> orders = CompletableFuture.supplyAsync(() -> loadOrders(id));

CompletableFuture<Profile> profile = user
    .thenCombine(orders, Profile::new)          // like Promise.all for two
    .thenApply(Profile::withBadges)             // like .then(x => f(x))
    .exceptionally(e -> Profile.empty());       // like .catch

CompletableFuture.allOf(f1, f2, f3).join();     // like await Promise.all
user.thenCompose(u -> loadAvatarAsync(u));      // like .then returning a Promise (flatMap)
```

| Promise | CompletableFuture |
| --- | --- |
| `new Promise` / async function | `supplyAsync(supplier)` / `runAsync(runnable)` |
| `.then(x => value)` | `thenApply` |
| `.then(x => promise)` | `thenCompose` |
| `.then(sideEffect)` | `thenAccept` |
| `.catch` | `exceptionally` / `handle` |
| `Promise.all` | `allOf` (returns `Void`, read the futures afterwards) |
| `Promise.any` | `anyOf` |
| `await p` | `p.join()` (unchecked) or `p.get()` (checked) |

With virtual threads, many codebases now prefer plain blocking calls in virtual threads over long `CompletableFuture` chains, because stack traces and debugging stay readable. Structured concurrency (`StructuredTaskScope`) is the upcoming API for "run these subtasks and cancel the rest if one fails", still a preview feature in JDK 25.

### Shared state

When threads share mutable data, you need one of these, in order of preference:

1. Do not share. Immutable objects (records, `List.copyOf`) are always thread-safe.
2. Use a concurrent structure: `ConcurrentHashMap` (atomic `merge`, `compute`), `CopyOnWriteArrayList`, `BlockingQueue`, `AtomicInteger` / `AtomicLong` / `LongAdder`.
3. Lock: `synchronized` methods or blocks, or `ReentrantLock` from `java.util.concurrent.locks`.

```java
private int count = 0;
public void increment() { count++; }   // broken: read, add, write can interleave between threads

private final AtomicInteger count = new AtomicInteger();
public void increment() { count.incrementAndGet(); }   // correct

private final Map<String, Integer> hits = new ConcurrentHashMap<>();
hits.merge(path, 1, Integer::sum);     // atomic per key
```

`volatile` makes writes to a single field visible to other threads but does not make `count++` atomic. A plain `HashMap` written by several threads can corrupt itself silently, and `Collections.synchronizedMap` is a legacy option. Use `ConcurrentHashMap`.

`ScopedValue` (final in JDK 25) shares an immutable value with everything a thread calls during a bounded scope, like `AsyncLocalStorage` in Node. It replaces many uses of `ThreadLocal`.

## 10. Projects, tests and the standard library

### Build tools

Real projects use Maven or Gradle. Both download dependencies from Maven Central, compile, run tests and package a JAR. Both have a wrapper script (`./mvnw`, `./gradlew`) committed to the repository, so nobody installs the tool globally, like `npx` pinned to a version.

The standard layout, which both tools expect:

```text
my-app/
├── pom.xml                      (or build.gradle.kts)
├── src/main/java/com/acme/app/  production code, folders follow packages
├── src/main/resources/          config files, templates, static assets
├── src/test/java/com/acme/app/  tests, same packages as the code they test
└── target/                      build output (build/ with Gradle), ignored by git
```

A minimal `pom.xml` dependency section:

```xml
<dependencies>
  <dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>${junit.version}</version>   <!-- latest from Maven Central -->
    <scope>test</scope>             <!-- like devDependencies -->
  </dependency>
</dependencies>
```

A dependency is identified by `groupId:artifactId:version` (the "GAV" coordinates). Check Maven Central for current versions rather than copying them from tutorials.

| npm | Maven | Gradle |
| --- | --- | --- |
| `npm install` | `./mvnw dependency:resolve` (usually implicit) | implicit |
| `npm run build` | `./mvnw package` | `./gradlew build` |
| `npm test` | `./mvnw test` | `./gradlew test` |
| `npm ls` | `./mvnw dependency:tree` | `./gradlew dependencies` |
| `devDependencies` | `<scope>test</scope>` | `testImplementation` |

Maven is declarative XML with a fixed lifecycle (`validate`, `compile`, `test`, `package`, `verify`, `install`). Gradle uses a Kotlin or Groovy script and is faster on big builds. Spring Initializr generates either. If you have no preference, Maven is more common in enterprise code and easier to read.

### Testing with JUnit and AssertJ

JUnit is the Jest of Java. JUnit 6 (2025) kept the JUnit 5 API, called Jupiter, so tutorials for either apply. AssertJ gives the fluent assertions, Mockito the mocks.

```java
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class MoneyTest {

    @Test
    void addsAmountsInTheSameCurrency() {
        var total = Money.eur(150).plus(Money.eur(50));
        assertThat(total).isEqualTo(Money.eur(200));
    }

    @Test
    void rejectsNegativeAmounts() {
        assertThatThrownBy(() -> Money.eur(-1))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("negative");
    }

    @ParameterizedTest                       // like test.each
    @CsvSource({"100, 1.00", "5, 0.05"})
    void formats(long cents, String expected) {
        assertThat(Money.eur(cents).format()).isEqualTo(expected);
    }
}
```

`@BeforeEach` / `@AfterEach` map to `beforeEach` / `afterEach`, `@Nested` classes to `describe`, `@DisplayName` to the test name string. Test classes and methods can be package-private. Mockito: `var repo = mock(Repo.class); when(repo.find(1)).thenReturn(x); verify(repo).save(any());`.

### Standard library tour

The JDK ships with much more than Node's standard library. Before adding a dependency, check:

```java
// Dates and times: java.time (never java.util.Date or Calendar)
LocalDate.of(2026, 11, 30);                 // a date without time zone
LocalDateTime.now();                         // date and time, no zone
Instant.now();                               // a point on the UTC timeline, for timestamps
ZonedDateTime.now(ZoneId.of("Europe/Paris"));
Duration.ofMinutes(90); Period.ofDays(3);
date.plusDays(1).getDayOfWeek();
DateTimeFormatter.ISO_LOCAL_DATE.format(date);

// Files: java.nio.file
Path p = Path.of("data", "in.txt");
String text = Files.readString(p);
List<String> lines = Files.readAllLines(p);
Files.writeString(Path.of("out.txt"), text);
try (Stream<String> s = Files.lines(p)) { s.filter(l -> !l.isBlank()).count(); }

// HTTP client: java.net.http, like fetch
HttpClient client = HttpClient.newHttpClient();
HttpRequest req = HttpRequest.newBuilder(URI.create("https://example.org")).GET().build();
HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
res.statusCode(); res.body();
client.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body);

// Misc
Objects.equals(a, b); Objects.hash(a, b); Objects.requireNonNull(x);
UUID.randomUUID();
Random r = new Random(); r.nextInt(10);
Math.max(a, b); Math.floorMod(-7, 3);   // 2, a modulo that is never negative
```

There is no built-in JSON parser in the JDK. Jackson is the de facto standard (and Spring Boot's default), Gson the lighter alternative. Records serialise with Jackson out of the box.

Logging goes through a facade (SLF4J) with an implementation behind it (Logback in Spring Boot): `private static final Logger log = LoggerFactory.getLogger(MyClass.class); log.info("User {} created", id);`. The `{}` placeholders avoid building the string when the level is disabled.

Lombok is an annotation processor that generates getters, constructors and builders. You will meet it in older codebases. Records and modern IDEs remove most of the need for it in new code.

## 11. Spring Boot

Spring is to Java backends what NestJS is to Node, with one historical twist: NestJS borrowed most of its design from Spring. If you know NestJS, you already know the concepts. What changes is the vocabulary and how much Spring does for you at startup.

Spring Framework is the dependency injection container plus a large set of modules (web, data, security, messaging). Spring Boot sits on top. It picks sensible defaults, configures components automatically based on what is on the classpath (auto-configuration), embeds the web server (Tomcat by default) so the app runs as a plain `java -jar app.jar`, and groups dependencies into starters. Spring Boot 4 (November 2025) is built on Spring Framework 7 and requires Java 17 or later. The current release at the time of writing is 4.2.

### NestJS to Spring

| NestJS | Spring Boot |
| --- | --- |
| `@Module` | a package, plus `@Configuration` classes when you need explicit wiring |
| `@Injectable()` provider | `@Service`, `@Component`, `@Repository` (a bean) |
| constructor injection | constructor injection (no annotation needed with a single constructor) |
| `@Controller('tasks')` | `@RestController` + `@RequestMapping("/tasks")` |
| `@Get(':id')`, `@Param('id')` | `@GetMapping("/{id}")`, `@PathVariable` |
| `@Body()` with a DTO class | `@RequestBody` with a record |
| `@Query('page')` | `@RequestParam` |
| `ValidationPipe` + class-validator | `@Valid` + Bean Validation (`@NotBlank`, `@Size`, `@Email`...) |
| exception filter | `@RestControllerAdvice` with `@ExceptionHandler` |
| `ConfigService`, `.env` | `application.properties` / `application.yml`, environment variables, `@ConfigurationProperties` |
| guards | Spring Security filter chain |
| interceptors / middleware | `HandlerInterceptor`, servlet `Filter`, AOP aspects |
| TypeORM / Prisma | Spring Data JPA (Hibernate underneath), or Spring Data JDBC |
| `@nestjs/terminus` health checks | Actuator (`/actuator/health`, metrics, info) |
| `Test.createTestingModule` | `@SpringBootTest`, or test slices like `@WebMvcTest` |

### Creating a project

Generate it on [start.spring.io](https://start.spring.io) (or from IntelliJ, which calls the same service): Maven, Java 25, Spring Boot 4.2, and the dependencies Spring Web, Validation, Spring Data JPA, H2 Database and Actuator. You get a project with the standard layout, a Maven wrapper and one class:

```java
@SpringBootApplication
public class TasksApplication {
    public static void main(String[] args) {
        SpringApplication.run(TasksApplication.class, args);
    }
}
```

`@SpringBootApplication` turns on auto-configuration and component scanning of its package and every sub-package. Put it in the root package (`dev.learning.tasks`) and your other classes underneath, or Spring will not find them.

Spring Boot 4 split the old monolithic auto-configuration into smaller modules, so starters are more granular: `spring-boot-starter-webmvc` replaces the older `spring-boot-starter-web` (still there, deprecated), and each starter has a matching test starter (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`...). Jackson 3 is now the default JSON library. Expect older tutorials to use Boot 3 names.

Run it with `./mvnw spring-boot:run`. Tests with `./mvnw test`. Package with `./mvnw package`, then `java -jar target/tasks-0.0.1-SNAPSHOT.jar`.

### Beans and dependency injection

A bean is an object whose life cycle Spring manages. Classes annotated with a stereotype (`@Component`, `@Service`, `@Repository`, `@Controller`, `@RestController`, `@Configuration`) are discovered by component scanning, instantiated once (beans are singletons by default), and injected wherever a constructor asks for their type.

```java
@Service
public class TaskService {
    private final TaskRepository repository;   // injected
    private final Clock clock;

    public TaskService(TaskRepository repository, Clock clock) {   // no @Autowired needed
        this.repository = repository;
        this.clock = clock;
    }
}

@Configuration
class TimeConfig {
    @Bean                                   // like a NestJS factory provider (useFactory)
    Clock clock() { return Clock.systemUTC(); }
}
```

Prefer constructor injection with `final` fields. You will see `@Autowired` on fields in older code: it hides dependencies, makes unit tests harder (you cannot pass a mock to a constructor) and allows half-built objects. When two beans have the same type, choose with `@Primary` on one or `@Qualifier("name")` at the injection point.

Because beans are singletons shared by every request thread, never keep per-request state in a field of a service. This is the concurrency lesson of module 9 applied: a field that changes per request is a race condition.

### A REST controller

```java
@RestController
@RequestMapping("/api/tasks")
class TaskController {
    private final TaskService service;

    TaskController(TaskService service) { this.service = service; }

    @GetMapping
    List<TaskResponse> list(@RequestParam(defaultValue = "false") boolean openOnly) {
        return service.list(openOnly);
    }

    @GetMapping("/{id}")
    TaskResponse get(@PathVariable long id) {
        return service.get(id);                 // throws TaskNotFoundException if absent
    }

    @PostMapping
    ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        var created = service.create(request);
        return ResponseEntity.created(URI.create("/api/tasks/" + created.id())).body(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
}

record CreateTaskRequest(@NotBlank @Size(max = 200) String title) {}
record TaskResponse(long id, String title, boolean done, Instant createdAt) {}
```

Return values are serialised to JSON by Jackson. Records make perfect DTOs. Do not return JPA entities directly from controllers: you leak your database model, and lazy relations explode during serialisation.

Without `@Valid`, the validation annotations on the record are ignored, the equivalent of forgetting the `ValidationPipe`.

### Errors and status codes

Map exceptions to HTTP responses in one place:

```java
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(TaskNotFoundException.class)
    ProblemDetail notFound(TaskNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
```

`ProblemDetail` is the RFC 9457 error format (`type`, `title`, `status`, `detail`). Extending `ResponseEntityExceptionHandler` makes Spring use it for its own errors too, such as validation failures (400) and unsupported methods (405). Without a custom advice, the property `spring.mvc.problemdetails.enabled=true` does the same.

### Configuration

`src/main/resources/application.properties` (or `application.yml`) holds configuration. Every property can be overridden by an environment variable using relaxed binding: `app.tasks.max-open` becomes `APP_TASKS_MAXOPEN`. Profiles add files on top: `application-dev.properties` is loaded when `spring.profiles.active=dev`.

```properties
app.tasks.max-open=50
spring.threads.virtual.enabled=true
spring.mvc.problemdetails.enabled=true
management.endpoints.web.exposure.include=health,info
```

Bind your own settings to a typed record rather than scattering `@Value("${...}")` strings:

```java
@ConfigurationProperties(prefix = "app.tasks")
record TasksProperties(int maxOpen) {}

@SpringBootApplication
@ConfigurationPropertiesScan            // registers every @ConfigurationProperties class
public class TasksApplication { ... }
```

`spring.threads.virtual.enabled=true` makes Tomcat handle each request on a virtual thread. For a typical I/O-bound API that is the cheapest scalability win available.

### Data access with Spring Data JPA

JPA is the standard Java ORM API, Hibernate its usual implementation. Spring Data generates repository implementations from interfaces.

```java
@Entity
class Task {
    @Id @GeneratedValue
    private Long id;
    private String title;
    private boolean done;
    private Instant createdAt;

    protected Task() {}                     // JPA needs a no-argument constructor
    Task(String title, Instant createdAt) { this.title = title; this.createdAt = createdAt; }
    // getters, and methods like markDone()
}

interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByDoneFalseOrderByCreatedAtAsc();     // query derived from the method name
    long countByDoneFalse();

    @Query("select t from Task t where lower(t.title) like lower(concat('%', :q, '%'))")
    List<Task> search(String q);
}
```

`JpaRepository` already gives you `save`, `findById` (returns an `Optional`), `findAll`, `deleteById`, `count`, paging and sorting. Entities are regular mutable classes, not records, because JPA needs a no-argument constructor and mutable fields.

Put `@Transactional` on service methods that write, or that read several things that must be consistent. Inside a transaction, changes to a loaded entity are saved automatically at commit, no `save` call needed (dirty checking). Two traps:

- `@Transactional` works through a proxy around the bean. A method calling another `@Transactional` method of the same class bypasses the proxy, so the annotation on the inner one is ignored.
- Loading a list of entities, then touching a lazy relation on each one, runs one query per entity (the N+1 problem). Fetch what you need with a join fetch or an entity graph.

For schema changes, use Flyway or Liquibase migrations rather than letting Hibernate generate tables outside tests. H2 is an in-memory database for development and tests. Swap to PostgreSQL with one dependency and three properties (`spring.datasource.url`, `username`, `password`).

### Calling other services

`RestClient` is the fluent synchronous HTTP client. HTTP service interfaces go one step further, like a typed client generated from a description:

```java
@HttpExchange("https://api.example.org")
interface WeatherClient {
    @GetExchange("/forecast/{city}")
    Forecast forecast(@PathVariable String city);
}

@SpringBootApplication
@ImportHttpServices(types = WeatherClient.class)   // Spring creates the implementation
public class TasksApplication { ... }
```

Add `spring-boot-starter-restclient` for these. `WebClient` is the reactive equivalent, which you only need with WebFlux. With virtual threads, the blocking `RestClient` is the simpler default.

### Testing a Spring Boot app

Spring Boot tests come in layers. Use the narrowest one that answers your question, because each loads less and runs faster.

| Annotation | Loads | Use it for |
| --- | --- | --- |
| none (plain JUnit + Mockito) | nothing | service logic, by passing mocks to the constructor |
| `@WebMvcTest(TaskController.class)` | web layer only | routes, status codes, JSON, validation |
| `@DataJpaTest` | JPA, repositories, an embedded database | queries |
| `@SpringBootTest` | the whole application | wiring and end-to-end smoke tests |

```java
@WebMvcTest(TaskController.class)
class TaskControllerTest {
    @Autowired MockMvcTester mvc;
    @MockitoBean TaskService service;        // replaces the real bean with a Mockito mock

    @Test
    void returns404WhenTaskIsMissing() {
        given(service.get(42)).willThrow(new TaskNotFoundException(42));
        assertThat(mvc.get().uri("/api/tasks/42")).hasStatus(HttpStatus.NOT_FOUND);
    }
}
```

`@MockitoBean` replaced the older `@MockBean`, which you will still see in Boot 3 code. `MockMvcTester` is the AssertJ-flavoured version of `MockMvc`.

### Where the pieces go

```text
dev.learning.tasks
├── TasksApplication.java        @SpringBootApplication, main()
├── TasksProperties.java         @ConfigurationProperties record
├── Task.java                    @Entity
├── TaskRepository.java          Spring Data interface
├── TaskService.java             @Service, business rules, @Transactional
├── TaskController.java          @RestController, HTTP only
├── CreateTaskRequest.java       request DTO record with validation
├── TaskResponse.java            response DTO record
├── TaskNotFoundException.java   domain exceptions, mapped to 404 and 409
├── TooManyOpenTasksException.java
└── ApiExceptionHandler.java     @RestControllerAdvice
```

For a small service, packaging by feature (one package per domain concept) beats the layered `controllers/`, `services/`, `repositories/` split, because it lets you keep most classes package-private.

The guided exercise in [`spring-boot-demo/EXERCISE.md`](spring-boot-demo/EXERCISE.md) rebuilds this API step by step, and [`spring-boot-demo/`](spring-boot-demo/) holds the finished reference project with its tests.

## TS habits that break in Java

A checklist of the bugs and code review comments a TS developer collects in their first weeks.

| TS habit | In Java |
| --- | --- |
| `a === b` on strings | `a.equals(b)`. `==` compares references. |
| `==` on numbers from a map or list | Those are `Integer` objects, use `equals`. Works below 128, breaks above. |
| Truthiness, `if (list.length)` | Conditions must be `boolean`: `if (!list.isEmpty())`. |
| `x ?? y`, `x?.y` | `Objects.requireNonNullElse`, `Optional.ofNullable(x).map(...)`, or an explicit check. |
| `7 / 2` is 3.5 | It is 3. Make one side a double. |
| Numbers never overflow silently in practice | `int` overflows at about 2.1 billion. Use `long`, or `Math.addExact`. |
| Template literals | `"...%s...".formatted(x)` or `+`. |
| Structural typing | Nominal: implement the interface explicitly. |
| Members public by default | No modifier means package-private. |
| Optional parameters `f(a, b?)` | Overloads, or a builder for many options. |
| Object literal `{ id: 1 }` as an ad-hoc type | Declare a record. |
| `Map` keeps insertion order | `HashMap` does not. Use `LinkedHashMap`. |
| Mutating a captured variable in a callback | Lambdas only capture effectively final variables. |
| `arr.map(...)` returns an array | `stream().map(...)` returns a stream. Finish with `.toList()`. |
| Reusing an array after `.map` | A stream is single-use. |
| `throw "error"` | Only `Throwable` subclasses can be thrown. |
| Unchecked everything | Checked exceptions must be caught or declared. |
| `as` casts are free | A wrong cast throws `ClassCastException` at runtime. |
| One thread, no data races | Shared mutable state needs atomics, concurrent collections or locks. |
| `List.of` style immutability is a type | It is a runtime check. `add` compiles and then throws. |
| `JSON.parse` built in | Add Jackson (Spring Boot includes it). |
| `Date` | `java.time`: `Instant`, `LocalDate`, `ZonedDateTime`. |
| Field injection looks shorter | Constructor injection, `final` fields. |

## Where to go next

- [dev.java](https://dev.java/learn/), the official Java tutorials, up to date with JDK 25.
- [JDK 25 API documentation](https://docs.oracle.com/en/java/javase/25/docs/api/), to look up any class.
- [OpenJDK JEP index](https://openjdk.org/jeps/0), to read the reasoning behind each language feature.
- Joshua Bloch, Effective Java, 3rd edition (2018). Older than records and virtual threads, still the best book on writing idiomatic Java.
- [Spring Boot reference documentation](https://docs.spring.io/spring-boot/reference/) and the [Spring guides](https://spring.io/guides).
