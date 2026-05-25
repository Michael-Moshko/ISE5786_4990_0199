# AI Agent Rules — ISE Ray Tracer Project

This file contains **mandatory coding rules** for this project.
Every time you generate or modify Java code in this project, you **must** follow all rules below without exception.

---

## 0. Language Clarity — Mandatory

All text written in this project (JavaDoc, inline comments, exception messages, and test messages) **must use simple, easy-to-understand English**. This rule applies everywhere, every time.

### What this means

- Use **short sentences** and **everyday words**. If a simpler word exists, use it.
- **Avoid** academic, mathematical, or very technical language unless it is a standard Java or math term that a student already knows (e.g., "unit vector", "dot product").
- **Never** put raw math formulas (e.g., `P₀ + t·v̂`, `n·(Q - P₀) / n·v`) in comments or JavaDoc.
- **Never** use abbreviations like "DIP", "RDD", "w.r.t.", or design pattern names like "Composite pattern" in comments — write out what the code does in plain words instead.
- **Avoid** words like "degenerate", "centralises", "scalar parameter", "coincides", "collinear" when there is a simpler way to say the same thing.
- **Do not** reference internal variable names or parameter values (like `t > 0`, `t = height`) in the main description — explain the meaning in words.

### Examples

```java
// BAD: too technical / uses formula
// Compute t = n·(Q - P₀) / n·v
// Guard against P₀ == _point (subtract would throw for zero vector)

// GOOD: plain English
// Find how far along the ray the hit point is.
// If the ray start is exactly on the reference point, there is no hit.
```

```java
// BAD: high-level jargon
// Centralises the responsibility for ray-intersection computations.
// Defined as an abstract class (rather than an interface) to allow future
// additions of shared fields or default behaviour without breaking the hierarchy.

// GOOD: plain English
// Base class for all shapes that a ray can hit.
// This is an abstract class so we can add shared fields or helpers later
// without breaking anything.
```

```java
// BAD: uses uncommon word
if (xyz.equals(Double3.ZERO))
    throw new IllegalArgumentException("Zero vector is not allowed"); // fine, but the COMMENT above it

// BAD inline comment:
// scalar parameter t > 0 (i.e., in front of the ray origin)

// GOOD:
// only points that are in front of the ray start are returned
```

### When in doubt

If you are not sure whether a sentence is too hard, re-read it and ask: *would a student who just started the course understand this without looking anything up?* If the answer is no, rewrite it.

---

## 1. Language & Platform

- Language: **Java** only.
- Follow **Java style** for brace placement (opening brace on the same line as the statement).

```java
// Correct
if (condition) {
    doSomething();
} else {
    doSomethingElse();
}
```

---

## 2. Naming Conventions (Mandatory)

| Element | Convention | Example |
|---|---|---|
| Classes / Types | PascalCase | `MyClass` |
| Methods, local vars, params | camelCase | `myVariable` |
| Instance fields | camelCase with leading `_` | `_myField` |
| Static (class) fields | camelCase with leading `s_` | `s_myStaticField` |
| Constants (`static final`) | UPPER_CASE with underscores | `MY_CONSTANT` |

---

## 3. Design Principles

- **Immutability**: All objects in the primitives and geometry packages must be **immutable**. All fields must be `final`. Every operation must return a **new object**, never mutate `this`.
- **DRY**: Never duplicate code. Reuse methods from the same class or parent class via delegation. Do **not** copy-paste logic.
- **Delegation**: In `equals`, `hashCode`, and operations, delegate to field objects (e.g., call `_xyz.equals(...)`) rather than re-implementing the logic.
- **No getters for geometry classes**: Do not add getter methods or `equals`/`hashCode` to geometry body classes (`Sphere`, `Plane`, `Triangle`, etc.).
- **`toString` for geometry**: Not required but recommended for debugging.

---

## 4. Floating-Point Comparisons (Critical)

- **Never** compare doubles directly to zero with `== 0`.
- Always use `Util.isZero(value)` for zero checks.
- Use `Util.alignZero(value)` when you need a relative comparison (`<`, `>`, `<=`, `>=`).

```java
// Wrong
if (result == 0) { ... }

// Correct
if (isZero(result)) { ... }
```

---

## 5. Zero Vector Rule

- A zero vector `(0, 0, 0)` is **forbidden** in this project.
- The `Vector` constructor **must** throw `IllegalArgumentException` if the provided coordinates equal `Double3.ZERO`.
- Check using `Double3` comparison, not by comparing individual doubles.

```java
// In Vector constructor:
if (xyz.equals(Double3.ZERO))
    throw new IllegalArgumentException("Zero vector is not allowed");
```

---

## 6. `equals`, `hashCode`, `toString` — Mandatory Pattern

Every class that needs `equals` must follow this exact pattern:

```java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    // Cast, then delegate to field's equals
    MyClass other = (MyClass) obj;
    return _field.equals(other._field);
}

@Override
public int hashCode() {
    return Objects.hash(_field1, _field2);
}

@Override
public String toString() {
    // Concise, useful representation
}
```

- Use `getClass()` (not `instanceof`) so that subclasses are never considered equal to their parent.
- `equals` and `hashCode` must be **consistent**: equal objects must have equal hash codes.
- For `Vector`, inherit `hashCode` from `Point` — no need to override.
- For `Double3` (a record), equality already uses `Util.isZero()` on each component.

---

## 7. Constructors

- Classes `Point` and `Vector` must have **two constructors**:
  1. One that accepts three `double` coordinates.
  2. One that accepts a `Double3` object.
- Class `Ray`: normalize the direction vector in the constructor before storing it (do not assume the incoming vector is already normalized).
- Class `Plane`: provide two constructors:
  1. Three points (leave full implementation for later stages if not yet required).
  2. A point and a normal vector — normalize the normal before storing it.

---

## 8. Performance — Squared Methods

- Provide both a `lengthSquared()` and a `length()` method on `Vector`.
- Provide both `distanceSquared()` and `distance()` on `Point`.
- `length()` should call `lengthSquared()` internally (DRY + performance).
- Same pattern for `distanceSquared` / `distance`.

---

## 9. Package Structure & Class Hierarchy

```
primitives/
    Util.java         (provided, do not modify)
    Double3.java      (provided, do not modify)
    Point.java
    Vector.java
    Ray.java

geometries/
    api/
        Geometry          (abstract) — declares +getNormal(Point):Vector
    impl/
        Plane             extends Geometry
        Polygon           extends Geometry  (provided)
            Triangle      extends Polygon
        RadialGeometry    (abstract) extends Geometry — field: #radius:double
            Sphere        extends RadialGeometry — field: -center:Point
            Tube          extends RadialGeometry — field: #axis:Ray
                Cylinder  extends Tube        — field: -height:double
```

### Key hierarchy rules
- `Geometry` is the **only** class in the `api` sub-package. Everything else is in `impl`.
- **Respect DIP**: high-level code depends on `Geometry` (the abstraction), not on concrete classes.
- `Polygon` is **provided** — do not modify it. `Triangle` simply extends `Polygon` with `vertices.size() == 3`.
- `RadialGeometry` is abstract; it holds the shared `radius` field for `Sphere`, `Tube`, and `Cylinder`.
- `Tube` holds an `axis` of type `Ray`; `Cylinder` adds a `height` field.

### `getNormal` rules
- **Default for all classes**: return `null` (temporary stub until intersection is implemented).
- **`Plane`**: `getNormal(Point)` returns the stored `_normal` field (always non-null, already normalized).
- **`Sphere`, `Tube`, `Cylinder`**: return `null` for now; full implementation comes in a later stage.

---

## 10. JavaDoc — Mandatory

- Write JavaDoc for **every** class, field, and method.
- **Exception**: Do NOT add JavaDoc to `@Override` methods or interface implementations — write it only at the declaration (in the interface or abstract class).
- JavaDoc must be **external** — describe *what* and *why*, never *how* (no loops, formulas, or algorithm details).
- All JavaDoc must be written **in English**.
- Include `@param`, `@return`, and `@throws` tags where applicable.

```java
/**
 * Computes the squared length of this vector.
 * <p>
 * Use this method when comparing lengths, to avoid the cost of a square root.
 * </p>
 * @return the squared length of this vector as a {@code double}
 */
public double lengthSquared() { ... }
```

---

## 11. General Code Style

- Correct **indentation** is mandatory (use the IDE auto-formatter: `Ctrl+Alt+L` in IntelliJ, `Ctrl+Shift+F` in Eclipse).
- Correct **spacing** is mandatory — both inline and between lines.
- **Only one blank line** is allowed between methods or sections; never use multiple consecutive blank lines.
- Use **meaningful names** — no single-letter variables except in very small mathematical expressions.
- Do not use `instanceof` for type checking in `equals` (use `getClass()` instead).

---

## 12. What Is Already Provided (Do Not Re-implement)

The following classes/files are provided and fully tested. **Do not modify or re-implement them**:
- `Util` — floating-point helpers (`isZero`, `alignZero`, etc.)
- `Double3` — immutable triple of doubles
- `Polygon` — provided geometry; `Triangle` simply extends it
- `PolygonTests` — the reference test class; study it carefully to understand the required test design style
- `Main` — entry point provided for testing

Study them to understand the expected code style and JavaDoc format.

---

## 13. Appendix C — Coding Conventions (Official Course Summary)

This is the official appendix from the course. It reinforces and summarises the rules above.

### C.1 Naming

| Element | Convention |
|---|---|
| Classes | `PascalCase` |
| Methods | `camelCase` |
| Variables | `camelCase` |
| Parameters | `camelCase` |
| Instance fields | `_fieldName` |
| Static fields | `s_fieldName` |
| Constants | `UPPER_CASE` |

### C.2 Formatting

- **Brace style**: Java style — opening brace on the same line.
- **Indentation**: must be correct at all times; use the IDE auto-formatter.
- **Operator spacing**: spaces around all operators.
- **Blank lines**: maximum **one** consecutive blank line anywhere in the file.

### C.3 JavaDoc Rules

Write JavaDoc **before** every:
- Class declaration
- Field declaration
- Method declaration

Do **not** write JavaDoc for:
- `@Override` methods
- Interface/abstract method implementations in concrete classes (write it only at the declaration site)

All JavaDoc must be in **English only**.
Write the JavaDoc immediately after defining the class/method/field header — before writing the body.

### C.4 Core Design Principles

**Immutability**
- All fields are `final`.
- No setters.
- Every operation returns a new object.

