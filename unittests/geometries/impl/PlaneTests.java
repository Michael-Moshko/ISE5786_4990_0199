package geometries.impl;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for class {@link Plane}.
 * The tests verify:
 * <ul>
 * <li>{@link Plane#Plane(Point, Vector)} constructor</li>
 * <li>{@link Plane#Plane(Point, Point, Point)} constructor</li>
 * <li>{@link Plane#getNormal(Point)}</li>
 * </ul>
 * Tests follow the methodology of
 * Equivalence Partitions (EP) and Boundary Values (BVA).
 */
class PlaneTests {
    /**
     * Default constructor to satisfy JavaDoc generator
     */
    PlaneTests() { /* to satisfy JavaDoc generator */ }

    /**
     * Delta value for accuracy when comparing double values.
     */
    private static final double DELTA = 1e-6;

    /**
     * Origin point — used as the plane reference point.
     */
    private static final Point P_0 = new Point(0, 0, 0);
    /**
     * Point 3 units along the X axis.
     */
    private static final Point P_X3 = new Point(3, 0, 0);
    /**
     * Point 4 units along the Y axis.
     */
    private static final Point P_Y4 = new Point(0, 4, 0);
    /**
     * A point inside the XY plane that is not a reference point.
     */
    private static final Point P_IN = new Point(1, 1, 0);
    /**
     * An unnormalized normal pointing along the Z axis.
     */
    private static final Vector V_Z_UNNORM = new Vector(0, 0, 5);

    /**
     * Error message for wrong constructor behaviour.
     */
    private static final String ERROR_CTOR = "ERROR: wrong Plane constructor behaviour";
    /**
     * Error message for wrong getNormal result.
     */
    private static final String ERROR_NORMAL = "ERROR: wrong Plane.getNormal() result";

    /**
     * Test method for {@link Plane#Plane(Point, Vector)}.
     * Verifies that the stored normal is always a unit vector,
     * even when the supplied normal is not already normalized.
     */
    @Test
    void testConstructorPointVector() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Valid point + non-unit normal — stored normal must be normalized
        Plane plane = new Plane(P_0, V_Z_UNNORM);
        assertEquals(1d, plane.getNormal(P_0).length(), DELTA,
                ERROR_CTOR + ": normal must be unit length");
    }

    /**
     * Test method for {@link Plane#Plane(Point, Point, Point)}.
     * Verifies correct construction and that invalid inputs throw.
     */
    @Test
    void testConstructorThreePoints() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Three valid non-collinear, non-coincident points
        assertDoesNotThrow(() -> new Plane(P_0, P_X3, P_Y4),
                ERROR_CTOR + ": valid 3-point construction must not throw");
        Plane plane = new Plane(P_0, P_X3, P_Y4);
        Vector normal = plane.getNormal(P_0);
        assertEquals(1d, normal.length(), DELTA,
                ERROR_CTOR + ": normal must be unit length");
        assertEquals(0d, normal.dotProduct(P_X3.subtract(P_0)), DELTA,
                ERROR_CTOR + ": normal must be orthogonal to edge P0->PX3");
        assertEquals(0d, normal.dotProduct(P_Y4.subtract(P_0)), DELTA,
                ERROR_CTOR + ": normal must be orthogonal to edge P0->PY4");

        // =============== Boundary Values Tests ==================

        // TC11: First and second points coincide — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_0, P_Y4),
                ERROR_CTOR + ": coincident points 1&2 must throw");

        // TC12: First and third points coincide — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_X3, P_0),
                ERROR_CTOR + ": coincident points 1&3 must throw");

        // TC13: Second and third points coincide — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_X3, P_X3),
                ERROR_CTOR + ": coincident points 2&3 must throw");

        // TC14: All three points coincide — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_0, P_0),
                ERROR_CTOR + ": all three coincident points must throw");

        // TC15: Three collinear points — must throw (cross product is zero)
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(new Point(0, 0, 0), new Point(1, 0, 0), new Point(2, 0, 0)),
                ERROR_CTOR + ": collinear points must throw");
    }

    /**
     * Test method for {@link Plane#getNormal(Point)}.
     * Verifies that the normal is unit length regardless of which point on the plane is queried.
     */
    @Test
    void testGetNormal() {
        Plane plane = new Plane(P_0, V_Z_UNNORM);

        // ============ Equivalence Partitions Tests ==============

        // TC01: Normal at an arbitrary point in the plane (not the reference point)
        assertEquals(1d, plane.getNormal(P_IN).length(), DELTA,
                ERROR_NORMAL + ": normal at non-reference point must be unit length");

        // =============== Boundary Values Tests ==================

        // TC11: Normal at the reference point itself
        assertEquals(1d, plane.getNormal(P_0).length(), DELTA,
                ERROR_NORMAL + ": normal at reference point must be unit length");
    }
}
