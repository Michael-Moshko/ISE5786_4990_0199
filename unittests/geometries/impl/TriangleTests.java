package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Triangle}.
 * <p>
 * The tests verify {@link Triangle#getNormal(Point)}, which is inherited
 * from {@link Polygon}, and {@link Triangle#findIntersections(Ray)}.
 * Tests follow the methodology of Equivalence Partitions (EP) and
 * Boundary Values (BVA).
 * </p>
 *
 * @author Michael
 */
class TriangleTests {

    /** Default constructor to satisfy JavaDoc generator. */
    TriangleTests() { /* to satisfy JavaDoc generator */ }

    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for {@link Triangle#getNormal(Point)}.
     * Verifies that the normal is a unit vector orthogonal to all triangle edges.
     */
    @Test
    void testGetNormal() {
        // Triangle in the XY-plane: vertices (0,0,0), (3,0,0), (0,4,0).
        // Uses 3-4-5 Pythagorean triple for easy hand-verification.
        Point p1 = new Point(0, 0, 0);
        Point p2 = new Point(3, 0, 0);
        Point p3 = new Point(0, 4, 0);
        Triangle triangle = new Triangle(p1, p2, p3);

        // ============ Equivalence Partitions Tests ==============

        // EP01: A point in the interior of the triangle — normal is unit length and
        //       perpendicular to all three edges
        Point interior = new Point(1, 1, 0);
        Vector normal = triangle.getNormal(interior);

        assertEquals(1.0, normal.length(), DELTA,
                     "Triangle normal must be a unit vector");
        assertEquals(0.0, normal.dotProduct(p2.subtract(p1)), DELTA,
                     "Normal must be perpendicular to the edge from corner 1 to corner 2");
        assertEquals(0.0, normal.dotProduct(p3.subtract(p1)), DELTA,
                     "Normal must be perpendicular to the edge from corner 1 to corner 3");
        assertEquals(0.0, normal.dotProduct(p3.subtract(p2)), DELTA,
                     "Normal must be perpendicular to the edge from corner 2 to corner 3");
    }

    /**
     * Test method for {@link Triangle#findIntersections(Ray)}.
     * Covers the triangle-specific EP and BVA cases from §24.3 of AGENTS.md.
     * <p>
     * The triangle lies in the z = 0 plane with vertices
     * (0,0,0), (4,0,0) and (0,4,0). All rays approach from below (z = -1)
     * pointing in the +z direction so that the plane intersection is guaranteed
     * for triangle-specific cases.
     * </p>
     */
    @Test
    void testFindIntersections() {
        // Triangle in z = 0: vertices A(0,0,0), B(4,0,0), C(0,4,0)
        Triangle triangle = new Triangle(
                new Point(0, 0, 0),
                new Point(4, 0, 0),
                new Point(0, 4, 0));

        // Ray direction from below, pointing up along Z
        Vector up = new Vector(0, 0, 1);

        // ============ Equivalence Partitions Tests ==============

        // EP01: Intersection point is strictly inside the triangle
        List<Point> result = triangle.findIntersections(
                new Ray(new Point(1, 1, -1), up));
        assertNotNull(result, "EP01: Ray hitting interior of triangle must return a non-null list");
        assertEquals(1, result.size(),
                "EP01: Ray hitting interior of triangle must return 1 point");

        // EP02: Intersection point is outside, against an edge (above the AB edge line)
        assertNull(
            triangle.findIntersections(new Ray(new Point(3, 3, -1), up)),
            "EP02: Ray hitting outside against edge must return null");

        // EP03: Intersection point is outside, against a vertex (in vertex angle extension)
        assertNull(
            triangle.findIntersections(new Ray(new Point(-1, -1, -1), up)),
            "EP03: Ray hitting outside against vertex must return null");

        // =============== Boundary Values Tests ==================

        // BVA01: Intersection point is exactly on an edge (midpoint of AB)
        assertNull(
            triangle.findIntersections(new Ray(new Point(2, 0, -1), up)),
            "BVA01: Ray hitting on an edge must return null");

        // BVA02: Intersection point is exactly at a vertex (vertex A)
        assertNull(
            triangle.findIntersections(new Ray(new Point(0, 0, -1), up)),
            "BVA02: Ray hitting on a vertex must return null");

        // BVA03: Intersection point on continuation of an edge (past vertex B on X-axis)
        assertNull(
            triangle.findIntersections(new Ray(new Point(5, 0, -1), up)),
            "BVA03: Ray hitting edge continuation outside triangle must return null");
    }
}