**DRY (Don't Repeat Yourself)**
- No duplicated code.
- Always reuse existing methods rather than re-implementing logic.

**Efficiency**
- Avoid creating unnecessary temporary objects.
- Prefer `lengthSquared()` over `length()` when only comparison is needed (no sqrt required).
- Same logic applies to `distanceSquared()` vs `distance()`.

---

## 14. JUnit 5 (Jupiter) — Testing Framework

### 14.1 Dependency

The project uses **JUnit 5 (Jupiter)**. Add the JUnit 5 library to the project build path before writing any tests. Do **not** use JUnit 4 or JUnit 6.

### 14.2 Test Folder Structure

```
<project root>/
    src/                          ← production source root
        primitives/
        geometries/
            api/
            impl/
    unittests/                    ← test source root (separate from src)
        primitives/
            PointTests.java
            VectorTests.java
            RayTests.java
        geometries/
            PolygonTests.java     (provided — do not modify)
            PlaneTests.java
            TriangleTests.java
            SphereTests.java
            TubeTests.java
            CylinderTests.java
```

- The `unittests` folder is a **separate source root** marked as a test sources folder.
- Package names inside `unittests` **must exactly match** the package names in `src`. This means:
  - No `import` statement is needed for the class under test.
  - Package-private members of the tested class are accessible from the test class.
- **Do not** copy tests from `Main` into the unit-test modules. Write fresh JUnit tests.

### 14.3 Test Class Naming

Each test class is named after the class under test, with the suffix `Tests`:

| Production class | Test class |
|---|---|
| `Point` | `PointTests` |
| `Vector` | `VectorTests` |
| `Ray` | `RayTests` |
| `Plane` | `PlaneTests` |
| `Sphere` | `SphereTests` |
| `Tube` | `TubeTests` |
| `Cylinder` | `CylinderTests` |
| `Triangle` | `TriangleTests` |

### 14.4 Test Method Naming

Each test method is named after the method it tests, with the prefix `test`:

```java
@Test
void testAdd() { ... }

@Test
void testNormalize() { ... }

@Test
void testGetNormal() { ... }
```

---

## 15. Test-Driven Design (TDD) — Mandatory Workflow

Stage 2 and Stage 3 follow strict TDD:

1. **Design** — define class headers and method signatures according to the architecture.
2. **Write tests** — write all JUnit tests based on requirements and the design (before implementing the body).
3. **Implement** — only after tests are written, implement the method bodies.

> **Critical**: Tests are written *after* the architecture is defined (signatures exist), but *before* the implementation. Never write tests to match an existing buggy implementation — find the real bug.

---

## 16. EP & BVA — Test Design Methodology

### 16.1 Equivalence Partitions (EP)

Group all possible inputs into equivalence classes where all values in a class behave identically. Choose **one representative value** per class — do not test every value.

### 16.2 Boundary Value Analysis (BVA)

Also test values at the boundaries of equivalence classes (e.g., zero length, zero angle, degenerate shapes).

### 16.3 Goal

The goal is a **small but representative** set of tests — not maximum coverage by quantity. Avoid redundant tests that cover the same equivalence class.

### 16.4 Test Case Structure (AAA)

Every `@Test` method must follow the **Arrange → Act → Assert** pattern:

```java
@Test
void testSubtract() {
    // ============ Equivalence Partitions Tests ==============
    // TC01: Subtract two different points — result is a vector
    // Arrange
    Point p1 = new Point(1, 2, 3);
    Point p2 = new Point(4, 6, 5);
    // Act + Assert
    assertEquals(new Vector(3, 4, 2), p2.subtract(p1), "subtract() wrong result");

    // =============== Boundary Values Tests ==================
    // TC02: Subtracting a point from itself — must throw (zero vector)
    assertThrows(IllegalArgumentException.class,
                 () -> p1.subtract(p1),
                 "subtract() must throw for equal points");
}
```

### 16.5 Section Headers in Test Methods

Every test method that contains both EP and BVA cases **must** include the following section-header comments, exactly as shown:

```java
// ============ Equivalence Partitions Tests ==============
// ...
// =============== Boundary Values Tests ==================
// ...
```

If a test has only EP or only BVA cases, include only the relevant header.

### 16.6 Test Case Labels

Label every individual test case with a comment directly above it:

```java
// TC01: Brief description of the scenario
```

Numbering is continuous within a test method (TC01, TC02, …).

---

## 17. getNormal — Implementation & Testing Rules

### 17.1 TDD Order

Write the `getNormal` **tests first**, then implement the method bodies.

### 17.2 Classes Requiring getNormal Implementation

| Class | Implementation required |
|---|---|
| `Plane` | Yes — returns stored `_normal` (already normalized) |
| `Sphere` | Yes — compute the outward normal at the given surface point |
| `Tube` | Yes — compute the normal on the tube's curved surface |
| `Cylinder` | Yes — override `Tube`'s normal for the flat caps too |
| `Triangle` | No new impl — inherited from `Polygon`; still **must have tests** |

### 17.3 Choosing Good Test Data

- Prefer planes parallel to an axis (e.g., `z = 0`, `x = 5`).
- Prefer points that produce vectors with simple coordinates, e.g., `(0, 3, 4)`, `(3, 4, 0)`.
- Use Pythagorean triples (3-4-5, 5-12-13) when you need to verify vector lengths easily.
- Choose data so that the expected result can be computed **by hand** without error.

### 17.4 What to Assert for getNormal

- **Primitives tests**: use `assertEquals` with an exact expected value (delegate to `equals()`).
- **Geometry tests**: prefer asserting *properties* of the result rather than exact equality, for example:
  - The returned vector has length 1: `assertEquals(1.0, normal.length(), DELTA, "...")`
  - The vector is perpendicular to a known edge: `assertEquals(0.0, normal.dotProduct(edge), DELTA, "...")`
  - Individual coordinates where easily computable.

---

## 18. JUnit Assertion Guidelines

Use the JUnit 5 assertion that best matches the intent:

| Scenario | Use |
|---|---|
| Comparing two objects (Point, Vector, …) | `assertEquals(expected, actual, message)` |
| Comparing doubles / floats | `assertEquals(expected, actual, DELTA, message)` |
| Checking a boolean condition | `assertTrue(condition, message)` or `assertFalse` |
| Method must throw a specific exception | `assertThrows(ExceptionType.class, () -> ..., message)` |
| Method must not throw | `assertDoesNotThrow(() -> ..., message)` |
| Result must be `null` | `assertNull(result, message)` |
| Result must not be `null` | `assertNotNull(result, message)` |
| Same object reference | `assertSame(expected, actual, message)` |

**Rules:**
- Always pass a descriptive `message` string as the last argument — it will be shown on failure.
- **Never** use `assertTrue(a.equals(b))` — use `assertEquals(a, b, ...)` instead.
- **Never** use `assertTrue(x == y)` for numeric comparison — use `assertEquals(x, y, DELTA, ...)`.
- **Never** use `assertEquals(null, result)` — use `assertNull(result, ...)`.
- Use `fail(message)` only as a last resort when no other assertion fits.
- Define floating-point tolerance as a shared constant: `private static final double DELTA = 1e-10;`
- Tests must always pass 100 %. If a test fails, find the bug in the **production code** (or in the test data) — never change the assertion to force it to pass.

---

## 19. Stage 3 — Intersection Computations

Stage 3 builds directly on the geometric model from Stage 2. **Do not change** the existing geometric model; only add intersection-computation capability to it. The transition is from a model that represents data to one that also performs intersection calculations.

### 19.1 Purpose

- Until now the model only held data and basic operations.
- Stage 3 adds **behaviour**: ray–geometry intersection calculations.
- The `Intersectable` abstraction centralises the responsibility for intersection computations.
- `Geometry` (already abstract) participates in this structure; every concrete geometry will implement `findIntersections`.

### 19.2 Workflow (TDD, strict order)

1. **Add skeletons** — add a stub `findIntersections` method (returns `null`) to every geometry class.
2. **Write tests** — write all JUnit intersection tests based on the EP/BVA cases documented below, before any real implementation.
3. **Implement** — implement the actual logic only after the tests exist.
4. **Refactor** — after all implementations pass, extract `Ray.getPoint(double t)` (see §22) and update every intersection method to use it.

---

## 20. Updated Architecture — `Intersectable` Abstraction

Stage 3 introduces `Intersectable` as an **abstract class** (not an interface) in the `geometries/api` package. Choosing an abstract class (rather than an interface) is a deliberate design decision to allow future additions of shared fields or default implementations without breaking the hierarchy.

### 20.1 Updated Package Structure

```
primitives/
    Util.java         (provided — do not modify)
    Double3.java      (provided — do not modify)
    Point.java
    Vector.java
    Ray.java          ← add getPoint(double t) in Stage 3

geometries/
    api/
        Intersectable   (abstract) — declares +findIntersections(Ray):List<Point>
        Geometry        (abstract) extends Intersectable — declares +getNormal(Point):Vector
    impl/
        Plane           extends Geometry
        Polygon         extends Geometry  (provided — do not modify)
            Triangle    extends Polygon
        RadialGeometry  (abstract) extends Geometry — field: #radius:double
            Sphere      extends RadialGeometry — field: -center:Point
            Tube        extends RadialGeometry — field: #axis:Ray
                Cylinder extends Tube         — field: -height:double
        Geometries      ← NEW — field: -geometries:List<Intersectable>
                            implements findIntersections by aggregating results
```

- `Intersectable` is the **only new class in `api`**; `Geometry` moves to extend it.
- `Geometries` is a new concrete class in `impl` that holds a list of `Intersectable` objects and delegates `findIntersections` to each one, collecting all intersection points.
- **Respect DIP**: fields, parameters, and return types use `List<Point>` and `List<Intersectable>` — never `ArrayList` or `LinkedList` directly.

### 20.2 `findIntersections` Signature

```java
/**
 * Finds all intersection points between this geometry and the given ray.
 *
 * @param ray the ray to intersect with
 * @return an immutable list of intersection points, or {@code null} if there are none
 */
public abstract List<Point> findIntersections(Ray ray);
```

- Return `null` (not an empty list) when there are no intersections. This is the convention used throughout the project.
- Only return points **in front of the ray origin** (i.e., where the parameter `t > 0`). Points behind the origin (`t ≤ 0`) must be discarded.

---

## 21. Java Collections — Usage Guidelines

Use `List<T>` as the abstraction for all fields, parameters, and return types. Never depend on a concrete collection type in the API.

| Situation | Use |
|---|---|
| Field / parameter / return type | `List<T>` |
| Need to add elements dynamically | `new ArrayList<>()` |
| Content known at creation time, no modification needed | `List.of(...)` |

- `List.of(...)` (available since Java 9) produces an **immutable** list. Any attempt to add or remove elements throws a runtime exception. Use it whenever the list contents are fixed at the moment of creation (e.g., the result list of a `findIntersections` call with known points).
- `ArrayList` is the preferred mutable implementation when elements are added iteratively (e.g., when `Geometries.findIntersections` collects results across multiple child geometries).
- This separation implements DIP: the design is defined in terms of `List`, and the concrete implementation (`ArrayList`, etc.) is a replaceable internal detail.

---

## 22. `Ray.getPoint(double t)` — Refactoring

After implementing all `findIntersections` methods, extract the repeated calculation of a point on the ray into a dedicated method on `Ray`.

### 22.1 Motivation

Every intersection algorithm computes:

```
P = P₀ + t · v̂
```

repeatedly. Repeating this in every class violates **DRY**. By **RDD** (Responsibility-Driven Design), the calculation belongs to `Ray` since it is naturally a ray operation.

### 22.2 Method Contract

```java
/**
 * Returns the point on the ray at the given parameter value.
 * <p>
 * If {@code t} is so close to zero that the resulting scaled direction
 * vector would be a zero vector, the ray origin is returned instead.
 * </p>
 *
 * @param t the scalar parameter along the ray direction
 * @return the point {@code P₀ + t·v̂}
 */
public Point getPoint(double t) { ... }
```

### 22.3 Implementation Notes

- Wrap the calculation in a `try-catch` for `IllegalArgumentException`.
- If multiplying `t` by the (normalised) direction vector produces a near-zero vector, the `Vector` constructor throws. In that case, return the ray origin `_p0`.
- This guard prevents a zero vector from silently propagating through the rest of the computation.
- After adding `getPoint`, update **every** `findIntersections` implementation to use it and remove any inline `P₀ + t·v̂` expressions.
- Add `testGetPoint` to `RayTests` with appropriate EP and BVA cases.

---

## 23. Updated Test Folder Structure (Stage 3)

```
<project root>/
    src/
        primitives/
        geometries/
            api/
            impl/
    unittests/
        primitives/
            PointTests.java
            VectorTests.java
            RayTests.java          ← add testGetPoint
        geometries/
            PolygonTests.java      (provided — do not modify)
            PlaneTests.java        ← add testFindIntersections
            TriangleTests.java     ← add testFindIntersections
            SphereTests.java       ← add testFindIntersections
            TubeTests.java         ← add testFindIntersections  (bonus)
            CylinderTests.java     ← add testFindIntersections  (bonus)
            GeometriesTests.java   ← NEW: tests for Geometries.findIntersections
```

New test class naming follows the same rule (suffix `Tests`) and test method naming rule (prefix `test`).

---

## 24. EP & BVA Cases — `findIntersections`

### 24.1 Ray–Sphere (`SphereTests.testFindIntersections`)

**Equivalence Partitions (4 cases)**

| # | Scenario | Expected result |
|---|---|---|
| EP01 | Ray's line is completely outside the sphere | No intersections (`null`) |
| EP02 | Ray starts before the sphere, line crosses it | 2 intersection points |
| EP03 | Ray starts inside the sphere | 1 intersection point |
| EP04 | Ray starts after the sphere | No intersections (`null`) |

**Boundary Values (13 cases)**

*Ray starts on the sphere surface (2 cases):*
- BVA01: Ray starts on the surface and goes outward → 1 point (the starting point is discarded; 0 forward intersections)
- BVA02: Ray starts on the surface and goes inward → 1 forward intersection point

*Ray's line passes through the sphere's centre (6 cases):*
- BVA03: Ray starts before the sphere, passes through centre → 2 points
- BVA04: Ray starts at the sphere surface, passes through centre → 1 point
- BVA05: Ray starts at the centre → 1 point
- BVA06: Ray starts inside the sphere (not at centre), direction toward centre (extended) → 1 point
- BVA07: Ray starts on the surface on the far side, passes through centre → 0 points
- BVA08: Ray starts after the sphere → 0 points

*Ray's line is tangent to the sphere (3 cases):*
- BVA09: Tangent point is before the ray origin → 0 points
- BVA10: Ray starts exactly at the tangent point → 0 points (t = 0 is discarded)
- BVA11: Tangent point is in front of the ray origin → 1 point

*Ray is orthogonal to the segment from sphere centre to ray origin (2 cases):*
- BVA12: Ray is orthogonal to P₀O, starts outside the sphere → 0 points
- BVA13: Ray is orthogonal to P₀O, starts inside the sphere → 1 point

### 24.2 Ray–Plane (`PlaneTests.testFindIntersections`)

**Equivalence Partitions (2 cases — ray neither parallel nor orthogonal)**

| # | Scenario | Expected result |
|---|---|---|
| EP01 | Ray intersects the plane | 1 intersection point |
| EP02 | Ray does not intersect the plane (starts past it, same direction as normal) | No intersections (`null`) |

**Boundary Values (7 cases)**

*Ray is parallel to the plane (2 cases):*
- BVA01: Ray is parallel but not contained in the plane → 0 points
- BVA02: Ray is contained in the plane (parallel and on the plane) → 0 points / `null`

*Ray is orthogonal to the plane (3 cases):*
- BVA03: Ray is orthogonal, starts before the plane → 1 point
- BVA04: Ray is orthogonal, starts exactly on the plane → 0 points (t = 0 discarded)
- BVA05: Ray is orthogonal, starts after the plane → 0 points

*Ray is neither parallel nor orthogonal (2 cases):*
- BVA06: Ray starts on the plane (P₀ is in the plane, but the ray is not parallel) → 0 points
- BVA07: Ray starts at the plane's reference point Q → 0 points

### 24.3 Ray–Triangle (`TriangleTests.testFindIntersections`)

First include **all plane cases** (§24.2) applied to the triangle's plane. Then add the triangle-specific cases:

**Equivalence Partitions (3 additional cases)**

| # | Scenario | Expected result |
|---|---|---|
| EP01 | Intersection point is inside the triangle | 1 point |
| EP02 | Intersection point is outside, against an edge | 0 points |
| EP03 | Intersection point is outside, against a vertex | 0 points |

**Boundary Values (3 additional cases)**

| # | Scenario | Expected result |
|---|---|---|
| BVA01 | Intersection point is on an edge | 0 points |
| BVA02 | Intersection point is at a vertex | 0 points |
| BVA03 | Intersection point is on the continuation of an edge (outside the triangle) | 0 points |

### 24.4 `Geometries.findIntersections` (`GeometriesTests.testFindIntersections`)

Test the composite `Geometries` class that aggregates multiple `Intersectable` objects.

**Equivalence Partitions**

| # | Scenario | Expected result |
|---|---|---|
| EP01 | Ray intersects no geometry in the scene | `null` |
| EP02 | Ray intersects only some of the geometries | Points from intersected geometries only |
| EP03 | Ray intersects all geometries in the scene | All intersection points combined |

**Boundary Values**

| # | Scenario | Expected result |
|---|---|---|
| BVA01 | Empty `Geometries` object (no geometries added) | `null` |
| BVA02 | Ray intersects exactly one geometry out of several | Points from that geometry only |

---

## 25. Bonus — Advanced Topics (Optional)

- **Möller–Trumbore algorithm** for triangle intersection (Bonus 2): computes the intersection directly without an explicit plane intersection. This is more complex to implement and test; recommended only for students who fully understand the algorithm. Note: tests must still be based on expected behaviour, not on implementation details.
- `Tube.findIntersections` and `Cylinder.findIntersections` can also be implemented for bonus credit in later stages.

---

## 26. Stage 4 — Camera and View Plane

Stage 4 builds directly on Stage 3. The geometric model and ray–intersection code are already done. This stage adds the **Camera** and the ability to shoot rays through every pixel on the **View Plane**.

### 26.1 What the Camera is

The camera sits at a point in space and looks at the scene through a flat rectangle called the View Plane. For every pixel on that plane, the camera shoots one ray. Those rays are then passed to the intersection code from Stage 3.

**There is no new intersection logic in this stage.** We only add the camera and the ray-shooting method.

### 26.2 Camera Fields

The camera has two groups of data:

**Position and direction (input):**
- `_p0` — the camera position (`Point`)
- `_vTo` — the direction the camera is looking (unit `Vector`)
- `_vUp` — the upward direction of the camera (unit `Vector`, perpendicular to `_vTo`)
- `_vRight` — the rightward direction (unit `Vector`, computed as `_vTo × _vUp` — never given as input)

**View Plane settings (input):**
- `_distance` — how far the view plane is from the camera (`double`, must be positive)
- `_width` — physical width of the view plane (`double`, must be positive)
- `_height` — physical height of the view plane (`double`, must be positive)
- `_nX` — number of columns (pixels) (`int`, default 1, must be positive)
- `_nY` — number of rows (pixels) (`int`, default 1, must be positive)

**Computed and stored for speed (not input):**
- `_vpCenter` — the center point of the view plane (`Point`)
- `_pixelWidth` — width of one pixel (`double`)
- `_pixelHeight` — height of one pixel (`double`)

All fields must be `private final`. The camera object is **immutable** once built.

### 26.3 Package

The `Camera` class goes in the `renderer` package (a new top-level package alongside `primitives` and `geometries`).

```
renderer/
    Camera.java
```

Test files go in:
```
unittests/
    renderer/
        CameraTests.java         ← PROVIDED — do not write, just make it pass
        CameraIntegrationTests.java  ← YOU write this
```

---

## 27. Camera Builder Pattern

The `Camera` object is built using a **Builder** — a helper class inside `Camera`. You never call `new Camera(...)` directly.

### 27.1 How it works

```java
Camera camera = Camera.getBuilder()
    .setLocation(new Point(0, 0, -10))
    .setDirection(new Point(0, 0, 0), Vector.AXIS_Y)
    .setVpDistance(10)
    .setVpSize(6, 6)
    .setResolution(3, 3)
    .build();
```

The Builder stores all the values, then `build()` does the final check and creates the real `Camera` object.

### 27.2 Builder rules

- `Camera.getBuilder()` returns a fresh `Builder` object.
- Every `set` method returns `this` (the same `Builder`) so calls can be chained.
- `set` methods do **not** have to check every rule — checking is allowed but not required.
- `build()` **must** check all rules and compute all derived fields. If anything is wrong or missing, it must throw `MissingResourceException` (for a missing value) or `IllegalArgumentException` (for a bad value).
- After `build()`, the Builder can be reused to create a second camera with different settings.

### 27.3 Fields the Builder needs to check in `build()`

| Rule | Detail |
|---|---|
| All required fields are set | `_p0`, `_vTo`, `_vUp`, `_distance`, `_width`, `_height` must not be null/zero |
| Numeric values are positive | `_distance`, `_width`, `_height`, `_nX`, `_nY` must all be > 0 |
| Default for `_nX` and `_nY` | If never set, they default to **1** (so a single-pixel camera is valid) |
| Direction vectors are perpendicular | `_vTo · _vUp` must equal 0 after the camera is fully set up |
| All direction vectors are unit length | `_vTo`, `_vUp`, `_vRight` must all have length 1 |

In `build()`, compute and store: `_vRight`, `_vpCenter`, `_pixelWidth`, `_pixelHeight`.

---

## 28. `setDirection` — Three Overloads

The direction of the camera can be set in three different ways. All three are overloads of `setDirection`.

| Overload | Parameters | Notes |
|---|---|---|
| 1 | `(Point target, Vector vUp)` | Computes `_vTo` from `_p0` to `target`. The given `vUp` is a **hint** — the real `_vUp` will be made perpendicular to `_vTo` inside `build()`. |
| 2 | `(Vector vTo, Vector vUp)` | Both direction vectors given directly. The given `vUp` is still a hint. |
| 3 | `(Point target)` | Like overload 1 but uses the Y axis `(0,1,0)` as the up hint. |

**Important:** The "up hint" does not have to be exactly perpendicular to `_vTo`. During `build()`, compute the real `_vUp` so it is both perpendicular to `_vTo` and in the same flat plane as `_vTo` and the hint. The formula is:
```
vRight = normalize(vTo × vUpHint)
vUp    = normalize(vRight × vTo)      // now truly perpendicular to vTo
```

---

## 29. `constructRay(int j, int i)` — Shooting a Ray Through a Pixel

This method returns the ray that goes from the camera through the center of pixel `[i][j]` (row `i`, column `j`).

> **Parameter order:** The first parameter is `j` (the column, X direction). The second is `i` (the row, Y direction). This matches the formula below.

### 29.1 Formula

```
pixelCenterX = (j - (nX - 1) / 2.0) * pixelWidth
pixelCenterY = -(i - (nY - 1) / 2.0) * pixelHeight

pixelPoint = vpCenter
if pixelCenterX is not zero: pixelPoint = pixelPoint + vRight * pixelCenterX
if pixelCenterY is not zero: pixelPoint = pixelPoint + vUp * pixelCenterY

return new Ray(_p0, pixelPoint - _p0)
```

### 29.2 Why the zero check is needed

When the grid has an odd number of pixels, the center row and column give `pixelCenterX = 0` or `pixelCenterY = 0`. Calling `vRight.scale(0)` would produce a zero vector, which throws `IllegalArgumentException`. The `isZero()` guard prevents this.

```java
// Safe pattern — use this exactly:
Point pIJ = _vpCenter;
if (!isZero(xJ)) pIJ = pIJ.add(_vRight.scale(xJ));
if (!isZero(yI)) pIJ = pIJ.add(_vUp.scale(yI));
return new Ray(_p0, pIJ.subtract(_p0));
```

### 29.3 Self-check before running tests

Without running any test, check your formula by hand:
- **Center pixel** (odd grid): `xJ = 0` and `yI = 0`, so `pixelPoint = vpCenter`. ✓
- **Side pixel**: only one of `xJ`, `yI` is non-zero.
- **Corner pixel**: both `xJ` and `yI` are non-zero.

If the result does not match, the most common mistakes are: wrong sign on `yI`, or swapped `i` and `j` in the formula.

---

## 30. Stage 4 — Test Structure

### 30.1 `CameraTests` — PROVIDED (do not modify)

This file is given to you. You must make your implementation match the method names and parameter order in this file. It contains:

**Camera Build Tests (match one EP per `setDirection` overload):**
- EP01: Build using `setDirection(Point target, Vector vUp)` — must succeed
- EP02: Build using `setDirection(Vector vTo, Vector vUp)` — must succeed
- EP03: Build using `setDirection(Point target)` — must succeed
- Several BVA tests: build must fail when a required value is missing or invalid

**Camera Ray Construction Tests:**

| Grid | Physical size | Pixels tested | Type |
|---|---|---|---|
| 3×3 | 6×6 | Corner, Side, Center | All BVA (zero offset cases) |
| 4×4 | 8×8 | Corner, Side, Interior | Corner & Side = BVA, Interior = EP |

> Tests check only the resulting `Ray` direction — no getters for internal camera fields are used or allowed.

### 30.2 `CameraIntegrationTests` — YOU write this

These are **integration tests**: they combine the camera ray shooter with the geometry intersection code from Stage 3.

**For each geometry type, write one `@Test` method** that runs several scenarios.

**Inside each test, use a private helper method** to avoid repeating the same code. The helper takes a camera, a geometry, and the expected total number of hits, then does the loop:

```java
private void assertCountIntersections(Camera cam, Intersectable geo, int expected) {
    int count = 0;
    int nX = 3, nY = 3;
    for (int i = 0; i < nY; i++)
        for (int j = 0; j < nX; j++) {
            var hits = geo.findIntersections(cam.constructRay(j, i));
            if (hits != null) count += hits.size();
        }
    assertEquals(expected, count, "Wrong total number of intersections");
}
```

**Required test scenarios** (use the ones shown in the course slides):

| Test method | Geometry | Scenarios to cover |
|---|---|---|
| `testCameraWithSphere` | `Sphere` | At least the standard course cases |
| `testCameraWithPlane` | `Plane` | At least the standard course cases |
| `testCameraWithTriangle` | `Triangle` | At least the standard course cases |

Use a 3×3 view plane (physical size 3×3, resolution 3×3) for all integration tests.

**Example camera for integration tests:**
```java
Camera cam = Camera.getBuilder()
    .setLocation(new Point(0, 0, 0))
    .setDirection(new Vector(0, 0, -1), Vector.AXIS_Y)
    .setVpDistance(1)
    .setVpSize(3, 3)
    .setResolution(3, 3)
    .build();
```

---

## 31. Bonus — Camera `rotate` Method

Add a `rotate(double angleDegrees)` method to the **Builder** (not to `Camera`).

- The angle is in **degrees** (not radians), in the clockwise direction when looking along `_vTo`.
- The method rotates `_vUp` and `_vRight` around the `_vTo` axis by the given angle.
- Returns `this` so it can be chained with other set calls.
- You must write tests for this. Tests must be **indirect** — check the resulting ray directions only, no getters.
- Add a `testRotate` method to `CameraTests`.
- Bonus credit is given even if this is done in a later stage.

> **Language reminder (Rule 0):** All JavaDoc, comments, and test messages in Camera code must follow the same plain-English rules as the rest of the project.

---

## 32. Stage 5 — First Image (Rendering Pipeline)

Stage 5 connects all previous pieces and produces the first actual image. Until now we built the geometric model (Stage 2), ray–geometry intersection (Stage 3), and the camera (Stage 4). Stage 5 adds colour, a scene container, ambient light, an image writer, and a ray tracer to complete the pipeline:

```
Camera → (Pixels → Rays) → Intersections → Lighting → Image
```

The full order of work in this stage:
1. Add the provided `Color` class.
2. Add the provided `ImageWriter` class.
3. Define the `Scene` class.
4. Define `AmbientLight` in a new `lighting` package.
5. Add `RayTracerBase` (abstract) and `SimpleRayTracer` (concrete) to the `renderer` package.
6. Add rendering methods to `Camera`: `renderImage`, `castRay`, `printGrid`, `writeToImage`.
7. Add `Ray.findClosestPoint` helper method.
8. Write tests: `ImageWriterTests` and `RenderTests` (provided).

**Do not change** any existing geometric model or intersection code — only add new behaviour.

---

## 33. Updated Package Structure (Stage 5)

```
primitives/
    Util.java         (provided — do not modify)
    Double3.java      (provided — do not modify)
    Point.java
    Vector.java
    Ray.java          ← add findClosestPoint(List<Point>)

geometries/
    api/
        Intersectable   (abstract)
        Geometry        (abstract) extends Intersectable
    impl/
        Plane, Polygon, Triangle, RadialGeometry, Sphere, Tube, Cylinder, Geometries

lighting/             ← NEW package
    AmbientLight.java

scene/                ← NEW package
    Scene.java

renderer/
    Camera.java       ← add renderImage, castRay, printGrid, writeToImage + new fields
    RayTracerBase.java   ← NEW (abstract)
    SimpleRayTracer.java ← NEW (concrete)
    ImageWriter.java     (provided — do not modify)
    RayTracerType.java   (provided — do not modify, place here)

unittests/
    renderer/
        CameraTests.java             (provided — do not modify)
        CameraIntegrationTests.java
        ImageWriterTests.java        ← NEW: you write this
        RenderTests.java             (provided — do not modify)
```

---

## 34. `Color` Class — Provided

The `Color` class is **provided** in the submission box. **Do not re-implement or modify it.**

Key points you must know to use it correctly:

- `Color` wraps `java.awt.Color` but does **not** extend it and does **not** store a `java.awt.Color` object.
- Internally it stores the RGB channels as a `Double3` field named `rgb`.
- It is **immutable**: every method (`add`, `scale`, `reduce`) returns a new `Color` object.
- Use `Color.BLACK` (a `static final` constant) instead of `new Color(0, 0, 0)`.
- Only inside `ImageWriter` is `getColor()` called to convert to `java.awt.Color`. Everywhere else in the project, use our `Color` class.
- Study the provided source to understand `add`, `scale`, and `reduce` before using them.

---

## 35. `Scene` Class — Passive Data Structure

`Scene` lives in the new `scene` package. It is a **passive data structure (PDS)**: it holds data only, with no business logic. All fields are `public`.

### 35.1 Fields

| Field | Type | Default value |
|---|---|---|
| `name` | `String` | Set in constructor (required) |
| `background` | `Color` | `Color.BLACK` |
| `ambientLight` | `AmbientLight` | `AmbientLight.NONE` (see §36) |
| `geometries` | `Geometries` | `new Geometries()` (empty, never `null`) |

### 35.2 Constructor

The constructor takes only the scene name. All other fields are initialised to their defaults right where they are declared.

```java
public Scene(String name) {
    this.name = name;
}
```

### 35.3 Setter Methods (Method Chaining)

Even though `Scene` is a PDS, it provides setter methods so scenes can be built with chained calls. Each setter returns `this` so you can chain them:

```java
Scene scene = new Scene("Test")
    .setBackground(new Color(75, 127, 190))
    .setAmbientLight(new AmbientLight(new Color(255, 191, 191)))
    .setGeometries(new Geometries(...));
```

Each setter method sets one field and returns `this`.

### 35.4 Rules

- Do **not** add any logic or calculations to `Scene`.
- The `geometries` field must never be `null` — always initialise it to an empty `Geometries` object.

---

## 36. `AmbientLight` Class

`AmbientLight` lives in the new `lighting` package.

### 36.1 Purpose

Ambient light is uniform light that hits every point in the scene equally. It does not depend on direction or position.

### 36.2 Field

| Field | Type | Description |
|---|---|---|
| `_intensity` | `Color` | The colour and strength of the ambient light |

### 36.3 Constructor

```java
public AmbientLight(Color intensity) {
    _intensity = intensity;
}
```

### 36.4 Static Constant

```java
/** No ambient light — intensity is black (zero). */
public static final AmbientLight NONE = new AmbientLight(Color.BLACK);
```

Use `AmbientLight.NONE` as the default in `Scene` instead of `null`.

### 36.5 Note on `kA`

In the full lighting model, ambient light is `kA * IA`. In this stage, `kA` is **not** a field of `AmbientLight` — it will be added as part of the material properties of geometry objects in a later stage. For now, the constructor receives only the intensity.

---

## 37. `ImageWriter` Class — Provided

`ImageWriter` is **provided** in the submission box. **Do not re-implement or modify it.**

Key points:

- The constructor takes a file name, `nX` (pixel columns), and `nY` (pixel rows).
- `writePixel(int xIndex, int yIndex, Color color)` paints one pixel. **Note the parameter order: `xIndex` first, then `yIndex`.**
- `writeToImage(String fileName)` saves the image as a PNG file in the `images/` sub-folder of the project.
- This class only paints pixels. It does **not** compute colours.
- It lives in the `renderer` package.

### 37.1 `images/` Folder

- Create an `images/` folder at the project root **before** running any test.
- Add `images/` to `.gitignore` so generated image files are never committed.

---

## 38. `Ray.findClosestPoint` — New Helper Method

Add this method to the existing `Ray` class in the `primitives` package.

### 38.1 Purpose

Given a list of points, return the one that is closest to the ray's starting point. This is needed in `SimpleRayTracer` to choose which intersection to colour.

### 38.2 Signature

```java
/**
 * Returns the point from the list that is closest to the start of this ray.
 *
 * @param points a list of points to search; may be {@code null} or empty
 * @return the closest point, or {@code null} if the list is {@code null} or empty
 */
public Point findClosestPoint(List<Point> points) { ... }
```

### 38.3 Rules

- If `points` is `null` or empty, return `null`.
- Use `distanceSquared` (not `distance`) to avoid computing square roots during comparison.
- Write a `testFindClosestPoint` method in `RayTests` **before** implementing the method (TDD).

### 38.4 Test Cases for `testFindClosestPoint`

**Equivalence Partitions:**
- EP01: The closest point is in the middle of the list.

**Boundary Values:**
- BVA01: The list is `null` — return `null`.
- BVA02: The list has only one point — return it.
- BVA03: The closest point is first in the list.
- BVA04: The closest point is last in the list.

---

## 39. Ray Tracer Classes

### 39.1 `RayTracerBase` (Abstract)

Lives in the `renderer` package.

| Element | Detail |
|---|---|
| Field | `_scene` — the scene to trace rays in (`Scene`, `protected final`) |
| Constructor | Takes a `Scene` and stores it |
| Abstract method | `traceRay(Ray ray) : Color` |

### 39.2 `SimpleRayTracer`

Extends `RayTracerBase`. Lives in the `renderer` package.

**`traceRay(Ray ray)` logic:**

1. Find all intersections of the ray with the scene geometries (`_scene.geometries.findIntersections(ray)`).
2. If there are no intersections, return the scene background colour (`_scene.background`).
3. Find the closest intersection point using `ray.findClosestPoint(intersections)`.
4. Return the colour at that point using the private helper `calcColor(point)`.

**`calcColor(Point point)` logic (this stage only):**

Return the ambient light intensity: `_scene.ambientLight._intensity`.

The `point` parameter is not used yet, but it will be needed in later stages. Keep the parameter in the signature.

### 39.3 `RayTracerType` Enum

This enum is **provided** in the submission box. Place it in the `renderer` package. Do not modify it. In this stage, only `SIMPLE` is used.

---

## 40. Camera Rendering Methods (Stage 5 Additions)

Add the following fields and methods to the existing `Camera` class.

### 40.1 New Fields

Add to the `Camera` (and its `Builder`):

| Field | Type | Description |
|---|---|---|
| `_imageWriter` | `ImageWriter` | Writes pixel colours to the image file |
| `_rayTracer` | `RayTracerBase` | Traces each ray and returns a colour |

### 40.2 Builder Changes

- Add a `setRayTracer(RayTracerBase)` method to the `Builder`. Returns `this`.
- The default value for `_rayTracer` is `new SimpleRayTracer(new Scene("test"))`.
- After the resolution check in `build()`, create the `ImageWriter` automatically:
  `_imageWriter = new ImageWriter(_scene.name, _nX, _nY)` — or use the scene name if available.
- `build()` must verify that `_rayTracer` is set (not null). If it is null, throw `MissingResourceException`.

### 40.3 `renderImage()` — Paint Every Pixel

```
For each row i from 0 to nY - 1:
    For each column j from 0 to nX - 1:
        castRay(j, i)
Return this  ← allows chaining
```

- The outer loop runs over rows (`i` / `yIndex`), the inner loop over columns (`j` / `xIndex`).
- Always call `castRay(j, i)` — never swap the order of arguments.
- The method returns the `Camera` object itself (`this`) to allow method chaining.
- Do not create objects or do heavy work inside the loops that could be done once before the loop.

### 40.4 `castRay(int xIndex, int yIndex)` — Paint One Pixel

This private method does three things:
1. Build the ray: `constructRay(xIndex, yIndex)`.
2. Get the colour: `_rayTracer.traceRay(ray)`.
3. Paint the pixel: `_imageWriter.writePixel(xIndex, yIndex, color)`.

### 40.5 `printGrid(int interval, Color color)` — Draw a Grid

Paints a grid over the image for debugging. Every pixel whose `xIndex` or `yIndex` is a multiple of `interval` is painted with `color`; all other pixels are left unchanged.

- Follows the **Law of Demeter**: delegates directly to `_imageWriter.writePixel`.
- Returns `this` to allow chaining.

### 40.6 `writeToImage(String fileName)` — Save the File

Delegates directly to `_imageWriter.writeToImage(fileName)`. Returns `this`.

---

## 41. Stage 5 — Test Strategy

Tests in Stage 5 are **visual**: you look at the generated image and check that it matches the expected picture. There are no `assertEquals` assertions for the image content.

### 41.1 `ImageWriterTests`

You write this test class in `unittests/renderer/`.

**Goal:** Learn how to use `ImageWriter` — create it, paint pixels, and save the file.

**Required test (`testImageWriter`):**

Generate the following image:
- Resolution: 800 × 500 pixels (`nX = 800`, `nY = 500`)
- Fill: 16 × 10 grid of squares (each square is 50 × 50 pixels)
- Two colours of your choice — one for the squares, one for the grid lines

**Rules for this test:**
- Define all numbers (resolution, square count, square size) as `private static final` constants — no magic numbers inside the loop.
- Do not create new colour objects inside the loops; create them once before the loop.
- Verify by opening the saved PNG: 16 columns, 10 rows of squares must be clearly visible.

### 41.2 `RenderTests` — PROVIDED

This test class is given to you. **Do not modify it** (except optionally changing colours).

It builds a scene with 3 triangles and 1 sphere, renders it, and optionally overlays a grid. The expected output image is shown in the course slides:

- Resolution: 1000 × 1000 pixels
- View Plane size: 500 × 500
- Optional grid: 10 × 10 squares (each 100 × 100 pixels)
- Scene: 3 triangles + 1 sphere, dark green background, pink objects

Use this image to check your implementation. **Wrong geometry placement or wrong colours usually point to an index/resolution bug** — check `xIndex` vs `yIndex` ordering and `nX` vs `nY` usage first.

Study the test code carefully — it shows how to wire together `Scene`, `Camera`, `ImageWriter`, and `RayTracer`.

### 41.3 What to Check Visually

| Symptom | Likely cause |
|---|---|
| Image is rotated 90° | `xIndex` and `yIndex` swapped in `writePixel` or `castRay` |
| Sphere or triangle in wrong position | `constructRay` formula bug (sign on `yI`, or `i`/`j` swap) |
| Entire image is background colour | `traceRay` never finds intersections — check scene geometry |
| Entire image is one solid colour | `traceRay` always returns ambient light — check `null` return path |
| Grid lines are missing | `printGrid` logic error — check the modulo condition |

---

## 42. Stage 5 — Bonus: XML / JSON Scene Loading (Optional)

This bonus lets you define a scene in a text file (XML or JSON) instead of in code. Bonus credit is given for a **well-designed** solution, not just working code.

### 42.1 Architecture Rules

- **No parsing code inside test classes.** Tests only call the system — they do not parse files.
- Create a dedicated class such as `SceneBuilder` or `SceneLoader` in a new package (e.g., `scene.parser` or `scene.io`).
- Separate the two responsibilities clearly:
  - **Parsing** — reads the file and produces an intermediate data structure.
  - **Building** — converts that structure into `Scene`, `Geometries`, and other project objects.
- The `renderSceneXML` / `renderSceneJSON` methods in `RenderTests` are templates only — fill in the actual loading call that delegates to your `SceneLoader`.
- Students who do not implement the bonus should add `@Disabled` to the XML/JSON test methods.

### 42.2 XML Format Example

```xml
<scene background-color="75 127 190">
    <ambient-light color="255 191 191"/>
    <geometries>
        <sphere center="0 0 -100" radius="50"/>
        <triangle p0="-100 0 -100" p1="0 100 -100" p2="-100 100 -100"/>
        <triangle p0="100 0 -100" p1="0 -100 -100" p2="100 -100 -100"/>
        <triangle p0="-100 0 -100" p1="0 -100 -100" p2="-100 -100 -100"/>
    </geometries>
</scene>
```

- Place XML files in an `xml/` folder at the project root.
- Add `xml/` files to `.gitignore` if they are generated; keep hand-written ones in version control.
- For JSON, create a `json/` folder and write the equivalent file yourself.

### 42.3 Recommended Java Libraries

| Format | Library options |
|---|---|
| XML | DOM (loads whole file), SAX / StAX (memory-efficient streaming) |
| JSON | Jackson, Gson |

You are responsible for researching the chosen library. Use official documentation, online resources, and AI tools as needed.

### 42.4 Design Checklist

- [ ] Parsing logic is **not** in test classes.
- [ ] Scene loading logic is in a dedicated class in a dedicated package.
- [ ] The solution follows single responsibility: one class parses, another builds objects.
- [ ] Test methods call the loader and then render — nothing else.
- [ ] Students not doing the bonus add `@Disabled` to the relevant test methods.

> **Language reminder (Rule 0):** All JavaDoc, comments, and messages added in Stage 5 (Color, Scene, AmbientLight, RayTracer, Camera rendering methods, and any loader classes) must follow the same plain-English rules as the rest of the project.

---

## 43. Stage 6 — Emission Color and Material

Stage 6 connects the geometric model with colour calculation. Until Stage 5 every object in the scene had the same ambient colour. Stage 6 lets each object emit its own colour and lets each object control how strongly it is affected by ambient light.

**Two things are added in this stage:**
1. **Emission** — a colour that an object produces by itself, with no light source needed.
2. **Material** — a small data class that holds the object's ambient-light strength factor `kA`.

The formula for a pixel colour at this stage is:

```
colour = kA · ambientLight + emission
```

Do **not** add point lights, directional lights, or the Phong model in this stage. Those come later.

---

## 44. Stage 6 Part I — Emission Color

### 44.1 What Emission Is

Emission is a colour an object produces on its own. It does not depend on any light source. Think of glowing toys or the hands of a luminous clock. The emission colour is simply added to the final pixel colour.

### 44.2 Adding Emission to `Geometry`

Add one new field and one chained setter to the **existing** `Geometry` abstract class:

| Element | Detail |
|---|---|
| Field | `private Color _emission = Color.BLACK;` — default is black (no emission) |
| Getter | `public Color getEmission()` — returns the stored emission colour |
| Setter | `public Geometry setEmission(Color emission)` — stores the colour and returns `this` |

**Rules:**
- Do **not** add a constructor parameter for emission. Use the setter instead (Builder-style chaining).
- Do **not** change the constructors of any subclass. Existing tests must still compile and pass without any changes.
- The setter returns `this` (type `Geometry`) so it can be chained: `.setEmission(new Color(GREEN))`.
- The field must be initialised to `Color.BLACK` at the declaration site, so any object that never calls `setEmission` naturally emits nothing.

### 44.3 Test — Part I (`testRenderEmissionColor` in `RenderStage6Tests`)

The test class `RenderStage6Tests` is **provided** — do not modify it. Make your implementation pass it.

The test builds a scene with:
- One sphere — no emission (affected only by ambient light)
- Three triangles — each with a different emission colour (green, red, blue)
- Ambient light set to `(51, 51, 51)`

Expected visual output: three coloured triangles (green, red, blue) and a dark grey sphere on a black background, with a white grid overlay.

---

## 45. Stage 6 Part II — Material and Ambient Attenuation

### 45.1 The `Material` Class

Create a new class `Material` in the `geometries` package (or a sub-package if your project uses one — keep it consistent with your existing layout).

`Material` is a **passive data structure (PDS)**:
- No constructor (use the default no-arg constructor Java gives automatically).
- All fields are `public`.
- Provide chained setters (return `this`) so the caller can write `.setKA(0.5)`.

| Field | Type | Default value | Meaning |
|---|---|---|---|
| `kA` | `Double3` | `Double3.ONE` | How strongly ambient light affects this object. `1.0` means full strength. |

Provide **two overloads** of the `kA` setter:
```java
public Material setKA(Double3 kA) { this.kA = kA; return this; }
public Material setKA(double kA)  { this.kA = new Double3(kA); return this; }
```

The default value `Double3.ONE` keeps all existing tests passing without any changes — every object already behaves as if `kA = 1`.

### 45.2 Adding `Material` to `Geometry`

Add one field and one chained setter to `Geometry`:

| Element | Detail |
|---|---|
| Field | `private Material _material = new Material();` — default is a material with `kA = Double3.ONE` |
| Getter | `public Material getMaterial()` — returns the stored material |
| Setter | `public Geometry setMaterial(Material material)` — stores the material and returns `this` |

### 45.3 The `Intersection` Helper Class — Nested Inside `Intersectable`

Add a **public static nested class** called `Intersection` inside `Intersectable`. It is a data-only class that groups the intersection point with the geometry that was hit.

```java
public static class Intersection {
    /** The geometry that was hit. */
    public final Geometry geometry;
    /** The point where the ray hit the geometry. */
    public final Point point;
    /** The material of the hit geometry (copied at construction time). */
    public final Material material;

    /** Creates a new intersection record. */
    public Intersection(Geometry geometry, Point point) {
        this.geometry = geometry;
        this.point    = point;
        this.material = geometry == null ? new Material() : geometry.getMaterial();
    }
}
```

**Rules for `Intersection`:**
- It is a `static` nested class (objects can be created without an `Intersectable` instance).
- Fields are `public final` — immutable after construction.
- Implement `equals`: geometries are compared **by reference** (`==`), points by `equals`.
- Implement `toString` for debugging.
- Do **not** implement `hashCode` (not needed and we compare geometries by reference anyway).
- Other code can use a static import: `import static geometries.Intersectable.Intersection;`

```java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;
    if (!(obj instanceof Intersection other)) return false;
    return geometry == other.geometry && point.equals(other.point);
}

@Override
public String toString() {
    return "Intersection{geometry=" + geometry + ", point=" + point + "}";
}
```

---

## 46. NVI Refactoring of `Intersectable`

Stage 6 introduces the **Non-Virtual Interface (NVI)** pattern. The public API stays the same, but the method that subclasses override is now protected and has a different name.

### 46.1 Three Methods in `Intersectable`

| Method | Modifier | Abstract? | Purpose |
|---|---|---|---|
| `calcIntersectionsHelper(Ray ray)` | `protected` | **Yes** | The only method each geometry class overrides. Returns `List<Intersection>` or `null`. |
| `calcIntersections(Ray ray)` | `public final` | No | Calls `calcIntersectionsHelper` and returns its result. |
| `findIntersections(Ray ray)` | `public final` | No | Kept for backward compatibility. Calls `calcIntersections`, maps each `Intersection` to its `point`, and returns `List<Point>` or `null`. |

```java
protected abstract List<Intersection> calcIntersectionsHelper(Ray ray);

public final List<Intersection> calcIntersections(Ray ray) {
    return calcIntersectionsHelper(ray);
}

public final List<Point> findIntersections(Ray ray) {
    var intersections = calcIntersections(ray);
    return intersections == null ? null
        : intersections.stream().map(i -> i.point).toList();
}
```

**Why `protected` and not `private`?**  
In Java, `private` methods are not overridable. We need each geometry subclass to provide its own version. Using `protected` hides the method from outside callers while still allowing subclasses to override it.

### 46.2 Updating Every Geometry Class

Rename each geometry's `findIntersections` method to `calcIntersectionsHelper`. Change its return type from `List<Point>` to `List<Intersection>`. Return `List.of(new Intersection(this, point))` instead of `List.of(point)`.

**Important for 2-D shapes (Triangle, Polygon):**  
These shapes call the plane's `findIntersections` internally to find where the ray hits the plane, then check whether the point is inside the shape. When creating the `Intersection` object, always use `this` (the triangle or polygon), **not** the plane. The intersection record must refer to the actual shape, not the helper plane.

**For Geometries (composite):**  
Loop over all stored geometries. For each one, call `calcIntersections` (the public method, not the helper). Collect and return all results.

```java
// Inside Geometries.calcIntersectionsHelper:
List<Intersection> result = null;
for (Intersectable geometry : _geometries) {
    var hits = geometry.calcIntersections(ray);
    if (hits != null) {
        if (result == null) result = new ArrayList<>(hits);
        else result.addAll(hits);
    }
}
return result;
```

---

## 47. Refactoring `Ray` — `findClosestIntersection`

Add a new method to `Ray` that works like `findClosestPoint` but with `Intersection` objects.

```java
/**
 * Returns the intersection from the list that is closest to the start of this ray.
 *
 * @param intersections a list of intersections; may be {@code null} or empty
 * @return the closest intersection, or {@code null} if the list is {@code null} or empty
 */
public Intersection findClosestIntersection(List<Intersection> intersections) {
    // return null if no intersections
    // otherwise find the one with the smallest distance from _p0
}
```

Update the existing `findClosestPoint` to **reuse** `findClosestIntersection` (DRY):

```java
public Point findClosestPoint(List<Point> points) {
    return points == null ? null
        : findClosestIntersection(
            points.stream()
                  .map(p -> new Intersection(null, p))
                  .toList()
          ).point;
}
```

---

## 48. Refactoring `SimpleRayTracer`

Update `traceRay` and `calcColor` to work with `Intersection` objects.

```java
public Color traceRay(Ray ray) {
    var intersections = _scene.geometries.calcIntersections(ray);
    return intersections == null
        ? _scene.background
        : calcColor(ray.findClosestIntersection(intersections));
}

private Color calcColor(Intersection intersection) {
    return _scene.ambientLight.getIntensity()
                              .scale(intersection.material.kA)
                              .add(intersection.geometry.getEmission());
}
```

**Note:** The code above is a guide. Add null checks or other guards as needed to match your actual implementation.

---

## 49. Updated Package Structure (Stage 6)

```
primitives/
    Ray.java          ← add findClosestIntersection(List<Intersection>)

geometries/
    api/
        Intersectable   ← add Intersection nested class; refactor to NVI pattern
        Geometry        ← add _emission field + getEmission/setEmission
                          add _material field + getMaterial/setMaterial
    impl/
        Plane, Sphere, Triangle, Polygon, Tube, Cylinder, Geometries
                        ← rename findIntersections → calcIntersectionsHelper
                          change return type to List<Intersection>

lighting/
    AmbientLight.java   ← no changes needed

scene/
    Scene.java          ← no changes needed

renderer/
    SimpleRayTracer.java ← update traceRay and calcColor

unittests/
    renderer/
        RenderStage6Tests.java   (PROVIDED — do not modify)
```

---

## 50. Stage 6 — Test Strategy

Stage 6 tests are **visual**: run the test and look at the saved PNG image.

### 50.1 `testRenderEmissionColor` — PROVIDED, run as-is

This test is already complete in `RenderStage6Tests`. You only need to make your implementation compile and produce the correct image:
- Three triangles: green, red, blue (emission colours)
- One sphere: no emission, lit by ambient light `(51, 51, 51)` → appears dark grey
- Black background with a white grid

### 50.2 `testRenderAmbientColor` — YOU complete this

The method skeleton is provided in `RenderStage6Tests` and is marked `@Disabled`. After completing Part II:
1. Remove the `@Disabled` annotation.
2. Fill in the `TODO` comments with the correct scene setup:
   - Ambient light: `new Color(WHITE)` (white)
   - Sphere: `kA = new Double3(0.4)` (responds 40% to ambient)
   - Left-top triangle: `kA = new Double3(0.8, 0, 0)` (only red channel, 80%)
   - Left-bottom triangle: `kA = new Double3(0, 0.8, 0)` (only green channel, 80%)
   - Right-bottom triangle: `kA = new Double3(0, 0, 0.8)` (only blue channel, 80%)

Expected visual result: the triangles and sphere all appear tinted differently because each object reacts differently to the same white ambient light. Compare with the Part I image and be ready to explain the differences.

---

## 51. Stage 6 — Common Mistakes to Avoid

| Mistake | Fix |
|---|---|
| Emission is not added to the final colour | Check `calcColor` — it must add both `kA · ambient` and `emission` |
| All objects show the same colour | `calcColor` is using the wrong intersection — make sure `findClosestIntersection` is called |
| `kA` defaults break old tests | Make sure `Material` defaults `kA` to `Double3.ONE`, not zero |
| Triangle shows the plane's geometry, not itself | In `Triangle.calcIntersectionsHelper`, use `this` when creating `new Intersection(this, point)` |
| `calcIntersectionsHelper` is called directly from `Geometries` | Always call the **public** `calcIntersections`, not the protected helper, from `Geometries` |
| `findIntersections` no longer works | Keep it — it must call `calcIntersections` and map to `Point` objects (backward compatibility) |

> **Language reminder (Rule 0):** All JavaDoc, comments, and messages added in Stage 6 must follow the same plain-English rules as the rest of the project.

---

## 52. Stage 7 — External Light Sources and the Phong Reflection Model

Stage 7 adds real lighting to the renderer. Until now every object was lit only by ambient light (flat, uniform colour). Stage 7 introduces three kinds of light sources and the Phong model, which computes how each surface responds to each light.

The colour formula for a pixel becomes:

```
colour = kA · ambientLight + emission
       + Σ_i [ IL_i · ( kD · |l_i · n| + kS · max(0, -v · r_i)^nShininess ) ]
```

Where `l_i` is the direction from the light to the point, `n` is the surface normal, `v` is the direction from the camera to the point, `r_i` is the reflection direction, and `IL_i` is the light intensity at the point.

**Do not change** any existing geometric model or intersection code — only add new behaviour.

---

## 53. Separation of Responsibilities

Stage 7 keeps two things clearly separate:

| Part | Who is responsible | What it computes |
|---|---|---|
| Light propagation | `LightSource` | Direction of light to a point; intensity of light at a point |
| Surface response | `SimpleRayTracer` + `Material` | Diffuse and specular reflection using the Phong model |

Light propagation does **not** depend on the material. Surface response does **not** know how the light travels through the scene. Keep these two concerns in separate methods and classes.

---

## 54. Updated Architecture — Light Source Classes

### 54.1 Class Hierarchy

```
lighting/
    Light               (abstract) — field: -_intensity:Color
                          method: +getIntensity():Color  (returns _intensity, no calculation)
    AmbientLight        extends Light  (already exists — no changes needed)
    LightSource         (interface) — two methods:
                          +getL(Point):Vector          (direction from light to point, normalised)
                          +getIntensity(Point):Color   (intensity of light arriving at point)
    DirectionalLight    extends Light, implements LightSource
    PointLight          extends Light, implements LightSource
    SpotLight           extends PointLight              (adds a direction field)
```

**Key design decisions:**
- `Light` is an abstract class. `AmbientLight` already extends it — leave `AmbientLight` unchanged.
- `LightSource` is an **interface** (not an abstract class). It is implemented only by the three external light sources, not by `AmbientLight`.
- `getIntensity()` on `Light` is a plain getter — it returns `_intensity` without any calculation.
- `getIntensity(Point)` on `LightSource` **is a calculation method**, not a getter, even though the name looks similar. It computes the intensity that actually reaches the given point.
- `getL(Point)` must always return a **normalised** (unit length) vector.

### 54.2 `Light` Abstract Class

```java
/**
 * Base class for all light sources.
 * Stores the original colour and strength of the light.
 */
public abstract class Light {
    /** The original colour and strength of this light. */
    private final Color _intensity;

    /**
     * Sets up the light with the given colour and strength.
     * @param intensity the colour and strength of the light
     */
    protected Light(Color intensity) {
        _intensity = intensity;
    }

    /**
     * Returns the original colour and strength of this light.
     * This does not depend on any point in the scene.
     * @return the light intensity
     */
    public Color getIntensity() {
        return _intensity;
    }
}
```

### 54.3 `LightSource` Interface

```java
/**
 * Any light source that exists at a real position or direction in the scene.
 */
public interface LightSource {
    /**
     * Returns the direction from this light to the given point (as a unit vector).
     * @param point the point being lit
     * @return unit vector pointing from the light toward the point
     */
    Vector getL(Point point);

    /**
     * Returns the colour and strength of the light as it arrives at the given point.
     * This may be weaker than the original intensity due to distance.
     * @param point the point being lit
     * @return the light intensity at the point
     */
    Color getIntensity(Point point);
}
```

### 54.4 `DirectionalLight`

A light that is infinitely far away, so its direction and intensity are the same everywhere in the scene.

- Extends `Light`, implements `LightSource`.
- Field: `private final Vector _direction` (normalised in the constructor).
- `getL(Point)` — returns `_direction` (ignores the point).
- `getIntensity(Point)` — returns `getIntensity()` (ignores the point, no attenuation).
- Provide a chained setter `setDirection(Vector)` that returns `this`.

### 54.5 `PointLight`

A light at a specific position in the scene. Intensity decreases with distance using attenuation factors.

- Extends `Light`, implements `LightSource`.
- Fields:
  - `private Point _position`
  - `private double _kC = 1` (constant attenuation, default 1)
  - `private double _kL = 0` (linear attenuation, default 0)
  - `private double _kQ = 0` (quadratic attenuation, default 0)
- `getL(Point p)` — returns the normalised vector from `_position` to `p`.
  - **Important:** if `p` equals `_position`, this would create a zero vector. This boundary case must throw `IllegalArgumentException` (the `Vector` constructor enforces this).
- `getIntensity(Point p)` — returns `_intensity / (kC + kL*d + kQ*d²)` where `d` is the distance from `_position` to `p`.
  - When `p` equals `_position` (distance is zero), return `getIntensity()` directly (no attenuation).
- Provide chained setters `setKC`, `setKL`, `setKQ` (each takes a `double` and returns `this`).

### 54.6 `SpotLight`

A point light with a direction. Intensity also depends on the angle between the spotlight direction and the direction to the lit point.

- Extends `PointLight`.
- Field: `private Vector _direction` (normalised in the constructor).
- `getIntensity(Point p)` — starts with `PointLight.getIntensity(p)`, then multiplies by `max(0, l · direction)` where `l = getL(p)`.
  - `max(0, ...)` ensures that points behind the spotlight (negative dot product) receive zero light.
- Provide a chained setter `setDirection(Vector)` that returns `this`.

---

## 55. Updating `Material` for the Phong Model

Add three new fields to the existing `Material` class. The existing `kA` field stays unchanged.

| Field | Type | Default | Meaning |
|---|---|---|---|
| `kD` | `Double3` | `Double3.ZERO` | Diffuse reflection strength |
| `kS` | `Double3` | `Double3.ZERO` | Specular reflection strength |
| `nShininess` | `int` | `0` | How sharp and focused the specular highlight is |

Provide two overloads for each of `kD` and `kS` (one taking `Double3`, one taking a single `double`):

```java
public Material setKD(Double3 kD) { this.kD = kD; return this; }
public Material setKD(double kD)  { this.kD = new Double3(kD); return this; }
public Material setKS(Double3 kS) { this.kS = kS; return this; }
public Material setKS(double kS)  { this.kS = new Double3(kS); return this; }
public Material setNShininess(int n) { this.nShininess = n; return this; }
```

**Defaults are all zero.** This means all old tests continue to pass without any changes — objects that never set `kD` or `kS` will contribute zero diffuse and specular light, exactly as before.

**Energy conservation reminder:** When choosing values for `kD` and `kS`, make sure `kD + kS ≤ 1` (per colour channel). This rule comes from physics: a surface cannot reflect more light than it receives.

---

## 56. Updating `Scene` for Multiple Light Sources

Add one new field to `Scene`:

| Field | Type | Default |
|---|---|---|
| `lights` | `List<LightSource>` | `new LinkedList<>()` (empty, never `null`) |

- The type is `List<LightSource>` (never a concrete list type in the field declaration or setter signature).
- Provide a chained setter: `public Scene setLights(List<LightSource> lights)` that returns `this`.
- The renderer loops over `lights` and calls `getL(point)` and `getIntensity(point)` on each one.

---

## 57. Expanding the `Intersection` Cache

The `Intersection` class (inside `Intersectable`) already holds `geometry`, `point`, and `material`. Stage 7 adds more fields to avoid repeating the same calculations during lighting.

The new fields are **not** `final` — they are filled in later by the preprocessing helper methods in `SimpleRayTracer`.

```java
public static class Intersection {
    // --- already existed ---
    public final Geometry geometry;
    public final Point point;
    public final Material material;

    // --- new in Stage 7 ---
    /** The direction from the camera toward the hit point (not normalised, set by preprocessIntersection). */
    public Vector v;
    /** The surface normal at the hit point (set by preprocessIntersection). */
    public Vector normal;
    /** Dot product of v and normal (set by preprocessIntersection). */
    public double vNormal;
    /** The current light source being processed (set by preprocessLightSource). */
    public LightSource light;
    /** Direction from the light to the hit point (set by preprocessLightSource). */
    public Vector l;
    /** Dot product of l and normal (set by preprocessLightSource). */
    public double lNormal;
}
```

**Rules:**
- Do **not** change the existing `final` fields.
- The new fields are initialised to their zero/null defaults — they are filled in by the two helper methods below.
- All lighting calculations in `calcColor` and `calcLocalEffects` must **read** values from this object. Never recalculate them elsewhere.

---

## 58. Helper Methods in `RayTracerBase`

Add two `private` helper methods to `RayTracerBase` (or `SimpleRayTracer` — whichever class contains `calcColor`). These methods fill in the `Intersection` cache and return a `boolean` telling the caller whether to continue.

### 58.1 `preprocessIntersection`

```java
private boolean preprocessIntersection(Intersection intersection, Vector v) {
    intersection.v = v;
    intersection.normal = intersection.geometry.getNormal(intersection.point);
    intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
    return !isZero(intersection.vNormal);
}
```

- Sets `v`, `normal`, and `vNormal` on the intersection object.
- Returns `false` if `vNormal` is zero (the ray is parallel to the surface — no meaningful lighting).
- If this returns `false`, `calcColor` must return `Color.BLACK` immediately.

### 58.2 `preprocessLightSource`

```java
private boolean preprocessLightSource(Intersection intersection, LightSource light) {
    intersection.light = light;
    intersection.l = light.getL(intersection.point);
    intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
    return intersection.lNormal * intersection.vNormal > 0;
}
```

- Sets `light`, `l`, and `lNormal` on the intersection object.
- Returns `true` only when the light and the camera are on the **same side** of the surface (both dot products have the same sign). If they are on opposite sides, the light does not contribute to this point, so the caller skips it.

---

## 59. Updated `SimpleRayTracer` — `traceRay` and `calcColor`

### 59.1 `traceRay`

```java
public Color traceRay(Ray ray) {
    var intersections = scene.geometries.calcIntersections(ray);
    return intersections == null
        ? scene.background
        : calcColor(ray.findClosestIntersection(intersections), ray.direction());
}
```

`calcColor` now receives both the `Intersection` and the ray direction `v`.

### 59.2 `calcColor`

```java
private Color calcColor(Intersection intersection, Vector v) {
    return !preprocessIntersection(intersection, v) ? Color.BLACK
        : scene.ambientLight.getIntensity().scale(intersection.material.kA)
              .add(calcLocalEffects(intersection));
}
```

- Calls `preprocessIntersection` first. If it returns `false`, return `Color.BLACK`.
- Otherwise build the colour: ambient term plus the local (diffuse + specular) effects.
- `getEmission()` moves **inside** `calcLocalEffects` (it is part of the local colour, not the ambient term).

---

## 60. `calcLocalEffects` — Diffuse and Specular Loop

```java
private Color calcLocalEffects(Intersection intersection) {
    Color color = intersection.geometry.getEmission();
    for (LightSource lightSource : scene.lights) {
        if (preprocessLightSource(intersection, lightSource)) {
            color = color.add(
                lightSource.getIntensity(intersection.point)
                    .scale(calcDiffuse(intersection).add(calcSpecular(intersection)))
            );
        }
    }
    return color;
}
```

- Starts with the object's emission colour.
- Loops over every light source in `scene.lights`.
- Calls `preprocessLightSource` — skip this light if it returns `false`.
- Adds the light's contribution: `IL · (diffuse + specular)`.
- `calcDiffuse` and `calcSpecular` read all values they need from the `Intersection` object.

### 60.1 `calcDiffuse` — You Implement This

```java
private Double3 calcDiffuse(Intersection intersection) {
    // Use: intersection.material.kD, intersection.lNormal (already absolute value)
    // Formula: kD * |l · n|
}
```

### 60.2 `calcSpecular` — You Implement This

```java
private Double3 calcSpecular(Intersection intersection) {
    // Use: intersection.material.kS, intersection.material.nShininess,
    //      intersection.l, intersection.normal, intersection.v, intersection.lNormal
    // Reflection vector r = l - 2*(l·n)*n
    // Formula: kS * max(0, -v · r)^nShininess
}
```

**Rules:**
- Read all values from `intersection` — never recalculate them.
- Use `alignZero` before comparisons.
- Use `Math.pow` for the shininess exponent.
- If the specular term is negative (camera and reflection on opposite sides), clamp to zero.

---

## 61. Updated Package Structure (Stage 7)

```
primitives/
    Ray.java              ← add direction() accessor if not already present

lighting/
    Light.java            ← NEW abstract base class
    AmbientLight.java     ← extends Light (update constructor if needed)
    LightSource.java      ← NEW interface
    DirectionalLight.java ← NEW
    PointLight.java       ← NEW
    SpotLight.java        ← NEW (extends PointLight)

scene/
    Scene.java            ← add lights field + setter

geometries/
    api/
        Intersectable.java ← expand Intersection with new fields

renderer/
    RayTracerBase.java    ← add preprocessIntersection, preprocessLightSource
    SimpleRayTracer.java  ← update traceRay, calcColor; add calcLocalEffects,
                             calcDiffuse, calcSpecular

unittests/
    lighting/
        LightTests.java   ← PROVIDED — do not modify; make it pass
```

---

## 62. Unit Tests for Light Propagation

Before writing any implementation, write unit tests for `getL(Point)` and `getIntensity(Point)` in a new test class in `unittests/lighting/`.

These tests check the **calculations**, not the rendered image.

### 62.1 Test Table

| Method | `DirectionalLight` | `PointLight` | `SpotLight` |
|---|---|---|---|
| `getL(Point)` | 1 EP | 1 EP + 1 BV | 1 EP + 1 BV |
| `getIntensity(Point)` | 1 EP | 1 EP + 1 BV | 2 EP + 2 BV |

### 62.2 `DirectionalLight` Tests

- `getL`: EP — the returned vector equals the light's direction (constant, ignores the point).
- `getIntensity`: EP — the returned colour equals the original light intensity (no attenuation).

### 62.3 `PointLight` Tests

- `getL`: EP — a point in front of the light gives a normalised vector pointing from the light to the point.
  - BV — the point is exactly at the light position → `getL` must throw `IllegalArgumentException` (zero vector).
- `getIntensity`: EP — a normal point at some distance gives a weaker colour than the original (distance attenuation).
  - BV — the point is exactly at the light position → `getIntensity` must return the original intensity (no division by zero; distance is zero, so kC term dominates: result = intensity / kC).

### 62.4 `SpotLight` Tests

- `getL`: same EP and BV as `PointLight` (inherited behaviour).
- `getIntensity` EP cases:
  - EP01 — a point directly in front of the spotlight (dot product of `l` and `direction` is positive) → intensity is positive and weaker than the original.
  - EP02 — a point behind the spotlight (dot product is negative) → intensity is `Color.BLACK` (zero, clamped by `max(0, ...)`).
- `getIntensity` BV cases:
  - BV01 — the point is at the light position → same as `PointLight` BV: return original intensity.
  - BV02 — the point is exactly at 90° to the spotlight direction (dot product is exactly zero) → intensity is `Color.BLACK`.

### 62.5 Narrow-Beam Spotlight Tests (Bonus)

If you implement the narrow-beam spotlight bonus (§64), design your own EP and BV cases. Consider:
- A point inside the beam (angle is small).
- A point on the edge of the beam.
- A point just outside the beam.
- A point directly behind the light.

### 62.6 What to Assert

- For `getL`: assert the returned vector equals the expected unit vector (use `assertEquals` with the exact `Vector`).
- For `getIntensity`: assert the returned colour equals the expected `Color` (use `assertEquals`).
- For boundary cases that must throw: use `assertThrows`.
- All tests follow the EP/BVA section-header and TC-label rules from §16.

---

## 63. Rendering Tests — `LightTests`

A ready-made test class `LightTests` is provided. **Do not modify it.** Run it and make your implementation produce images that match the expected outputs shown in the course slides.

### 63.1 Test Case Set 1 — Two Triangles

The scene uses two triangles that share an edge, forming a V-shape. The camera sits at the origin and looks along the -Z axis.

Run the same scene three times with different light sources:
- `testRenderDirectionalLight` — directional light → uniform shading across both triangles.
- `testRenderPointLight` — point light → stronger near the light, fading with distance.
- `testRenderSpotLight` — spotlight pointing downward → focused beam on one area.

### 63.2 Test Case Set 2 — Sphere

The scene uses a sphere. Run it three times with different light sources. Because sphere normals change smoothly across the surface, the difference between the three light models is easy to see.

- `testRenderDirectionalLightSphere`
- `testRenderPointLightSphere`
- `testRenderSpotLightSphere`

### 63.3 Your Own Multi-Light Tests (Mandatory)

You must write two additional test methods that you add to a **new** test class (not to `LightTests`):

1. **Two-triangle scene with all three light types at once** — use different colours and directions for each light source. The image should clearly show the combined effect.
2. **Sphere scene with all three light types at once** — same idea.

For both tests, use different colours (not all white) and different positions/directions so the contributions of each light are visible.

### 63.4 What Can Go Wrong

| Symptom | Likely cause |
|---|---|
| Spotlight looks like a point light | `max(0, l · direction)` step is missing or wrong |
| Point light has no distance falloff | Attenuation formula is wrong or `kL`/`kQ` are not applied |
| Directional light has falloff | `getIntensity(Point)` incorrectly uses distance |
| Specular highlight in wrong place | Reflection vector formula is wrong |
| Image is all black (except ambient) | `kD` and `kS` are zero or `calcLocalEffects` is not called |
| Diffuse/specular on wrong side | `lNormal * vNormal > 0` check is missing or inverted |

---

## 64. Bonus — Narrow-Beam Spotlight

Implement a version of `SpotLight` that focuses the light into a tighter, more directed cone. This is worth 1 bonus point and **only** counts if submitted in Stage 7.

### 64.1 How It Works

In a regular `SpotLight`, intensity is scaled by `max(0, l · direction)`. For a narrow beam, raise this factor to a power:

```
narrowFactor = max(0, l · direction) ^ narrownessExponent
```

The higher the exponent, the tighter the beam. An exponent of 1 gives the regular spotlight behaviour.

### 64.2 Design Rules

- **Do not copy code from `SpotLight`.** Extend or delegate — never duplicate logic.
- Keep polymorphism: the narrow-beam spotlight is still a `LightSource` and can replace any other light in `scene.lights`.
- Provide a chained setter `setNarrowBeam(int exponent)` (returns `this`).
- The provided `LightTests` already contains bonus test methods — run them and match the expected images.

### 64.3 Bonus Test Design

Design your own EP and BV cases for the narrow-beam spotlight (see §62.5 above). The test class skeleton is in `LightTests` — fill in your test data.

---

> **Language reminder (Rule 0):** All JavaDoc, comments, and messages added in Stage 7 must follow the same plain-English rules as the rest of the project.

## 65. Stage 8 Overview — Shadows, Reflection, and Transparency

Stage 8 is the final stage with detailed step-by-step instructions. It is split into three parts:

- **Part I — Shadows:** Use secondary "shadow rays" to check whether a light source can actually reach an intersection point.
- **Part II — Reflection and Transparency:** Use secondary rays to compute global lighting effects — mirrors and see-through objects.
- **Part III — Transparency meets Shadows:** Make shadows aware of transparent objects so a partly transparent object casts only a partial shadow.

There are also three bonuses that can be completed any time before the final deadline:
- **Bonus 1:** Build a complex scene with at least 10 objects using all geometry types.
- **Bonus 2:** Add camera rotation (from Stage 4) and show the Bonus 1 scene from several angles.
- **Bonus 3:** Speed up shadow-ray intersection by adding a `maxDistance` filter inside every geometry's intersection method, so the code never computes hits that are too far away.

**Do not change the existing geometric model.** Only add new behaviour — new methods, new fields, and new classes.

---

## 66. Stage 8 Part I — Shadows

### 66.1 What Shadow Rays Are

Until now the renderer only created rays from the camera through each pixel ("primary rays"). In Stage 8 we also create "shadow rays". A shadow ray starts at an intersection point and travels toward a light source. If something blocks the path, the point is in shadow and that light source does not contribute to its colour.

Note: the shadow ray direction is the **opposite** of the vector `l` returned by `LightSource.getL(point)` — that is, `l.scale(-1)`.

### 66.2 Self-Shadowing Problem and the DELTA Shift

Because of small floating-point errors, a shadow ray that starts exactly on a surface may immediately re-intersect that same surface. This makes an object "shadow itself" in random patches.

The fix is to move the start of the shadow ray a tiny distance along the surface normal, toward the light. A constant `DELTA = 0.1` is used for this shift.

```java
private static final double DELTA = 0.1;
```

### 66.3 New Ray Constructor for Shifted Rays

To avoid duplicating the shift logic across shadow rays, reflection rays, and transparency rays, add a **new constructor** to `Ray`:

```java
/**
 * Creates a ray from a point, shifting the start slightly along the normal.
 * This prevents the ray from immediately hitting the same surface it starts on.
 *
 * @param origin    the original start point (before shifting)
 * @param direction the direction of the ray
 * @param normal    the surface normal used to decide which way to shift
 */
public Ray(Point origin, Vector direction, Vector normal) {
    // The shift direction is the normal, scaled +DELTA or -DELTA
    // depending on whether direction and normal point the same way.
    // If direction·normal is zero, do not shift at all.
}
```

- If `direction · normal > 0`, shift the origin by `+DELTA` along the normal.
- If `direction · normal < 0`, shift the origin by `-DELTA` along the normal.
- If `direction · normal == 0` (use `isZero`), use the original point with no shift.
- Move `DELTA` to the `Ray` class — remove any separate `DELTA` constant from `SimpleRayTracer`.

### 66.4 First Version of `unshaded`

Add a private method `unshaded` to `SimpleRayTracer`. It returns `true` when the light can reach the point (no blocker), and `false` when the point is in shadow.

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    return _scene.geometries.findIntersections(shadowRay) == null;
}
```

Call `unshaded` from `calcLocalEffects`: only add a light's contribution when `unshaded` returns `true`.

### 66.5 False Shadowing Bug — Light Behind the Object

After adding shadows, run all older tests again (regression). You will see that some images are now wrong — objects appear shadowed even when nothing should block the light.

The cause: `findIntersections` checks all shapes in the scene with no distance limit. A shape that is **behind** the light source (on the far side from the point) is counted as a blocker, even though it cannot actually block the light.

**Fix:** only count a blocker if it is **between** the intersection point and the light source — not beyond the light.

### 66.6 Adding `getDistance` to `LightSource`

To know how far away the light source is, add a new method to the `LightSource` interface:

```java
/**
 * Returns the distance from the given point to this light source.
 * For a directional light (which has no fixed position), return Double.POSITIVE_INFINITY.
 *
 * @param point the point to measure from
 * @return the distance to the light, or infinity for directional lights
 */
