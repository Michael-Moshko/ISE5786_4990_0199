# AI Agent Rules — ISE Ray Tracer Project

This file contains **mandatory coding rules** for this project.
Every time you generate or modify Java code in this project, you **must** follow all rules below without exception.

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

Stage 2 follows strict TDD:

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
