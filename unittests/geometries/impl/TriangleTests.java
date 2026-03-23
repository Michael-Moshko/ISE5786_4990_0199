package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for class {@link Triangle}.
 * <p>
 * The tests verify {@link Triangle#getNormal(Point)}, which is inherited
 * from {@link Polygon}.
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
                     "Normal must be perpendicular to edge p1->p2");
        assertEquals(0.0, normal.dotProduct(p3.subtract(p1)), DELTA,
                     "Normal must be perpendicular to edge p1->p3");
        assertEquals(0.0, normal.dotProduct(p3.subtract(p2)), DELTA,
                     "Normal must be perpendicular to edge p2->p3");
    }
}