double getDistance(Point point);
```

Implement it in each light source class:
- `DirectionalLight` — return `Double.POSITIVE_INFINITY` (it has no real position).
- `PointLight` — return `_position.distance(point)`.
- `SpotLight` — inherited from `PointLight` (no change needed).

### 66.7 Default `unshaded` — Distance-Limited Shadow Check (Without Bonus 3)

Update `unshaded` so it only counts blockers that are **closer than the light source**:

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    var shadowIntersections = _scene.geometries.calcIntersections(shadowRay);
    if (shadowIntersections == null) return true;
    double lightDistance = intersection.light.getDistance(intersection.point);
    for (var shadowHit : shadowIntersections) {
        // Only count this hit if it is closer to the point than the light source is.
        if (alignZero(shadowHit.point.distance(intersection.point) - lightDistance) < 0)
            return false;
    }
    return true;
}
```

> **Note:** Keep `unshaded` in the code even after Part III adds `transparency()`. The instructor needs to be able to test both approaches separately.

### 66.8 Shadow Tests — `ShadowTests`

The provided test module `ShadowTests` has one fully built test that produces the left-hand image in the shadow test grid. You must create the remaining five images yourself by adjusting scene data:

**Row 1 — Move the triangle:**
- Move the triangle once (second image in the row).
- Move it again (third image in the row).
- The triangle's shadow shifts across the sphere.

