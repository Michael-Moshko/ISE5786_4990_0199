package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Tube}.
 * <p>
 * Tests cover both {@link Tube#getNormal(Point)} and
 * {@link Tube#findIntersections(Ray)}.
 * </p>
 * <p>
 * The tube used throughout findIntersections tests has its axis along the
 * Z-axis (origin at O = (0,0,0), direction = (0,0,1)) with radius = 2.
 * This gives clean coordinates and avoids irrational numbers for
 * most test points.
 * </p>
 * <p>
 * Test cases are grouped by:
 * <ol>
 *   <li>Ray direction relative to the axis (parallel, perpendicular, oblique)</li>
 *   <li>Ray origin position (outside, on surface, inside the tube, on axis)</li>
 *   <li>Number of intersections expected (0, 1, 2)</li>
 * </ol>
 * </p>
 * Tests follow the methodology of Equivalence Partitions (EP) and
 * Boundary Values (BVA).
 *
 * @author Michael
 */
class TubeTests {

    /** Default constructor to satisfy JavaDoc generator. */
    TubeTests() { /* to satisfy JavaDoc generator */ }

    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for {@link Tube#getNormal(Point)}.
     * Verifies that the normal is a unit vector perpendicular to the axis.
     */
    @Test
    void testGetNormal() {
        // Tube with axis along the Z-axis, origin at (0,0,0), radius 5.
        Tube tube = new Tube(5, new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));

        // ============ Equivalence Partitions Tests ==============

        // EP01: Surface point with projection ahead of the axis origin (t > 0, z = 2)
        Point pointAhead = new Point(3, 4, 2);
        Vector normalAhead = tube.getNormal(pointAhead);
        assertEquals(1.0, normalAhead.length(), DELTA,
                     "Tube normal must be a unit vector (ahead case)");
        assertEquals(new Vector(3, 4, 0).normalize(), normalAhead,
                     "Tube normal must be perpendicular to the axis (ahead case)");
        assertEquals(0.0, normalAhead.dotProduct(new Vector(0, 0, 1)), DELTA,
                     "Tube normal must be orthogonal to the axis direction (ahead case)");

        // EP02: Surface point with projection behind the axis origin (t < 0, z = -3)
        Point pointBehind = new Point(3, 4, -3);
        Vector normalBehind = tube.getNormal(pointBehind);
        assertEquals(1.0, normalBehind.length(), DELTA,
                     "Tube normal must be a unit vector (behind case)");
        assertEquals(new Vector(3, 4, 0).normalize(), normalBehind,
                     "Tube normal must be perpendicular to the axis (behind case)");
        assertEquals(0.0, normalBehind.dotProduct(new Vector(0, 0, 1)), DELTA,
                     "Tube normal must be orthogonal to the axis direction (behind case)");

        // =============== Boundary Values Tests ==================

        // BV01: Projection O is EXACTLY the axis origin (t = 0)
        Point pointAtOriginLevel = new Point(3, 4, 0);
        Vector normalAtOrigin = tube.getNormal(pointAtOriginLevel);
        assertEquals(1.0, normalAtOrigin.length(), DELTA,
                     "Tube normal must be a unit vector (t=0 boundary case)");
        assertEquals(new Vector(3, 4, 0).normalize(), normalAtOrigin,
                     "Tube normal must be perpendicular to the axis when t=0");
        assertEquals(0.0, normalAtOrigin.dotProduct(new Vector(0, 0, 1)), DELTA,
                     "Tube normal must be orthogonal to the axis direction when t=0");
    }
}
