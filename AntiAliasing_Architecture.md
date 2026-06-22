# Anti-Aliasing and Adaptive Super-Sampling Architecture

This document explains how Anti-Aliasing (AA) and Adaptive Super-Sampling (ASS) are implemented in our ray tracer. You can use this guide to understand the code flow and to explain the architecture to your teacher.

## Overview

We have two main ways to improve image quality and smooth out jagged edges (anti-aliasing):
1. **Regular Anti-Aliasing (MP1 Super-Sampling)**: Shoots a fixed number of rays (like 9, 16, or 81) through every single pixel.
2. **Adaptive Super-Sampling (ASS)**: A smarter approach that shoots more rays only where the color changes (like edges of objects) and fewer rays in flat areas (like a solid background).

---

## 1. Regular Anti-Aliasing (Fixed Super-Sampling)

This approach uses a "Blackboard" to spread out multiple sample points inside a single pixel area.

### Key Classes & Methods Involved:

#### `Camera.java`
*   **`castRay(int xIndex, int yIndex)`**: 
    *   This is the starting point for rendering a pixel.
    *   If regular AA is on (and ASS is off), it asks the `Blackboard` to generate a list of sample points inside the pixel.
    *   It loops over all these sample points, shoots a ray through each one (`tracePoint`), adds up the colors, and finally averages them to get the final pixel color.

#### `Blackboard.java`
*   **`generatePoints(Point center, double sizeX, double sizeY, Vector axisX, Vector axisY)`**: 
    *   The main engine for generating sample points. It takes the center of the pixel and its size, and returns a list of points spread out across that pixel.
*   **`buildOffsets()`**: 
    *   Decides how to spread the points based on the selected pattern:
        *   **`buildGridOffsets()`**: Arranges points in a neat grid (e.g., 3x3).
        *   **`buildRandomOffsets()`**: Scatters points randomly inside the pixel.
        *   **`buildJitteredOffsets()`**: Starts with a grid, but moves each point a tiny random amount inside its grid cell.
*   **Filtering by Shape**: Inside the offset builders, it checks if the shape is a `CIRCLE`. If so, it throws away points that fall into the corners of the square pixel, giving a more natural rounded sampling area.

---

## 2. Adaptive Super-Sampling (ASS)

Adaptive Super-Sampling is designed to be much faster than regular AA while keeping the same quality. Instead of blindly shooting 81 rays into a completely black background, it uses recursion to only shoot extra rays where they are actually needed.

### How it works (The Concept):
1. Start with the 4 corners of a pixel.
2. Shoot rays through these 4 corners and get their colors.
3. Compare the colors. If they look almost exactly the same, we assume the whole area is that color. We average them and stop.
4. If the colors are different, we divide the area into 4 smaller squares (quadrants) by finding the midpoints.
5. We repeat this process for each of the 4 smaller squares, up to a maximum depth.

### Key Functions in `Camera.java` Involved:

*   **`castRay(int xIndex, int yIndex)`**:
    *   When `_adaptiveDepth > 0`, it enters the ASS path.
    *   It computes the 4 corners of the pixel using `cornerPoint()`.
    *   It traces these 4 corners to get their colors (`cTL`, `cTR`, `cBL`, `cBR`).
    *   It passes these corners and colors into the recursive `adaptiveSample()` function.

*   **`adaptiveSample(...)` (The Recursive Engine)**:
    *   *What it does:* This is the core of ASS. It takes 4 corners and their colors, and decides whether to stop or subdivide.
    *   *Base Cases (When to stop):*
        1.  If `depth == 0`: We reached the maximum allowed subdivisions. Return the average of the 4 corner colors.
        2.  If `colorsAreSimilar(...)` returns true: The corners are visually identical. No need to look closer. Return their average.
    *   *Subdivision (When to go deeper):*
        1.  It calculates 5 new points: the midpoints of the 4 edges (`midTop`, `midLeft`, `midRight`, `midBottom`) and the exact `center` point.
        2.  It traces these 5 new points to find their colors.
        3.  It makes 4 recursive calls to `adaptiveSample()` — one for each of the new smaller quadrants (top-left, top-right, bottom-left, bottom-right). Note that it passes the already-calculated colors so we *never* trace the same point twice.
        4.  It takes the 4 colors returned by the recursive calls and averages them for the final result.

*   **`colorsAreSimilar(Color... colors)`**:
    *   *What it does:* Checks if the colors are close enough to stop subdividing.
    *   *How it works:* It compares each color to the first one. If any color channel (Red, Green, or Blue) differs by more than `ASS_COLOR_THRESHOLD` (currently set to 10.0), it returns `false`, meaning the area has details and must be subdivided.

*   **`cornerPoint(Point center, double dx, double dy)` & `midPoint(Point a, Point b)`**:
    *   Geometry helpers. `cornerPoint` calculates the corners of a pixel on the view plane. `midPoint` finds the exact halfway point between two points in 3D space, which is used to split the squares.

*   **`tracePoint(Point samplePoint)`**:
    *   A helper that simply creates a ray from the camera to the given sample point and asks the ray tracer what color it hits.

## Summary for your Teacher

If your teacher asks you how the Anti-Aliasing works, you can say:
> "We implemented two systems. The first is a **Standard Super-Sampling** system driven by a `Blackboard` class, which can generate Grid, Jittered, or Random points inside a pixel. 
> 
> The second is an **Adaptive Super-Sampling (ASS)** algorithm inside the `Camera` class. ASS is a recursive algorithm that starts by checking the 4 corners of a region. If the colors at the corners are nearly identical (based on a color threshold), it stops and averages them, saving rendering time. If the colors are different, it splits the region into four smaller sub-regions, calculates the midpoints, and recursively checks each sub-region until it hits a maximum depth. This allows us to shoot many rays around complex edges, but very few rays in empty or flat areas."