**Row 2 — Move the light source:**
- Move the light source closer (two steps).
- The triangle's shadow on the sphere grows larger.

The test methods for these are partially filled in the provided file. Adjust positions so the result looks good to the eye — the result does not need to match the slides exactly.

There is also one more test at the end of `ShadowTests` that produces the "additional shadow test case" image (a sphere on a plane with soft-looking shadows).

---

## 67. Stage 8 Part II — Reflection and Transparency

### 67.1 What Global Effects Are

Until now the colour of a point depended only on local data: its normal, its material, and the direct light sources. In Part II we add **global effects**: the colour of a point can now be influenced by other parts of the scene through:
- **Reflection** — light bounces off a shiny surface (like a mirror).
- **Transparency** — light passes through a see-through object.

Both effects are computed by shooting more secondary rays and calculating their colour recursively.

### 67.2 New Material Fields

Add two new attenuation fields to `Material`:

| Field | Type | Default | Meaning |
|---|---|---|---|
| `kT` | `Double3` | `Double3.ZERO` | How much light passes through this object (transparency). `0` = fully opaque, `1` = fully transparent. |
| `kR` | `Double3` | `Double3.ZERO` | How much light bounces off this object (reflection). `0` = no reflection, `1` = perfect mirror. |

Provide two overloads for each setter, just like `kD` and `kS`:

