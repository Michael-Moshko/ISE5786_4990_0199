package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Plane}.
 * The tests verify:
 * <ul>
 * <li>{@link Plane#Plane(Point, Vector)} constructor</li>
 * <li>{@link Plane#Plane(Point, Point, Point)} constructor</li>
 * <li>{@link Plane#getNormal(Point)}</li>
 * <li>{@link Plane#findIntersections(Ray)}</li>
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
     * A normal vector that has not been scaled to length 1 yet, pointing along the Z axis.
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

        // TC01: Three valid points that are not on the same line and not the same point
        assertDoesNotThrow(() -> new Plane(P_0, P_X3, P_Y4),
                ERROR_CTOR + ": three good points must not throw");
        Plane plane = new Plane(P_0, P_X3, P_Y4);
        Vector normal = plane.getNormal(P_0);
        assertEquals(1d, normal.length(), DELTA,
                ERROR_CTOR + ": normal must be unit length");
        assertEquals(0d, normal.dotProduct(P_X3.subtract(P_0)), DELTA,
                ERROR_CTOR + ": normal must be perpendicular to the first edge");
        assertEquals(0d, normal.dotProduct(P_Y4.subtract(P_0)), DELTA,
                ERROR_CTOR + ": normal must be perpendicular to the second edge");

        // =============== Boundary Values Tests ==================

        // TC11: First and second points are the same — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_0, P_Y4),
                ERROR_CTOR + ": points 1 and 2 are the same, must throw");

        // TC12: First and third points are the same — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_X3, P_0),
                ERROR_CTOR + ": points 1 and 3 are the same, must throw");

        // TC13: Second and third points are the same — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_X3, P_X3),
                ERROR_CTOR + ": points 2 and 3 are the same, must throw");

        // TC14: All three points are the same — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(P_0, P_0, P_0),
                ERROR_CTOR + ": all three points are the same, must throw");

        // TC15: All three points are on the same straight line — must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(new Point(0, 0, 0), new Point(1, 0, 0), new Point(2, 0, 0)),
                ERROR_CTOR + ": three points on the same line must throw");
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

    /**
     * Test method for {@link Plane#findIntersections(Ray)}.
     * Covers EP and BVA cases for ray–plane intersection per §24.2 of AGENTS.md.
     * <p>
     * The test plane is z = 1 (reference point (0,0,1), normal (0,0,1)).
     * </p>
     */
    @Test
    void testFindIntersections() {
        // Plane: z = 1
        Plane plane = new Plane(new Point(0, 0, 1), new Vector(0, 0, 1));

        // ============ Equivalence Partitions Tests ==============

        // EP01: Ray intersects the plane (diagonal approach from below)
        List<Point> result = plane.findIntersections(
                new Ray(new Point(0, 0, 0), new Vector(1, 1, 1)));
        assertNotNull(result, "EP01: Ray crossing plane must return a non-null list");
        assertEquals(1, result.size(),
                "EP01: Ray crossing plane must return 1 intersection point");

        // EP02: Ray starts above the plane and points away (normal direction, from above)
        assertNull(
            plane.findIntersections(new Ray(new Point(0, 0, 2), new Vector(0, 0, 1))),
            "EP02: Ray starting past the plane pointing away must return null");

        // =============== Boundary Values Tests ==================

        // BVA01: Ray is parallel to the plane but not contained in it — 0 points
        assertNull(
            plane.findIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 0, 0))),
            "BVA01: Ray parallel but not on plane must return null");

        // BVA02: Ray is contained in the plane (parallel and on the plane) — null
        assertNull(
            plane.findIntersections(new Ray(new Point(0, 0, 1), new Vector(1, 0, 0))),
            "BVA02: Ray contained in the plane must return null");

        // BVA03: Ray is orthogonal to the plane and starts before it — 1 point
        result = plane.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));
        assertNotNull(result, "BVA03: Orthogonal ray before the plane must return a non-null list");
        assertEquals(1, result.size(),
                "BVA03: Orthogonal ray starting before plane must return 1 point");

        // BVA04: Ray goes straight into the plane and starts exactly on it — no forward hit
        assertNull(
            plane.findIntersections(new Ray(new Point(0, 0, 1), new Vector(0, 0, 1))),
            "BVA04: Ray going straight through the plane, starting on it, must return null");

        // BVA05: Ray is orthogonal, starts after the plane — no forward intersection
        assertNull(
            plane.findIntersections(new Ray(new Point(0, 0, 2), new Vector(0, 0, 1))),
            "BVA05: Orthogonal ray starting after the plane must return null");

        // BVA06: Ray starts on the plane but is not parallel to it — no forward hit
        assertNull(
            plane.findIntersections(new Ray(new Point(1, 0, 1), new Vector(1, 1, 1))),
            "BVA06: Ray starting on the plane (not parallel) must return null");

        // BVA07: Ray starts exactly at the plane's own stored point — no forward hit
        assertNull(
            plane.findIntersections(new Ray(new Point(0, 0, 1), new Vector(1, 1, 1))),
            "BVA07: Ray starting at the plane's stored point must return null");
    }
}
