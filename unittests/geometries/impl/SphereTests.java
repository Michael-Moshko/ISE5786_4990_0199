package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import geometries.impl.Sphere;
import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for class {@link Sphere}.
 * <p>
 * The tests verify {@link Sphere#getNormal(Point)}.
 * Tests follow the methodology of Equivalence Partitions (EP) and
 * Boundary Values (BVA).
 * </p>
 *
 * @author Michael
 */
class SphereTests {

    /** Default constructor to satisfy JavaDoc generator. */
    SphereTests() { /* to satisfy JavaDoc generator */ }

    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /**
     * Test method for {@link Sphere#getNormal(Point)}.
     * Verifies that the normal at any surface point is a unit vector pointing
     * radially outward from the center.
     */
    @Test
    void testGetNormal() {
        // Sphere centered at origin, radius 5.
        // Surface point (0,3,4) uses the 3-4-5 triple: distance from center = 5.
        Point center = new Point(0, 0, 0);
        Sphere sphere = new Sphere(center, 5);
        Point surfacePoint = new Point(0, 3, 4);

        // ============ Equivalence Partitions Tests ==============

        // EP01: A regular surface point not at any axis intersection
        Vector normal = sphere.getNormal(surfacePoint);

        // Normal must be a unit vector
        assertEquals(1.0, normal.length(), DELTA,
                     "Sphere normal must be a unit vector");

        // Normal must equal the normalized direction from center to surface point
        Vector expected = surfacePoint.subtract(center).normalize();
        assertEquals(expected, normal,
                     "Sphere normal must point radially outward from the center");
    }
}