```java
public Material setKT(Double3 kT) { this.kT = kT; return this; }
public Material setKT(double kT)  { this.kT = new Double3(kT); return this; }
public Material setKR(Double3 kR) { this.kR = kR; return this; }
public Material setKR(double kR)  { this.kR = new Double3(kR); return this; }
```

**Energy conservation:** In a realistic scene `kD + kS + kT + kR ≤ 1` per colour channel. This is not enforced by code but should be respected when setting up scenes.

### 67.3 Refactoring `SimpleRayTracer` for Recursive Colour

Add two constants and a helper method, and restructure `calcColor` so ambient light is added only once:

```java
private static final Double3 INITIAL_K = Double3.ONE;
private static final int MAX_CALC_COLOR_LEVEL = 10;
private static final double MIN_CALC_COLOR_K = 0.001;
```

**Non-recursive entry point** (called from `traceRay`):

```java
private Color calcColor(Intersection intersection, Vector v) {
    if (!preprocessIntersection(intersection, v)) return Color.BLACK;
    return _scene.ambientLight.getIntensity()
                              .scale(intersection.material.kA)
                              .add(calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K));
}
```

**Recursive method** (does not add ambient light again):

```java
private Color calcColor(Intersection intersection, int level, Double3 k) {
    Color color = calcLocalEffects(intersection, k);
    return level == 1 ? color
                      : color.add(calcGlobalEffects(intersection, level, k));
}
```

