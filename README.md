# ISE Ray Tracer — Java 3D Rendering Engine

> A fully featured, physically-inspired ray tracer built in Java as part of the ISE Software Engineering course.  
> The project covers the complete rendering pipeline — from mathematical primitives all the way to multi-threaded, anti-aliased image output.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Architecture Overview](#architecture-overview)
3. [Package Structure](#package-structure)
4. [Package Details](#package-details)
   - [primitives](#-primitivespkg)
   - [geometries / api](#-geometriesapi)
   - [geometries / impl](#-geometriesimpl)
   - [lighting](#-lighting)
   - [scene](#-scene)
   - [renderer](#-renderer)
5. [Rendering Pipeline](#rendering-pipeline)
6. [Anti-Aliasing & Adaptive Super-Sampling](#anti-aliasing--adaptive-super-sampling)
7. [Multi-Threading](#multi-threading)
8. [Material System & Phong Model](#material-system--phong-model)
9. [Scene Parsing (XML & JSON)](#scene-parsing-xml--json)
10. [Testing Strategy](#testing-strategy)
11. [Design Principles](#design-principles)
12. [Performance Results — Grand Hall Scene](#performance-results--grand-hall-scene)
13. [Teapot Scene — OBJ Mesh Rendering](#teapot-scene--obj-mesh-rendering)

---

## Project Overview

This ray tracer was built incrementally across multiple stages, following a strict **Test-Driven Development (TDD)** workflow. Each stage adds a new capability on top of the previous one, never breaking existing functionality.

The final renderer supports:

- **Full Phong shading** — ambient, diffuse, specular, emission
- **Shadows** — hard shadows with partial transparency support
- **Reflections & Refractions** — recursive, depth-limited ray bouncing
- **Anti-Aliasing** — regular multi-point supersampling via a configurable Blackboard
- **Adaptive Super-Sampling (ASS)** — recursive, edge-aware sampling that is much faster than brute-force AA
- **Multi-threaded rendering** — parallel streams (Java Fork-Join) or raw Java threads
- **Scene file parsing** — XML and JSON formats
- **OBJ mesh loading** — complex triangle-mesh scenes (e.g., the Utah Teapot)

---

## Architecture Overview

The design follows classic object-oriented principles. The diagram below shows all major components and how they connect.

```
┌─────────────────────────────────────────────────────────┐
│                        renderer                         │
│  Camera  ──►  RayTracerBase  ──►  SimpleRayTracer       │
│    │               │                      │             │
│    │          ImageWriter            Scene (via field)  │
│    │          PixelManager                              │
│    │          Blackboard (AA/ASS)                       │
└────┼────────────────────────────────────────────────────┘
     │ constructs Ray objects
     ▼
┌─────────────────────────────────────────────────────────┐
│                       primitives                        │
│  Point   Vector   Ray   Color   Double3   Material      │
└────────────────────────────────────────────────────────┘
     │ rays are tested against
     ▼
┌─────────────────────────────────────────────────────────┐
│               geometries / api                          │
│  Intersectable (abstract)                               │
│      └─► Geometry (abstract) — adds getNormal(), emission│
└────────────────────────────────────────────────────────┘
     │ implemented by
     ▼
┌─────────────────────────────────────────────────────────┐
│               geometries / impl                         │
│  Geometries  Plane  Polygon  Triangle                   │
│  RadialGeometry  Sphere  Tube  Cylinder                 │
└────────────────────────────────────────────────────────┘
     │ scene uses
     ▼
┌─────────────────────────────────────────────────────────┐
│                       lighting                          │
│  Light (abstract)                                       │
│  AmbientLight  PointLight  DirectionalLight  SpotLight  │
│  (LightSource interface)                                │
└────────────────────────────────────────────────────────┘
     │ all assembled in
     ▼
┌─────────────────────────────────────────────────────────┐
│                        scene                            │
│  Scene — holds geometries, lights, background, ambient  │
│  SceneParser  XmlSceneParser  JsonSceneParser           │
└────────────────────────────────────────────────────────┘
```

---

## Package Structure

```
ISE5789_4990_0199/
├── src/
│   ├── primitives/
│   │   ├── Double3.java          — immutable triple of doubles (provided)
│   │   ├── Util.java             — floating-point helpers (provided)
│   │   ├── Point.java            — 3D point
│   │   ├── Vector.java           — 3D direction vector (always non-zero)
│   │   ├── Ray.java              — origin + normalized direction; getPoint(t)
│   │   ├── Color.java            — RGB color with arithmetic helpers
│   │   └── Material.java         — Phong material coefficients (kA, kD, kS, kT, kR)
│   ├── geometries/
│   │   ├── api/
│   │   │   ├── Intersectable.java — abstract; declares calcIntersections(Ray)
│   │   │   └── Geometry.java      — abstract; adds getNormal(), emission, material
│   │   └── impl/
│   │       ├── Geometries.java    — composite; aggregates many Intersectable objects
│   │       ├── Plane.java
│   │       ├── Polygon.java       — provided; general convex polygon
│   │       ├── Triangle.java      — extends Polygon (3 vertices)
│   │       ├── RadialGeometry.java — abstract; holds shared radius field
│   │       ├── Sphere.java
│   │       ├── Tube.java
│   │       └── Cylinder.java
│   ├── lighting/
│   │   ├── Light.java            — abstract base; holds intensity Color
│   │   ├── LightSource.java      — interface: getL(), getIntensity(), getDistance()
│   │   ├── AmbientLight.java     — uniform background light
│   │   ├── DirectionalLight.java — parallel rays from infinity
│   │   ├── PointLight.java       — omni-directional light with attenuation
│   │   └── SpotLight.java        — cone-shaped light (extends PointLight)
│   ├── scene/
│   │   ├── Scene.java            — holds all scene data
│   │   ├── SceneParser.java      — abstract parser base
│   │   ├── XmlSceneParser.java   — loads scenes from XML files
│   │   ├── JsonSceneParser.java  — loads scenes from JSON files
│   │   └── CrownJsonParser.java  — specialized parser for the crown JSON scene
│   └── renderer/
│       ├── Camera.java           — the main rendering engine + Builder pattern
│       ├── RayTracerBase.java    — abstract; declares traceRay(Ray)
│       ├── RayTracerType.java    — enum for selecting the ray tracer type
│       ├── SimpleRayTracer.java  — full Phong + shadows + reflections/refractions
│       ├── Blackboard.java       — generates sample points for AA (Grid/Random/Jittered)
│       ├── SamplingPattern.java  — enum: GRID, RANDOM, JITTERED
│       ├── SamplingShape.java    — enum: SQUARE, CIRCLE
│       ├── PixelManager.java     — thread-safe pixel queue for raw-thread rendering
│       └── ImageWriter.java      — writes rendered colors to a PNG file
└── unittests/
    ├── primitives/               — PointTests, VectorTests, RayTests
    ├── geometries/               — PlaneTests, SphereTests, TriangleTests, …
    ├── lighting/                 — shadow, multi-light, Phong tests
    └── renderer/                 — CameraTests, AdaptiveSuperSamplingTests, TeapotTest
```

---

## Package Details

### 📦 `primitives` pkg

The foundation of everything. All classes here are **immutable** — every operation returns a new object.

| Class | Purpose |
|---|---|
| `Double3` | Immutable triple `(d1, d2, d3)`. Provided — do not modify. |
| `Util` | `isZero()`, `alignZero()` for safe floating-point comparisons. Provided. |
| `Point` | A position in 3D space. Supports `add(Vector)`, `subtract(Point)→Vector`, `distance()`. |
| `Vector` | A direction in 3D space (never zero). Supports `add`, `scale`, `dot`, `cross`, `normalize`, `length`. |
| `Ray` | An origin `Point` plus a **normalized** direction `Vector`. `getPoint(t)` returns the point at parameter `t` along the ray. |
| `Color` | An RGB color (values may exceed 255 before clamping). Supports `add`, `scale`, `reduce`. |
| `Material` | Holds `kA`, `kD`, `kS`, `nShininess`, `kT` (transparency), and `kR` (reflection) as `Double3` values. Fluent setters. |

> **Key rule:** The `Vector` constructor throws `IllegalArgumentException` for a zero vector. This is checked once using `Double3.equals(Double3.ZERO)`.

---

### 📦 `geometries/api`

The abstraction layer. High-level code depends only on these two classes.

#### `Intersectable` (abstract)
- The single required override is `calcIntersectionsHelper(Ray ray, double maxDistance)`.
- The public template methods `calcIntersections(Ray)` and `calcIntersections(Ray, double)` delegate to it.
- The inner class `Intersection` holds the hit `Geometry`, the hit `Point`, and cached fields filled in by the ray tracer (`normal`, `v`, `vNormal`, `l`, `lNormal`, `light`). This avoids recomputing the same values multiple times per pixel.

#### `Geometry` (abstract, extends `Intersectable`)
- Adds `_emission` (a `Color`) and `_material` (a `Material`).
- Declares the abstract method `getNormal(Point)` that each concrete shape must implement.
- Provides fluent setters `setEmission()` and `setMaterial()` so shapes can be configured in a single chain.

---

### 📦 `geometries/impl`

All the concrete shapes.

| Class | Description |
|---|---|
| `Geometries` | Holds a `List<Intersectable>`. Its `calcIntersectionsHelper` delegates to each child and merges all results. This is the composite root added to every `Scene`. |
| `Plane` | Defined by a point and a normal vector (normalized on construction). `getNormal` simply returns the stored normal. |
| `Triangle` | Extends `Polygon` (3-vertex case). Inherits the `getNormal` and intersection logic from `Polygon`. |
| `Polygon` | General convex polygon. Provided — not modified. |
| `RadialGeometry` | Abstract base for shapes with a radius. |
| `Sphere` | Center + radius. Intersection solves a quadratic equation and returns 0, 1, or 2 points. `getNormal` is the outward unit vector from the center to the hit point. |
| `Tube` | Infinite cylinder defined by an axis `Ray` and a radius. |
| `Cylinder` | Finite tube with a `height` field. Overrides `getNormal` to handle flat end caps as well as the curved side. |

---

### 📦 `lighting`

All light types share the `Light` abstract class (stores the base intensity `Color`). External lights also implement the `LightSource` interface.

| Class | Type | Notes |
|---|---|---|
| `AmbientLight` | Scene-wide | Applied uniformly to every surface via `kA`. |
| `DirectionalLight` | Implements `LightSource` | Parallel rays, infinite distance. |
| `PointLight` | Implements `LightSource` | Falls off with distance: `kC + kL·d + kQ·d²` attenuation. |
| `SpotLight` | Extends `PointLight` | Narrows `PointLight` into a cone using a `narrowBeam` exponent. |

---

### 📦 `scene`

`Scene` is a plain data structure — it holds:
- `String name`
- `Color background`
- `AmbientLight ambientLight`
- `Geometries geometries` — the root of the shape hierarchy
- `List<LightSource> lights`

**Scene Parsers** (`XmlSceneParser`, `JsonSceneParser`, `CrownJsonParser`) read scene descriptions from files and build a `Scene` object programmatically. This allows complex scenes to be defined in data files rather than Java code.

---

### 📦 `renderer`

The rendering engine. The most complex package.

#### `Camera` — the main engine

`Camera` uses the **Builder pattern**: call `Camera.getBuilder()`, configure it with fluent setters, then call `build()` to get the final immutable camera.

Key Builder settings:

| Method | Description |
|---|---|
| `setLocation(Point)` | Camera position in world space |
| `setDirection(Point target)` | Look-at target point |
| `setDirection(Vector to, Vector up)` | Explicit forward and up vectors |
| `setRotation(double deg)` | Roll (rotation around the forward axis) |
| `setVpSize(w, h)` | Physical view-plane dimensions |
| `setVpDistance(d)` | Distance from camera to view plane |
| `setResolution(nX, nY)` | Output image pixel dimensions |
| `setRayTracer(scene, type)` | Which ray tracer to use |
| `setMultithreading(n)` | Threading mode (see below) |
| `setAntiAliasing(n)` | Rays per pixel for regular AA |
| `setAdaptiveSuperSampling(depth)` | Depth for ASS recursive sampling |
| `setSamplingPattern(p)` | GRID / RANDOM / JITTERED |
| `setSamplingShape(s)` | SQUARE / CIRCLE |

The public `renderImage()` method dispatches to one of three private helpers based on the threading mode:

```
threadsCount == 0   →  renderImageNoThreads()   (single-threaded loop)
threadsCount == -1  →  renderImageStream()       (Java parallel stream)
threadsCount >= 1   →  renderImageRawThreads()   (raw Thread objects + PixelManager)
```

#### `SimpleRayTracer` — Phong shading with global effects

For each ray:
1. Find the closest intersection using `calcIntersections`.
2. Compute local effects: emission + ambient + Σ(diffuse + specular) per light.
3. Shoot a shadow ray toward each light; multiply its contribution by the transparency `kT` product of any transparent blockers between the hit point and the light.
4. Recursively compute **reflection** (using the mirror ray `r = v - 2(v·n)n`) and **refraction** (the transmitted ray continues in the same direction, offset by the normal).
5. The recursion stops at depth 5 or when the accumulated attenuation coefficient falls below the threshold `0.001`.

#### `Blackboard` — the sampling engine

Used by the camera for regular AA. Given a pixel center and its dimensions, it generates a list of 3D sample points spread across the pixel area using one of three patterns:

- **GRID** — regular n×n grid (cached for reuse, fast)
- **RANDOM** — uniformly random positions (re-generated each call)
- **JITTERED** — grid + random offset within each cell (best quality without pure randomness)

Supports both **SQUARE** and **CIRCLE** sampling areas.

#### `PixelManager` — thread-safe pixel queue

In raw-thread mode, `PixelManager` acts as a work queue. Each worker thread calls `nextPixel()` to get the next pixel to render, and calls `pixelDone()` when finished. Both methods are `synchronized` to be safe across threads. It also optionally prints progress percentages to the console.

---

## Rendering Pipeline

The full path from a scene description to a saved PNG:

```
1.  Build Scene           — add geometries, lights, background
2.  Build Camera          — set position, direction, resolution, ray tracer
3.  Camera.renderImage()  — for every pixel:
    a.  castRay(x, y)     — compute sample point(s) in the pixel
    b.  traceRay(ray)     — find closest intersection
    c.  calcColor(...)    — Phong + shadow + reflection + refraction
    d.  writePixel(...)   — store result in ImageWriter buffer
4.  Camera.writeToImage() — flush buffer to PNG file
```

---

## Anti-Aliasing & Adaptive Super-Sampling

### Regular AA (Multi-point Super-Sampling)

When `setAntiAliasing(n)` is set to more than 1, the camera shoots `n` rays through each pixel instead of one. The `Blackboard` spreads those rays across the pixel area and the resulting colors are averaged.

```
Pixel (x, y)
 ┌────────────┐
 │ · · · · · │   ← sample points (e.g. 3×3 = 9)
 │ · · · · · │
 │ · · · · · │   Each dot → one ray → one color
 └────────────┘       ↓
                  Average of all colors = final pixel color
```

### Adaptive Super-Sampling (ASS)

When `setAdaptiveSuperSampling(depth)` is set to a depth ≥ 1, the camera uses a smarter recursive algorithm instead:

1. Shoot rays through the **4 corners** of the pixel.
2. If all 4 corner colors are similar (within `ASS_COLOR_THRESHOLD = 10.0` per channel) → **stop** and return their average. This is the fast path for flat, uniform areas.
3. If colors differ → split the pixel into **4 quadrants** by computing the 5 midpoints. Trace those 5 new points and recurse into each quadrant.
4. Repeat until `depth` reaches 0.

Corner colors are passed into recursive calls so **no point is ever traced more than once**.

```
Depth 3 ≈ quality of a 5×5 grid, but with far fewer rays in flat areas
Depth 4 ≈ quality of a 9×9 grid
```

---

## Multi-Threading

Three modes, selected with `setMultithreading(n)`:

| Value | Mode | When to Use |
|---|---|---|
| `0` | Single-threaded | Debugging, simple scenes |
| `-1` | Java parallel stream (Fork-Join) | Best for most renders — JVM manages threads automatically |
| `-2` | Raw threads, auto-count | Uses all logical cores minus 2 spare for JVM/OS |
| `≥ 1` | Raw threads, exact count | Full manual control |

---

## Material System & Phong Model

Each `Geometry` holds a `Material` with these coefficients:

| Field | Meaning | Default |
|---|---|---|
| `kA` | Ambient — how much of the scene's ambient light the surface reflects | `(1,1,1)` |
| `kD` | Diffuse — how much light scatters evenly in all directions | `(0,0,0)` |
| `kS` | Specular — how sharp the mirror-like highlight is | `(0,0,0)` |
| `nShininess` | How focused the specular highlight is (higher = tighter spot) | `0` |
| `kT` | Transparency — how much light passes through (0 = opaque, 1 = glass) | `(0,0,0)` |
| `kR` | Reflectivity — how much the surface acts as a mirror (0 = matte, 1 = perfect mirror) | `(0,0,0)` |

The full color at a point is:

```
color = emission
      + ambient × kA
      + Σ per light: ( diffuse × kD × |l·n|  +  specular × kS × (r·v)^nShininess ) × ktr
      + reflection color × kR  (recursive)
      + refraction color × kT  (recursive)
```

where `ktr` is the product of `kT` values of all transparent objects between the hit point and the light source.

---

## Scene Parsing (XML & JSON)

The `scene` package includes ready-made parsers so scenes can be defined in data files:

- **`XmlSceneParser`** — reads an XML file and builds a `Scene` with colors, geometries, ambient light, and a background.
- **`JsonSceneParser`** — same for JSON format, including support for `Sphere`, `Triangle`, and full lighting.
- **`CrownJsonParser`** — a specialized parser for the complex crown scene defined in JSON.

This decouples scene content from Java code and makes it easy to tweak a scene without recompiling.

---

## Testing Strategy

All tests follow strict **TDD**:

1. **Design** — define class and method signatures first.
2. **Write tests** — using **Equivalence Partitions (EP)** and **Boundary Value Analysis (BVA)** before any implementation.
3. **Implement** — write the production code only after tests exist.

Every test method uses the **AAA pattern** (Arrange → Act → Assert) and includes labeled cases (`TC01`, `TC02`, …) grouped under `// ============ Equivalence Partitions Tests ==============` and `// =============== Boundary Values Tests ==================` headers.

The test source root is `unittests/`, which mirrors the `src/` package structure so no imports are needed for package-private access.

---

## Design Principles

| Principle | How It Is Applied |
|---|---|
| **Immutability** | All `primitives` objects are immutable; every operation returns a new object |
| **DRY** | `length()` calls `lengthSquared()`, `distance()` calls `distanceSquared()`, etc. |
| **DIP** | Fields and return types use `List<Intersectable>`, not concrete collections |
| **Builder pattern** | `Camera` is constructed through a fluent `Builder` to handle many optional settings cleanly |
| **Template Method** | `calcIntersections()` in `Intersectable` delegates to `calcIntersectionsHelper()` in subclasses |
| **Composite pattern** | `Geometries` aggregates any number of `Intersectable` objects recursively |
| **No zero vectors** | `Vector` constructor throws immediately if the input is `Double3.ZERO` |
| **Safe floats** | All `double` comparisons use `Util.isZero()` or `Util.alignZero()` — never `== 0` |

---

## Performance Results — Grand Hall Scene

The table below shows measured render times for the **Grand Hall** scene across different rendering configurations.

> **Scene:** Grand Hall — a large architectural interior with multiple reflective and transparent surfaces, many lights, and high geometric complexity.

![Grand Hall — ASS ON, Threads ON](images/GrandHall_ASS_ON__Threads_ON.png)

*Grand Hall rendered with Adaptive Super-Sampling and multi-threading enabled.*

---

| Configuration | Anti-Aliasing | Render Time |
|:---|:---:|---:|
| No improvements, no AA | Off | **15:54 min** |
| Regular AA — 3×3 (9 rays/pixel) | On (9 rays) | **24:00 min** |
| Raw Threads (code `-2`), no AA | Off | **7:65 min** |
| Raw Threads (code `-2`) + AA | On | **5:54 min** |
| Parallel Stream (code `-1`), no AA | Off | **4:24 min** |
| Parallel Stream (code `-1`) + ASS | On (Adaptive) | **2:21 min** |

### Key Takeaways

- **Multi-threading alone** cuts the baseline time by more than half (15:54 → 7:65 with raw threads).
- **Parallel streams** (`-1`) are faster than raw threads (`-2`) on most modern hardware because the JVM's Fork-Join pool automatically tunes itself to the available cores.
- **Adaptive Super-Sampling** is highly efficient: combined with parallel streams it reduces the AA render time to **2:21 min** — faster than the original single-ray, single-threaded baseline — while producing better image quality than a fixed 3×3 grid.

---

## Teapot Scene — OBJ Mesh Rendering

The **Teapot** test demonstrates the ray tracer's ability to handle complex triangle-mesh geometry loaded from an OBJ file (the classic Utah Teapot). The scene uses full Phong shading, reflections, and Adaptive Super-Sampling.

![Teapot rendered with ASS and multi-threading](images/teapot1.png)

*Utah Teapot — rendered with Adaptive Super-Sampling and parallel stream threading.*

---

| Configuration | Render Time |
|:---|---:|
| Parallel Stream (`-1`) + ASS enabled | **~13 seconds** |
| Raw Threads (`-2`), no stream | **~1:23 min** |

The dramatic speed improvement (from ~1:23 min to ~13 seconds) shows the real-world impact of Java parallel streams combined with Adaptive Super-Sampling on a mesh scene with many small triangles. The ASS algorithm skips subdividing uniform regions (large flat surfaces on the teapot body), spending rays only on the sharp silhouette edges and specular highlights.

---

## Bonuses Completed

The following bonuses were implemented and are present in this project.

---

### ✅ Bonus 1 — Ray–Polygon Intersection Tests + Implementation (1 pt)

**What was done:** Full ray–polygon intersection was implemented in `Polygon` and tested in `PolygonTests` following the same EP/BVA methodology as the Triangle tests.

**Tests** (`unittests/geometries/impl/PolygonTests.java` → `testFindIntersections`):

| Case | Label | Description |
|---|---|---|
| EP | EP01 | Ray hits strictly inside the polygon → 1 point |
| EP | EP02 | Ray hits outside, against an edge → null |
| EP | EP03 | Ray hits outside, against a vertex → null |
| BVA | BVA01 | Ray hits exactly on an edge → null |
| BVA | BVA02 | Ray hits exactly on a vertex → null |
| BVA | BVA03 | Ray hits edge-line continuation outside the polygon → null |
| BVA | BVA04 | Ray parallel to the plane, not in it → null |
| BVA | BVA05 | Ray contained in the plane → null |
| BVA | BVA06 | Ray orthogonal, starting below the plane → 1 point |
| BVA | BVA07 | Ray orthogonal, starting exactly on the plane (t = 0) → null |
| BVA | BVA08 | Ray orthogonal, starting above the plane → null |
| BVA | BVA09 | Non-parallel non-orthogonal ray starting on the plane → null |

**Key source files:**
- Implementation: [Polygon.java](src/geometries/impl/Polygon.java) — inherits `calcIntersectionsHelper` used by all subclasses
- Tests: [PolygonTests.java](unittests/geometries/impl/PolygonTests.java)

---

### ✅ Bonus — Scene Loading from XML and JSON (up to 2 pts)

**What was done:** A full scene-parser subsystem was built in the `scene` package. It cleanly separates parsing from rendering — no parsing logic appears inside tests, `Camera`, or `RayTracerBase`.

**Parsers implemented:**
- `XmlSceneParser` — reads an XML file and builds a `Scene` with background color, ambient light, and geometry (spheres, triangles).
- `JsonSceneParser` — reads a JSON file and builds a full `Scene` including lights (`PointLight`, `SpotLight`, `DirectionalLight`), materials (with `kT`, `kR`, `emission`), and all geometry types.
- `CrownJsonParser` — specialized parser for the complex crown scene defined in JSON.

**Architecture:**
- `SceneParser` (abstract base) enforces the `parse(String name)` contract.
- All parsers use dedicated classes — no inline parsing logic in tests or renderers.
- SRP, OCP, and DRY are respected: adding a new geometry type requires touching only the parser class.

**Backward compatibility:** JSON files from earlier stages (Stage 5/6/7) are still handled correctly. Stage 8 adds `emission` and `material` (with Phong coefficients) to geometry definitions.

**Tests using the parsers:**
- `RenderTests.testBasicRenderXml()` — renders `basicRenderTestTwoColors.xml` via `XmlSceneParser`
- `RenderTests.testBasicRenderJson()` — renders `basicRenderTestTwoColors.json` via `JsonSceneParser`
- `Stage8JsonTests.testRefractionShadowJson()` — renders `refractionShadow.json` (Stage 6 scene)
- `Stage8JsonTests.testReflectionTwoSpheresMirroredJson()` — renders `reflectionTwoSpheresMirrored.json` (Stage 6 scene)
- `Stage8JsonTests.testCrownJson()` — renders `crown.json` via the specialized `CrownJsonParser`

**Key source files:**
- [SceneParser.java](src/scene/SceneParser.java) — abstract base
- [XmlSceneParser.java](src/scene/XmlSceneParser.java)
- [JsonSceneParser.java](src/scene/JsonSceneParser.java)
- [CrownJsonParser.java](src/scene/CrownJsonParser.java)
- [RenderTests.java](unittests/renderer/RenderTests.java) — `renderSceneXML()` / `renderSceneJSON()` helper methods + tests
- [Stage8JsonTests.java](unittests/renderer/Stage8JsonTests.java) — Stage 8 JSON scene tests

---

### ✅ Bonus 1 (Stage 8) — Impressive Complex Scene with 10+ Objects (1 pt)

**What was done:** Two independent showcase scenes were built, each containing well over 10 objects of every geometry type, demonstrating all renderer features: Phong shading, shadows, reflections, refractions, emission, and multiple light sources.

#### Grand Hall Scene (`testGrandHallScene` in `FinalTestStage8.java`)

A large architectural interior with:
- Checkered marble floor (many `Polygon` tiles)
- Back wall and side walls (reflective `Polygon` mirror)
- Ceiling (`Polygon`)
- 4 stone pillars, each with shaft + capital + base plinth (multiple `Polygon` boxes via `addBox`)
- Stepped pedestal (3 `Polygon` boxes)
- Glass sphere with glowing `Sphere` core (2 `Sphere` objects)
- Ruby, ice, sapphire, emerald, amethyst `Sphere` objects
- Gold `Pyramid` objects (4 `Triangle` + 1 `Polygon` each)
- Emerald `Polygon` box and sapphire `Polygon` box
- Gold decorative `Polygon` boxes on pedestal corners
- Metallic silver upright `Cylinder`
- Slanted turquoise `Cylinder`
- 6 light sources (3× `SpotLight`, 1× `PointLight` core, 1× `PointLight` fill, 1× `DirectionalLight`)

![Grand Hall Scene](images/GrandHall_Scene_GroundedSpheres.png)

#### Art Gallery Showcase Scene (`testArtGalleryShowcase` in `ShowcaseSceneTests.java`)

A gallery exhibit on a table:
- Reflective floor `Plane`
- Table top `Polygon` with 4 `Cylinder` legs
- Glass `Sphere` centerpiece
- Chrome mirror `Sphere`
- Glowing ruby `Sphere`
- Teal pyramid (3 `Triangle` faces)
- 3 light sources (`SpotLight`, `PointLight`, `DirectionalLight`)

![Art Gallery Showcase](images/ArtGalleryShowcase_ComplexScene.png)

**Key source files:**
- [FinalTestStage8.java](unittests/renderer/FinalTestStage8.java) — Grand Hall scene
- [ShowcaseSceneTests.java](unittests/renderer/ShowcaseSceneTests.java) — Art Gallery scene

---

### ✅ Bonus — Jittered Super-Sampling (1 pt)

**What was done:** The `Blackboard` class implements three sampling patterns selectable via `SamplingPattern`:

| Pattern | Description |
|---|---|
| `GRID` | Regular n×n grid — fast, deterministic, cached per configuration |
| `RANDOM` | Uniform random positions — simple but may cluster |
| `JITTERED` | Grid + random offset within each cell — best quality/speed trade-off |

The Jittered pattern starts from a regular n×n grid and adds a small random shift inside each cell. This avoids the artificial regularity of a pure grid while preserving uniform coverage — producing better visual quality than pure random sampling with the same number of rays.

The `Camera` exposes this through:
```java
camera.builder()
    .setAntiAliasing(9)                      // 9 rays per pixel
    .setSamplingPattern(SamplingPattern.JITTERED)  // use jittered grid
    .setSamplingShape(SamplingShape.SQUARE)        // or CIRCLE
```

GRID offsets are computed once and cached. RANDOM and JITTERED offsets are regenerated per pixel because they have a random component.

**Key source files:**
- [Blackboard.java](src/renderer/Blackboard.java) — `buildJitteredOffsets()` method
- [SamplingPattern.java](src/renderer/SamplingPattern.java) — `GRID`, `RANDOM`, `JITTERED` enum
- [SamplingShape.java](src/renderer/SamplingShape.java) — `SQUARE`, `CIRCLE` enum
- [Camera.java](src/renderer/Camera.java) — `setSamplingPattern()` / `setSamplingShape()` in `Builder`
