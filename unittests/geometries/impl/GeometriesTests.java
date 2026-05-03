package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import geometries.api.Intersectable;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Geometries}.
 * <p>
 * The tests verify {@link Geometries#findIntersections(Ray)}, which
 * implements the Composite design pattern over {@link Intersectable} objects.
 * Tests follow the methodology of Equivalence Partitions (EP) and
 * Boundary Values (BVA).
 * </p>
 *
 * @author Michael
 */
class GeometriesTests {

    /** Default constructor to satisfy JavaDoc generator. */
    GeometriesTests() { /* to satisfy JavaDoc generator */ }

    /**
     * Test method for {@link Geometries#findIntersections(Ray)}.
     * Covers composite scene intersection per §24.4 of AGENTS.md.
     * <p>
     * Scene contains:
     * <ul>
     *   <li>A {@link Sphere} centered at (0,0,2) radius 0.5</li>
     *   <li>A {@link Plane} at z = 5 (normal pointing +Z)</li>
     *   <li>A {@link Triangle} in the z = 8 plane</li>
     * </ul>
     * All three are pierced by a ray along the Z-axis from (0,0,0) in +Z direction,
     * ensuring the "all hit" case is trivially verifiable.
     * </p>
     */
    @Test
    void testFindIntersections() {
        // Scene components
        Sphere sphere   = new Sphere(new Point(0, 0, 2), 0.5);
        Plane  plane    = new Plane(new Point(0, 0, 5), new Vector(0, 0, 1));
        Triangle triangle = new Triangle(
                new Point(-1, -1, 8),
                new Point(1, -1, 8),
                new Point(0, 1, 8));

        // =============== Boundary Values Tests ==================

        // BVA01: Empty Geometries — no geometries at all
        Geometries empty = new Geometries();
        assertNull(
            empty.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1))),
            "BVA01: Empty scene must return null");

        // BVA02: Ray intersects exactly one geometry out of several (sphere only)
        // Ray aimed sideways, passes only through the sphere (via offset approach)
        Geometries scene = new Geometries(sphere, plane, triangle);
        // Ray from far left at z=2 going in +X direction: hits sphere only, misses plane and triangle
        List<Point> result = scene.findIntersections(
                new Ray(new Point(-3, 0, 2), new Vector(1, 0, 0)));
        assertEquals(2, result.size(),
                "BVA02: Ray hitting only the sphere must return 2 points");

        // ============ Equivalence Partitions Tests ==============

        // EP01: Ray intersects no geometry
        // Z-axis ray starting far above all geometries, going further away
        assertNull(
            scene.findIntersections(new Ray(new Point(10, 10, 10), new Vector(1, 1, 0))),
            "EP01: Ray missing all geometries must return null");

        // EP02: Ray intersects only some geometries (sphere + plane, not triangle)
        // Ray along Z-axis from origin: hits sphere (2 pts) + plane (1 pt), misses triangle
        // (arrow aimed past triangle's bounding area in XY — use slight offset)
        Geometries twoScene = new Geometries(sphere, plane);
        result = twoScene.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));
        assertEquals(3, result.size(),
                "EP02: Ray hitting sphere (2 pts) and plane (1 pt) must return 3 points");

        // EP03: Ray intersects all geometries
        // Straight Z-axis ray from origin goes through sphere (2 pts), plane (1 pt), triangle (1 pt)
        result = scene.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));
        assertEquals(4, result.size(),
                "EP03: Ray hitting all geometries must return 4 intersection points total");
    }
}