- `level` counts down from `MAX_CALC_COLOR_LEVEL` to 1. When it reaches 1, stop recursion — return only local effects.
- `k` is the running product of all attenuation factors along the current path. When it falls below `MIN_CALC_COLOR_K`, the contribution is too small to matter.

### 67.4 `findClosestIntersection` Helper

Add a private helper to `SimpleRayTracer` that finds the nearest hit point for any ray. Both the main tracing loop and the global effects code use this:

```java
private Intersection findClosestIntersection(Ray ray) {
    var hits = _scene.geometries.calcIntersections(ray);
    return hits == null ? null : ray.findClosestIntersection(hits);
}
```

Update `traceRay` to use it:

```java
public Color traceRay(Ray ray) {
    Intersection intersection = findClosestIntersection(ray);
    return intersection == null ? _scene.background
                                : calcColor(intersection, ray.getDirection());
}
```

### 67.5 `calcGlobalEffects` — Reflection and Transparency

```java
private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
    return calcGlobalEffect(constructTransparencyRay(intersection), level, k, intersection.material.kT)
          .add(calcGlobalEffect(constructReflectionRay(intersection), level, k, intersection.material.kR));
}

private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
    Double3 kkx = k.product(kx);
    if (kkx.lowerThan(MIN_CALC_COLOR_K)) return Color.BLACK;
    Intersection hit = findClosestIntersection(ray);
    if (hit == null) return _scene.background.scale(kx);
    return preprocessIntersection(hit, ray.getDirection())
           ? calcColor(hit, level - 1, kkx).scale(kx)
           : Color.BLACK;
}
```

- `kkx` is the new accumulated attenuation: current `k` multiplied by this material's coefficient (`kT` or `kR`).
- If `kkx` drops below `MIN_CALC_COLOR_K`, the path's contribution is invisible — stop recursing (return `Color.BLACK`).
- If the secondary ray hits nothing, return the scene background colour scaled by `kx`.

### 67.6 Constructing the Reflection Ray

The reflection direction is: `r = v - 2 · (v · n) · n`

```java
private Ray constructReflectionRay(Intersection intersection) {
    Vector r = intersection.v.subtract(
        intersection.normal.scale(2 * intersection.vNormal)
    );
    // Use the new Ray constructor to shift the start point away from the surface.
    return new Ray(intersection.point, r, intersection.normal);
}
```

### 67.7 Constructing the Transparency Ray

For this project, the transparency ray continues in the **same direction** as the incoming ray (no bending at the surface). The only change is that the ray start is shifted slightly to the other side of the surface:

```java
private Ray constructTransparencyRay(Intersection intersection) {
    // Use the new Ray constructor with the SAME direction as intersection.v.
    // The constructor will shift the start to the inside of the surface.
    return new Ray(intersection.point, intersection.v, intersection.normal);
}
```

### 67.8 Updating `calcLocalEffects` Signature

`calcLocalEffects` now receives the accumulated `k` so it can skip lights whose contribution is too small:

```java
private Color calcLocalEffects(Intersection intersection, Double3 k) {
    Color color = intersection.geometry.getEmission();
    for (LightSource lightSource : _scene.lights) {
        if (intersection.setAndValidateLightSource(lightSource)
                && unshaded(intersection)) {
            color = color.add(
                lightSource.getIntensity(intersection.point)
                           .scale(calcDiffuse(intersection).add(calcSpecular(intersection)))
            );
        }
    }
    return color;
}
```

Note: `unshaded` is still called here (Part I behaviour). Part III will replace the `unshaded` check with `transparency()`.

> The method `preprocessLightSource` from Stage 7 is renamed `setAndValidateLightSource` here for clarity — it sets the light-source cache fields **and** returns `true` only when the light and camera are on the same side of the surface.

### 67.9 Transparency and Reflection Tests — `TransparencyReflectionTests`

The provided test module contains three tests:

**Test 1 — Sphere within a sphere (transparency only):**
- Two spheres, one inside the other. The outer sphere is partly transparent.
- After Part II: you can see through the outer sphere, but shadows ignore transparency.
- After Part III: shadows respect transparency — you see a curved shadow cast by the inner sphere through the outer one.

**Test 2 — Two triangles acting as mirrors, two spheres:**
- The spheres reflect in both triangles; the reflections bounce back and forth.
- If `MAX_CALC_COLOR_LEVEL` is too low (e.g., 3), deeper reflections will be missing.
- Setting it to 10 shows all the reflections, at the cost of longer render time.

**Test 3 — A sphere on a plane with partial transparency (Part III preview):**
- A sphere that is partly see-through sits on a flat surface. A light is above.
- After Part III, the shadow under the sphere will be partially transparent.

---

## 68. Stage 8 Part III — Transparency Meets Shadows

