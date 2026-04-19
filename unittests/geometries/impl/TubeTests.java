package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Tube}.
 * <p>
 * The tests verify {@link Tube#getNormal(Point)}.
 * Tests follow the methodology of Equivalence Partitions (EP) and
 * Boundary Values (BVA).
 * </p>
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
     * <p>
     * Three cases are tested based on where the surface point sits
     * along the tube axis:
     * <ul>
     * <li>Point is above the axis origin (projection ahead)</li>
     * <li>Point is below the axis origin (projection behind)</li>
     * <li>Point is at exactly the same level as the axis origin (boundary case)</li>
     * </ul>
     */
    @Test
    void testGetNormal() {
        // Tube with axis along the Z-axis, origin at (0,0,0), radius 5.
        // Surface points use the 3-4-5 triple in XY cross-section:
        //   distance from the Z-axis to (3,4,z) = 5 for any z.
        Tube tube = new Tube(5, new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));

        // ============ Equivalence Partitions Tests ==============

        // EP01: Surface point that is above the axis origin (z = 2)
        Point pointAhead = new Point(3, 4, 2);
        Vector normalAhead = tube.getNormal(pointAhead);
        assertEquals(1.0, normalAhead.length(), DELTA,
                     "Tube normal must be a unit vector (ahead case)");
        assertEquals(new Vector(3, 4, 0).normalize(), normalAhead,
                     "Tube normal must be perpendicular to the axis (ahead case)");
        assertEquals(0.0, normalAhead.dotProduct(new Vector(0, 0, 1)), DELTA,
                     "Tube normal must be orthogonal to the axis direction (ahead case)");

        // EP02: Surface point that is below the axis origin (z = -3)
        Point pointBehind = new Point(3, 4, -3);
        Vector normalBehind = tube.getNormal(pointBehind);
        assertEquals(1.0, normalBehind.length(), DELTA,
                     "Tube normal must be a unit vector (behind case)");
        assertEquals(new Vector(3, 4, 0).normalize(), normalBehind,
                     "Tube normal must be perpendicular to the axis (behind case)");
        assertEquals(0.0, normalBehind.dotProduct(new Vector(0, 0, 1)), DELTA,
                     "Tube normal must be orthogonal to the axis direction (behind case)");

        // =============== Boundary Values Tests ==================

        // BV01: Surface point at exactly the same height as the axis origin (t = 0)
        //       The projection O equals the axis origin, so the code uses p0 directly.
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