### 68.1 The Problem

The `unshaded` method from Part I gives a simple yes/no answer: either a light reaches the point or it does not. This is wrong for partly transparent objects — they should let some light through and cast only a partial shadow.

### 68.2 Updating `unshaded` to Handle Transparent Objects

Update `unshaded` so that a partly transparent object **does not** count as a full blocker. Only count a blocker if its transparency coefficient `kT` is below the minimum threshold `MIN_CALC_COLOR_K`:

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    var shadowIntersections = _scene.geometries.calcIntersections(shadowRay);
    if (shadowIntersections == null) return true;
    double lightDistance = intersection.light.getDistance(intersection.point);
    for (var shadowHit : shadowIntersections) {
        if (alignZero(shadowHit.point.distance(intersection.point) - lightDistance) < 0) {
            // If this blocking object is nearly opaque, the point is in full shadow.
            if (shadowHit.geometry.getMaterial().kT.lowerThan(MIN_CALC_COLOR_K))
                return false;
        }
    }
    return true;
}
```

This gives us "transparent objects cast no shadow at all" — a simple but not fully realistic result (left-hand image in test 3).

### 68.3 New `transparency` Method — Partial Shadows

Replace the all-or-nothing shadow check with a method that computes a **running transparency product** along the shadow ray. The product starts at `Double3.ONE` (full light) and is multiplied by each blocker's `kT`. The result is used to scale the light's contribution.

```java
private Double3 transparency(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    var shadowIntersections = _scene.geometries.calcIntersections(shadowRay);
    Double3 ktr = Double3.ONE;
    if (shadowIntersections == null) return ktr;
    double lightDistance = intersection.light.getDistance(intersection.point);
    for (var shadowHit : shadowIntersections) {
        if (alignZero(shadowHit.point.distance(intersection.point) - lightDistance) < 0) {
            ktr = ktr.product(shadowHit.geometry.getMaterial().kT);
            // Early exit: if the accumulated transparency is already negligible, stop.
            if (ktr.lowerThan(MIN_CALC_COLOR_K)) return Double3.ZERO;
        }
    }
    return ktr;
}
```

- `ktr` is the accumulated transparency. The more opaque blockers along the path, the smaller it gets.
- If `ktr` drops below `MIN_CALC_COLOR_K`, stop early and return `Double3.ZERO` (no light gets through).

### 68.4 Updating `calcLocalEffects` to Use `transparency`

Replace the `unshaded` call with `transparency`. Then check whether the combined attenuation `ktr * k` is still large enough to matter before adding the light's contribution:

```java
private Color calcLocalEffects(Intersection intersection, Double3 k) {
    Color color = intersection.geometry.getEmission();
    for (LightSource lightSource : _scene.lights) {
        if (intersection.setAndValidateLightSource(lightSource)) {
            Double3 ktr = transparency(intersection);
            if (!ktr.product(k).lowerThan(MIN_CALC_COLOR_K)) {
                color = color.add(
                    lightSource.getIntensity(intersection.point)
                               .scale(ktr)
                               .scale(calcDiffuse(intersection).add(calcSpecular(intersection)))
                );
            }
        }
    }
    return color;
}
```

- `ktr` replaces the boolean `unshaded` result.
- `ktr.product(k)` is the total contribution weight. If it is too small, skip the calculation entirely.
- The light intensity is scaled by `ktr` before adding diffuse and specular terms.

### 68.5 `isGreaterThan` on `Double3`

The course instructions mention adding `isGreaterThan(double)` to `Double3`. However, **`Double3` is a provided class — do not modify it**. Instead, use `lowerThan` with negated logic:

```java
// Instead of: ktr.product(k).isGreaterThan(MIN_CALC_COLOR_K)
// Use:
!ktr.product(k).lowerThan(MIN_CALC_COLOR_K)
```

This is De Morgan's law and avoids any change to the provided file.

> **Important:** Do **not** delete `unshaded`. The instructor will test both approaches. Keep both methods in the code.

---

## 69. Bonus 1 — Complex Scene

Build a scene with **at least 10 objects** that uses every geometry type you have implemented so far (sphere, plane, triangle, cylinder, tube, and any others). The scene must include:
- At least one object with reflection (`kR > 0`).
- At least one object with transparency (`kT > 0`).
- At least two different types of light source.

Place the image-generation call in a test method inside a new test class (not in `ShadowTests` or `TransparencyReflectionTests`). The image should look visually impressive. This bonus can be submitted any time before the final project deadline.

---

## 70. Bonus 2 — Camera Rotation with Multiple Viewpoints

This bonus requires Bonus 1 first (you need a complex scene to show). It also requires the camera rotation feature from Stage 4.

Create a test that renders the Bonus 1 scene from **at least three different camera positions and rotation angles**. The images must clearly show that the same scene looks different when the camera moves and rotates.

Place all viewpoint renders in the same test class as Bonus 1.

---

## 71. Bonus 3 — Distance-Limited Intersection (`maxDistance`)

This bonus speeds up shadow-ray testing by stopping geometry calculations early if the candidate hit is farther away than the light source.

### 71.1 Changes to `Intersectable`

Add a new overloaded `calcIntersections` method and update `calcIntersectionsHelper`:

```java
// New overload — limits results to hits within maxDistance from the ray origin
public final List<Intersection> calcIntersections(Ray ray, double maxDistance) {
    return calcIntersectionsHelper(ray, maxDistance);
}

// Updated non-limited version — calls the new method with no distance limit
public final List<Intersection> calcIntersections(Ray ray) {
    return calcIntersections(ray, Double.POSITIVE_INFINITY);
}

// All subclasses now override this version
protected abstract List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance);
```

Remove the old `calcIntersectionsHelper(Ray ray)` — all geometry classes must implement the new two-parameter version instead.

### 71.2 Changes to Every Geometry Class

In each geometry's `calcIntersectionsHelper`, after computing the `t` value for each candidate hit, check:

```java
if (alignZero(t - maxDistance) > 0) {
    // This hit is beyond maxDistance — skip it
    continue; // or do not add it to the result list
}
```

Only return hits where `alignZero(t - maxDistance) <= 0`.

### 71.3 Changes to `Geometries`

`Geometries.calcIntersectionsHelper` must pass `maxDistance` through to each child:

```java
protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
    List<Intersection> result = null;
    for (Intersectable child : _geometries) {
        var hits = child.calcIntersections(ray, maxDistance);
        if (hits != null) {
            if (result == null) result = new ArrayList<>(hits);
            else result.addAll(hits);
        }
    }
    return result;
}
```

### 71.4 Updated `unshaded` Using Bonus 3

Once Bonus 3 is in place, `unshaded` no longer needs to filter hits after the fact. It can ask for only the relevant hits up front:

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    double lightDistance = intersection.light.getDistance(intersection.point);
    return _scene.geometries.calcIntersections(shadowRay, lightDistance) == null;
}
```

### 71.5 `maxDistance` Tests

Write new unit tests for every geometry class that verify the distance filter. For each geometry, test these boundary cases:

| Case | Expected result |
|---|---|
| `t < maxDistance` | The hit is returned (it is within range). |
| `t == maxDistance` | The hit is returned (on the boundary, inclusive). |
| `t > maxDistance` | The hit is **not** returned (it is out of range). |

Label these tests `TC01`, `TC02`, `TC03` following the usual EP/BVA conventions.

---

## 72. Stage 8 — Updated Package Structure

```
primitives/
    Ray.java               ← add new constructor Ray(Point, Vector, Vector)
                             move DELTA constant here

geometries/
    api/
        Intersectable.java ← add calcIntersections(Ray, double) [Bonus 3]
                             update calcIntersectionsHelper signature [Bonus 3]
    impl/
        (all geometry classes) ← update calcIntersectionsHelper to support maxDistance [Bonus 3]

lighting/
    LightSource.java       ← add getDistance(Point) method

renderer/
    SimpleRayTracer.java   ← add constants MAX_CALC_COLOR_LEVEL, INITIAL_K, MIN_CALC_COLOR_K
                             add findClosestIntersection(Ray)
                             add constructReflectionRay(Intersection)
                             add constructTransparencyRay(Intersection)
                             add calcGlobalEffects(Intersection, int, Double3)
                             add calcGlobalEffect(Ray, int, Double3, Double3)
                             add transparency(Intersection)
                             update unshaded(Intersection) twice (§66.7, §68.2)
                             update calcColor to two overloads
                             update calcLocalEffects signature

unittests/
    renderer/
        ShadowTests.java             ← PROVIDED (partial) — complete the missing tests
        TransparencyReflectionTests.java ← PROVIDED — do not modify; make it pass
```

---

## 73. Stage 8 — Common Mistakes to Avoid

| Symptom | Likely cause |
|---|---|
| Object shadows itself (random dark patches) | Shadow ray is not shifted by DELTA along the normal |
| Shapes far behind the light create false shadows | `getDistance` is not implemented, or the distance filter is not applied |
| Reflection is completely black | `constructReflectionRay` direction is wrong, or `kR` is zero |
| Transparency shows nothing behind the object | `constructTransparencyRay` uses the wrong direction, or `kT` is zero |
| Ambient light gets brighter with each bounce | Ambient light is added inside the recursive `calcColor(intersection, level, k)` — move it to the non-recursive wrapper only |
| Recursion never stops | `MIN_CALC_COLOR_K` check is missing or `level` is never decremented |
| `Double3` compile error for `isGreaterThan` | Do not add methods to the provided `Double3` class — use `!lowerThan(...)` instead |
| `unshaded` is deleted | Keep it — the instructor tests both `unshaded` and `transparency` |

---

> **Language reminder (Rule 0):** All JavaDoc, comments, and messages added in Stage 8 must follow the same plain-English rules as the rest of the project.
## 65. Stage 8 Overview — Shadows, Reflection, and Transparency

Stage 8 is the final stage with detailed step-by-step instructions. It is split into three parts:

- **Part I — Shadows:** Use secondary "shadow rays" to check whether a light source can actually reach an intersection point.
- **Part II — Reflection and Transparency:** Use secondary rays to compute global lighting effects — mirrors and see-through objects.
- **Part III — Transparency meets Shadows:** Make shadows aware of transparent objects so a partly transparent object casts only a partial shadow.

There are also three bonuses that can be completed any time before the final deadline:
- **Bonus 1:** Build a complex scene with at least 10 objects using all geometry types.
- **Bonus 2:** Add camera rotation (from Stage 4) and show the Bonus 1 scene from several angles.
- **Bonus 3:** Speed up shadow-ray intersection by adding a `maxDistance` filter inside every geometry's intersection method, so the code never computes hits that are too far away.

**Do not change the existing geometric model.** Only add new behaviour — new methods, new fields, and new classes.

---

## 66. Stage 8 Part I — Shadows

### 66.1 What Shadow Rays Are

Until now the renderer only created rays from the camera through each pixel ("primary rays"). In Stage 8 we also create "shadow rays". A shadow ray starts at an intersection point and travels toward a light source. If something blocks the path, the point is in shadow and that light source does not contribute to its colour.

Note: the shadow ray direction is the **opposite** of the vector `l` returned by `LightSource.getL(point)` — that is, `l.scale(-1)`.

### 66.2 Self-Shadowing Problem and the DELTA Shift

Because of small floating-point errors, a shadow ray that starts exactly on a surface may immediately re-intersect that same surface. This makes an object "shadow itself" in random patches.

The fix is to move the start of the shadow ray a tiny distance along the surface normal, toward the light. A constant `DELTA = 0.1` is used for this shift.

```java
private static final double DELTA = 0.1;
```

### 66.3 New Ray Constructor for Shifted Rays

To avoid duplicating the shift logic across shadow rays, reflection rays, and transparency rays, add a **new constructor** to `Ray`:

```java
/**
 * Creates a ray from a point, shifting the start slightly along the normal.
 * This prevents the ray from immediately hitting the same surface it starts on.
 *
 * @param origin    the original start point (before shifting)
 * @param direction the direction of the ray
 * @param normal    the surface normal used to decide which way to shift
 */
public Ray(Point origin, Vector direction, Vector normal) {
    // The shift direction is the normal, scaled +DELTA or -DELTA
    // depending on whether direction and normal point the same way.
    // If direction·normal is zero, do not shift at all.
}
```

- If `direction · normal > 0`, shift the origin by `+DELTA` along the normal.
- If `direction · normal < 0`, shift the origin by `-DELTA` along the normal.
- If `direction · normal == 0` (use `isZero`), use the original point with no shift.
- Move `DELTA` to the `Ray` class — remove any separate `DELTA` constant from `SimpleRayTracer`.

### 66.4 First Version of `unshaded`

Add a private method `unshaded` to `SimpleRayTracer`. It returns `true` when the light can reach the point (no blocker), and `false` when the point is in shadow.

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    return _scene.geometries.findIntersections(shadowRay) == null;
}
```

Call `unshaded` from `calcLocalEffects`: only add a light's contribution when `unshaded` returns `true`.

### 66.5 False Shadowing Bug — Light Behind the Object

After adding shadows, run all older tests again (regression). You will see that some images are now wrong — objects appear shadowed even when nothing should block the light.

The cause: `findIntersections` checks all shapes in the scene with no distance limit. A shape that is **behind** the light source (on the far side from the point) is counted as a blocker, even though it cannot actually block the light.

**Fix:** only count a blocker if it is **between** the intersection point and the light source — not beyond the light.

### 66.6 Adding `getDistance` to `LightSource`

To know how far away the light source is, add a new method to the `LightSource` interface:

```java
/**
 * Returns the distance from the given point to this light source.
 * For a directional light (which has no fixed position), return Double.POSITIVE_INFINITY.
 *
 * @param point the point to measure from
 * @return the distance to the light, or infinity for directional lights
 */
double getDistance(Point point);
```

Implement it in each light source class:
- `DirectionalLight` — return `Double.POSITIVE_INFINITY` (it has no real position).
- `PointLight` — return `_position.distance(point)`.
- `SpotLight` — inherited from `PointLight` (no change needed).

### 66.7 Default `unshaded` — Distance-Limited Shadow Check (Without Bonus 3)

Update `unshaded` so it only counts blockers that are **closer than the light source**:

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    var shadowIntersections = _scene.geometries.calcIntersections(shadowRay);
    if (shadowIntersections == null) return true;
    double lightDistance = intersection.light.getDistance(intersection.point);
    for (var shadowHit : shadowIntersections) {
        // Only count this hit if it is closer to the point than the light source is.
        if (alignZero(shadowHit.point.distance(intersection.point) - lightDistance) < 0)
            return false;
    }
    return true;
}
```

> **Note:** Keep `unshaded` in the code even after Part III adds `transparency()`. The instructor needs to be able to test both approaches separately.

### 66.8 Shadow Tests — `ShadowTests`

The provided test module `ShadowTests` has one fully built test that produces the left-hand image in the shadow test grid. You must create the remaining five images yourself by adjusting scene data:

**Row 1 — Move the triangle:**
- Move the triangle once (second image in the row).
- Move it again (third image in the row).
- The triangle's shadow shifts across the sphere.

**Row 2 — Move the light source:**
- Move the light source closer (two steps).
- The triangle's shadow on the sphere grows larger.

The test methods for these are partially filled in the provided file. Adjust positions so the result looks good to the eye — the result does not need to match the slides exactly.

There is also one more test at the end of `ShadowTests` that produces the "additional shadow test case" image (a sphere on a plane with soft-looking shadows).

---

## 67. Stage 8 Part II — Reflection and Transparency

### 67.1 What Global Effects Are

Until now the colour of a point depended only on local data: its normal, its material, and the direct light sources. In Part II we add **global effects**: the colour of a point can now be influenced by other parts of the scene through:
- **Reflection** — light bounces off a shiny surface (like a mirror).
- **Transparency** — light passes through a see-through object.

Both effects are computed by shooting more secondary rays and calculating their colour recursively.

### 67.2 New Material Fields

Add two new attenuation fields to `Material`:

| Field | Type | Default | Meaning |
|---|---|---|---|
| `kT` | `Double3` | `Double3.ZERO` | How much light passes through this object (transparency). `0` = fully opaque, `1` = fully transparent. |
| `kR` | `Double3` | `Double3.ZERO` | How much light bounces off this object (reflection). `0` = no reflection, `1` = perfect mirror. |

Provide two overloads for each setter, just like `kD` and `kS`:

```java
public Material setKT(Double3 kT) { this.kT = kT; return this; }
public Material setKT(double kT)  { this.kT = new Double3(kT); return this; }
public Material setKR(Double3 kR) { this.kR = kR; return this; }
public Material setKR(double kR)  { this.kR = new Double3(kR); return this; }
```

**Energy conservation:** In a realistic scene `kD + kS + kT + kR ≤ 1` per colour channel. This is not enforced by code but should be respected when setting up scenes.

### 67.3 Refactoring `SimpleRayTracer` for Recursive Colour

Add two constants and a helper method, and restructure `calcColor` so ambient light is added only once:

```java
private static final Double3 INITIAL_K = Double3.ONE;
private static final int MAX_CALC_COLOR_LEVEL = 10;
private static final double MIN_CALC_COLOR_K = 0.001;
```

**Non-recursive entry point** (called from `traceRay`):

```java
private Color calcColor(Intersection intersection, Vector v) {
    if (!preprocessIntersection(intersection, v)) return Color.BLACK;
    return _scene.ambientLight.getIntensity()
                              .scale(intersection.material.kA)
                              .add(calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K));
}
```

**Recursive method** (does not add ambient light again):

```java
private Color calcColor(Intersection intersection, int level, Double3 k) {
    Color color = calcLocalEffects(intersection, k);
    return level == 1 ? color
                      : color.add(calcGlobalEffects(intersection, level, k));
}
```

- `level` counts down from `MAX_CALC_COLOR_LEVEL` to 1. When it reaches 1, stop recursion — return only local effects.
- `k` is the running product of all attenuation factors along the current path. When it falls below `MIN_CALC_COLOR_K`, the contribution is too small to matter.

### 67.4 `findClosestIntersection` Helper

Add a private helper to `SimpleRayTracer` that finds the nearest hit point for any ray. Both the main tracing loop and the global effects code use this:

```java
private Intersection findClosestIntersection(Ray ray) {
    var hits = _scene.geometries.calcIntersections(ray);
    return hits == null ? null : ray.findClosestIntersection(hits);
}
```

Update `traceRay` to use it:

```java
public Color traceRay(Ray ray) {
    Intersection intersection = findClosestIntersection(ray);
    return intersection == null ? _scene.background
                                : calcColor(intersection, ray.getDirection());
}
```

### 67.5 `calcGlobalEffects` — Reflection and Transparency

```java
private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
    return calcGlobalEffect(constructTransparencyRay(intersection), level, k, intersection.material.kT)
          .add(calcGlobalEffect(constructReflectionRay(intersection), level, k, intersection.material.kR));
}

private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
    Double3 kkx = k.product(kx);
    if (kkx.lowerThan(MIN_CALC_COLOR_K)) return Color.BLACK;
    Intersection hit = findClosestIntersection(ray);
    if (hit == null) return _scene.background.scale(kx);
    return preprocessIntersection(hit, ray.getDirection())
           ? calcColor(hit, level - 1, kkx).scale(kx)
           : Color.BLACK;
}
```

- `kkx` is the new accumulated attenuation: current `k` multiplied by this material's coefficient (`kT` or `kR`).
- If `kkx` drops below `MIN_CALC_COLOR_K`, the path's contribution is invisible — stop recursing (return `Color.BLACK`).
- If the secondary ray hits nothing, return the scene background colour scaled by `kx`.

### 67.6 Constructing the Reflection Ray

The reflection direction is: `r = v - 2 · (v · n) · n`

```java
private Ray constructReflectionRay(Intersection intersection) {
    Vector r = intersection.v.subtract(
        intersection.normal.scale(2 * intersection.vNormal)
    );
    // Use the new Ray constructor to shift the start point away from the surface.
    return new Ray(intersection.point, r, intersection.normal);
}
```

### 67.7 Constructing the Transparency Ray

For this project, the transparency ray continues in the **same direction** as the incoming ray (no bending at the surface). The only change is that the ray start is shifted slightly to the other side of the surface:

```java
private Ray constructTransparencyRay(Intersection intersection) {
    // Use the new Ray constructor with the SAME direction as intersection.v.
    // The constructor will shift the start to the inside of the surface.
    return new Ray(intersection.point, intersection.v, intersection.normal);
}
```

### 67.8 Updating `calcLocalEffects` Signature

`calcLocalEffects` now receives the accumulated `k` so it can skip lights whose contribution is too small:

```java
private Color calcLocalEffects(Intersection intersection, Double3 k) {
    Color color = intersection.geometry.getEmission();
    for (LightSource lightSource : _scene.lights) {
        if (intersection.setAndValidateLightSource(lightSource)
                && unshaded(intersection)) {
            color = color.add(
                lightSource.getIntensity(intersection.point)
                           .scale(calcDiffuse(intersection).add(calcSpecular(intersection)))
            );
        }
    }
    return color;
}
```

Note: `unshaded` is still called here (Part I behaviour). Part III will replace the `unshaded` check with `transparency()`.

> The method `preprocessLightSource` from Stage 7 is renamed `setAndValidateLightSource` here for clarity — it sets the light-source cache fields **and** returns `true` only when the light and camera are on the same side of the surface.

### 67.9 Transparency and Reflection Tests — `TransparencyReflectionTests`

The provided test module contains three tests:

**Test 1 — Sphere within a sphere (transparency only):**
- Two spheres, one inside the other. The outer sphere is partly transparent.
- After Part II: you can see through the outer sphere, but shadows ignore transparency.
- After Part III: shadows respect transparency — you see a curved shadow cast by the inner sphere through the outer one.

**Test 2 — Two triangles acting as mirrors, two spheres:**
- The spheres reflect in both triangles; the reflections bounce back and forth.
- If `MAX_CALC_COLOR_LEVEL` is too low (e.g., 3), deeper reflections will be missing.
- Setting it to 10 shows all the reflections, at the cost of longer render time.

**Test 3 — A sphere on a plane with partial transparency (Part III preview):**
- A sphere that is partly see-through sits on a flat surface. A light is above.
- After Part III, the shadow under the sphere will be partially transparent.

---

## 68. Stage 8 Part III — Transparency Meets Shadows

### 68.1 The Problem

The `unshaded` method from Part I gives a simple yes/no answer: either a light reaches the point or it does not. This is wrong for partly transparent objects — they should let some light through and cast only a partial shadow.

### 68.2 Updating `unshaded` to Handle Transparent Objects

Update `unshaded` so that a partly transparent object **does not** count as a full blocker. Only count a blocker if its transparency coefficient `kT` is below the minimum threshold `MIN_CALC_COLOR_K`:

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    var shadowIntersections = _scene.geometries.calcIntersections(shadowRay);
    if (shadowIntersections == null) return true;
    double lightDistance = intersection.light.getDistance(intersection.point);
    for (var shadowHit : shadowIntersections) {
        if (alignZero(shadowHit.point.distance(intersection.point) - lightDistance) < 0) {
            // If this blocking object is nearly opaque, the point is in full shadow.
            if (shadowHit.geometry.getMaterial().kT.lowerThan(MIN_CALC_COLOR_K))
                return false;
        }
    }
    return true;
}
```

This gives us "transparent objects cast no shadow at all" — a simple but not fully realistic result (left-hand image in test 3).

### 68.3 New `transparency` Method — Partial Shadows

Replace the all-or-nothing shadow check with a method that computes a **running transparency product** along the shadow ray. The product starts at `Double3.ONE` (full light) and is multiplied by each blocker's `kT`. The result is used to scale the light's contribution.

```java
private Double3 transparency(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    var shadowIntersections = _scene.geometries.calcIntersections(shadowRay);
    Double3 ktr = Double3.ONE;
    if (shadowIntersections == null) return ktr;
    double lightDistance = intersection.light.getDistance(intersection.point);
    for (var shadowHit : shadowIntersections) {
        if (alignZero(shadowHit.point.distance(intersection.point) - lightDistance) < 0) {
            ktr = ktr.product(shadowHit.geometry.getMaterial().kT);
            // Early exit: if the accumulated transparency is already negligible, stop.
            if (ktr.lowerThan(MIN_CALC_COLOR_K)) return Double3.ZERO;
        }
    }
    return ktr;
}
```

- `ktr` is the accumulated transparency. The more opaque blockers along the path, the smaller it gets.
- If `ktr` drops below `MIN_CALC_COLOR_K`, stop early and return `Double3.ZERO` (no light gets through).

### 68.4 Updating `calcLocalEffects` to Use `transparency`

Replace the `unshaded` call with `transparency`. Then check whether the combined attenuation `ktr * k` is still large enough to matter before adding the light's contribution:

```java
private Color calcLocalEffects(Intersection intersection, Double3 k) {
    Color color = intersection.geometry.getEmission();
    for (LightSource lightSource : _scene.lights) {
        if (intersection.setAndValidateLightSource(lightSource)) {
            Double3 ktr = transparency(intersection);
            if (!ktr.product(k).lowerThan(MIN_CALC_COLOR_K)) {
                color = color.add(
                    lightSource.getIntensity(intersection.point)
                               .scale(ktr)
                               .scale(calcDiffuse(intersection).add(calcSpecular(intersection)))
                );
            }
        }
    }
    return color;
}
```

- `ktr` replaces the boolean `unshaded` result.
- `ktr.product(k)` is the total contribution weight. If it is too small, skip the calculation entirely.
- The light intensity is scaled by `ktr` before adding diffuse and specular terms.

### 68.5 `isGreaterThan` on `Double3`

The course instructions mention adding `isGreaterThan(double)` to `Double3`. However, **`Double3` is a provided class — do not modify it**. Instead, use `lowerThan` with negated logic:

```java
// Instead of: ktr.product(k).isGreaterThan(MIN_CALC_COLOR_K)
// Use:
!ktr.product(k).lowerThan(MIN_CALC_COLOR_K)
```

This is De Morgan's law and avoids any change to the provided file.

> **Important:** Do **not** delete `unshaded`. The instructor will test both approaches. Keep both methods in the code.

---

## 69. Bonus 1 — Complex Scene

Build a scene with **at least 10 objects** that uses every geometry type you have implemented so far (sphere, plane, triangle, cylinder, tube, and any others). The scene must include:
- At least one object with reflection (`kR > 0`).
- At least one object with transparency (`kT > 0`).
- At least two different types of light source.

Place the image-generation call in a test method inside a new test class (not in `ShadowTests` or `TransparencyReflectionTests`). The image should look visually impressive. This bonus can be submitted any time before the final project deadline.

---

## 70. Bonus 2 — Camera Rotation with Multiple Viewpoints

This bonus requires Bonus 1 first (you need a complex scene to show). It also requires the camera rotation feature from Stage 4.

Create a test that renders the Bonus 1 scene from **at least three different camera positions and rotation angles**. The images must clearly show that the same scene looks different when the camera moves and rotates.

Place all viewpoint renders in the same test class as Bonus 1.

---

## 71. Bonus 3 — Distance-Limited Intersection (`maxDistance`)

This bonus speeds up shadow-ray testing by stopping geometry calculations early if the candidate hit is farther away than the light source.

### 71.1 Changes to `Intersectable`

Add a new overloaded `calcIntersections` method and update `calcIntersectionsHelper`:

```java
// New overload — limits results to hits within maxDistance from the ray origin
public final List<Intersection> calcIntersections(Ray ray, double maxDistance) {
    return calcIntersectionsHelper(ray, maxDistance);
}

// Updated non-limited version — calls the new method with no distance limit
public final List<Intersection> calcIntersections(Ray ray) {
    return calcIntersections(ray, Double.POSITIVE_INFINITY);
}

// All subclasses now override this version
protected abstract List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance);
```

Remove the old `calcIntersectionsHelper(Ray ray)` — all geometry classes must implement the new two-parameter version instead.

### 71.2 Changes to Every Geometry Class

In each geometry's `calcIntersectionsHelper`, after computing the `t` value for each candidate hit, check:

```java
if (alignZero(t - maxDistance) > 0) {
    // This hit is beyond maxDistance — skip it
    continue; // or do not add it to the result list
}
```

Only return hits where `alignZero(t - maxDistance) <= 0`.

### 71.3 Changes to `Geometries`

`Geometries.calcIntersectionsHelper` must pass `maxDistance` through to each child:

```java
protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
    List<Intersection> result = null;
    for (Intersectable child : _geometries) {
        var hits = child.calcIntersections(ray, maxDistance);
        if (hits != null) {
            if (result == null) result = new ArrayList<>(hits);
            else result.addAll(hits);
        }
    }
    return result;
}
```

### 71.4 Updated `unshaded` Using Bonus 3

Once Bonus 3 is in place, `unshaded` no longer needs to filter hits after the fact. It can ask for only the relevant hits up front:

```java
private boolean unshaded(Intersection intersection) {
    Vector pointToLight = intersection.l.scale(-1);
    Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
    double lightDistance = intersection.light.getDistance(intersection.point);
    return _scene.geometries.calcIntersections(shadowRay, lightDistance) == null;
}
```

### 71.5 `maxDistance` Tests

Write new unit tests for every geometry class that verify the distance filter. For each geometry, test these boundary cases:

| Case | Expected result |
|---|---|
| `t < maxDistance` | The hit is returned (it is within range). |
| `t == maxDistance` | The hit is returned (on the boundary, inclusive). |
| `t > maxDistance` | The hit is **not** returned (it is out of range). |

Label these tests `TC01`, `TC02`, `TC03` following the usual EP/BVA conventions.

---

## 72. Stage 8 — Updated Package Structure

```
primitives/
    Ray.java               ← add new constructor Ray(Point, Vector, Vector)
                             move DELTA constant here

geometries/
    api/
        Intersectable.java ← add calcIntersections(Ray, double) [Bonus 3]
                             update calcIntersectionsHelper signature [Bonus 3]
    impl/
        (all geometry classes) ← update calcIntersectionsHelper to support maxDistance [Bonus 3]

lighting/
    LightSource.java       ← add getDistance(Point) method

renderer/
    SimpleRayTracer.java   ← add constants MAX_CALC_COLOR_LEVEL, INITIAL_K, MIN_CALC_COLOR_K
                             add findClosestIntersection(Ray)
                             add constructReflectionRay(Intersection)
                             add constructTransparencyRay(Intersection)
                             add calcGlobalEffects(Intersection, int, Double3)
                             add calcGlobalEffect(Ray, int, Double3, Double3)
                             add transparency(Intersection)
                             update unshaded(Intersection) twice (§66.7, §68.2)
                             update calcColor to two overloads
                             update calcLocalEffects signature

unittests/
    renderer/
        ShadowTests.java             ← PROVIDED (partial) — complete the missing tests
        TransparencyReflectionTests.java ← PROVIDED — do not modify; make it pass
```

---

## 73. Stage 8 — Common Mistakes to Avoid

| Symptom | Likely cause |
|---|---|
| Object shadows itself (random dark patches) | Shadow ray is not shifted by DELTA along the normal |
| Shapes far behind the light create false shadows | `getDistance` is not implemented, or the distance filter is not applied |
| Reflection is completely black | `constructReflectionRay` direction is wrong, or `kR` is zero |
| Transparency shows nothing behind the object | `constructTransparencyRay` uses the wrong direction, or `kT` is zero |
| Ambient light gets brighter with each bounce | Ambient light is added inside the recursive `calcColor(intersection, level, k)` — move it to the non-recursive wrapper only |
| Recursion never stops | `MIN_CALC_COLOR_K` check is missing or `level` is never decremented |
| `Double3` compile error for `isGreaterThan` | Do not add methods to the provided `Double3` class — use `!lowerThan(...)` instead |
| `unshaded` is deleted | Keep it — the instructor tests both `unshaded` and `transparency` |

---

> **Language reminder (Rule 0):** All JavaDoc, comments, and messages added in Stage 8 must follow the same plain-English rules as the rest of the project.