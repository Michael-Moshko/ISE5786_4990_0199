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
 * Unit tests for class {@link Sphere}.
 * <p>
 * The tests verify {@link Sphere#getNormal(Point)} and
 * {@link Sphere#findIntersections(Ray)}.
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

    /** Center of the sphere used in findIntersections tests. */
    private static final Point CENTER = new Point(1, 0, 0);

    /** A sphere centered at (1,0,0) with radius 1 — used in intersection tests. */
    private static final Sphere SPHERE = new Sphere(CENTER, 1);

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
                     "Sphere normal must point straight out from the center");
    }

    /**
     * Test method for {@link Sphere#findIntersections(Ray)}.
     * Covers all Equivalence Partition and Boundary Value cases for
     * ray–sphere intersection as defined in §24.1 of AGENTS.md.
     */
    @Test
    void testFindIntersections() {

        // ============ Equivalence Partitions Tests ==============

        // EP01: Ray's line is outside the sphere — no intersections
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(-1, 0, 0), new Vector(1, 1, 0))),
            "EP01: Ray completely outside sphere must return null");

        // EP02: Ray starts before the sphere and crosses it — 2 intersection points
        List<Point> result = SPHERE.findIntersections(new Ray(new Point(-1, 0, 0), new Vector(3, 0, 0)));
        assertNotNull(result, "EP02: Ray crossing sphere must return a non-null list");
        assertEquals(2, result.size(),
            "EP02: Ray crossing sphere must return 2 intersection points");

        // EP03: Ray starts inside the sphere — 1 intersection point
        result = SPHERE.findIntersections(new Ray(new Point(1, 0, 0), new Vector(0, 0, 1)));
        assertNotNull(result, "EP03: Ray starting inside sphere must return a non-null list");
        assertEquals(1, result.size(),
            "EP03: Ray starting inside sphere must return 1 intersection point");

        // EP04: Ray starts after the sphere — no intersections
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(3, 0, 0), new Vector(1, 0, 0))),
            "EP04: Ray starting after sphere must return null");

        // =============== Boundary Values Tests ==================

        // --- Ray starts on the sphere surface ---

        // BVA01: Ray starts on the surface and goes outward — 0 forward intersections
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(2, 0, 0), new Vector(1, 0, 0))),
            "BVA01: Ray from surface going outward must return null");

        // BVA02: Ray starts on the surface and goes inward — 1 forward intersection
        result = SPHERE.findIntersections(new Ray(new Point(2, 0, 0), new Vector(-1, 0, 0)));
        assertNotNull(result, "BVA02: Ray from surface going inward must return a non-null list");
        assertEquals(1, result.size(),
            "BVA02: Ray from surface going inward must return 1 intersection point");

        // --- Ray line passes through the sphere's centre ---

        // BVA03: Ray starts before the sphere, line through centre — 2 points
        result = SPHERE.findIntersections(new Ray(new Point(-1, 0, 0), new Vector(1, 0, 0)));
        assertNotNull(result, "BVA03: Ray through centre from outside must return a non-null list");
        assertEquals(2, result.size(),
            "BVA03: Ray through centre from outside must return 2 points");

        // BVA04: Ray starts at the sphere surface, direction through centre — 1 point
        result = SPHERE.findIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 0, 0)));
        assertNotNull(result, "BVA04: Ray from surface through centre must return a non-null list");
        assertEquals(1, result.size(),
            "BVA04: Ray from surface through centre must return 1 point");

        // BVA05: Ray starts at the centre — 1 point
        result = SPHERE.findIntersections(new Ray(new Point(1, 0, 0), new Vector(1, 0, 0)));
        assertNotNull(result, "BVA05: Ray from centre must return a non-null list");
        assertEquals(1, result.size(),
            "BVA05: Ray from centre must return 1 intersection point");

        // BVA06: Ray starts inside (not at centre), direction toward centre extension — 1 point
        result = SPHERE.findIntersections(new Ray(new Point(1.5, 0, 0), new Vector(1, 0, 0)));
        assertNotNull(result, "BVA06: Ray from inside (not centre) must return a non-null list");
        assertEquals(1, result.size(),
            "BVA06: Ray from inside (not centre) must return 1 intersection point");

        // BVA07: Ray starts on far-side surface, direction away (backward through centre) — 0 pts
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(2, 0, 0), new Vector(1, 0, 0))),
            "BVA07: Ray from far-surface going away must return null");

        // BVA08: Ray starts after the sphere, passes through centre backward — 0 points
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(3, 0, 0), new Vector(1, 0, 0))),
            "BVA08: Ray after sphere must return null");

        // --- Tangent rays ---

        // BVA09: Tangent point is BEHIND the ray origin — 0 points
        // Ray from (3,1,0) in +X: tangent at (1,1,0) gives t = -2 (behind origin)
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(3, 1, 0), new Vector(1, 0, 0))),
            "BVA09: Tangent point behind ray origin must return null");

        // BVA10: Ray starts exactly at the tangent point — 0 points (t=0 is discarded)
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(1, 1, 0), new Vector(1, 0, 0))),
            "BVA10: Ray starting at tangent point must return null");

        // BVA11: Tangent point in front of the ray origin — 1 point
        result = SPHERE.findIntersections(new Ray(new Point(0, 1, 0), new Vector(1, 0, 0)));
        assertNotNull(result, "BVA11: Tangent point ahead of ray origin must return a non-null list");
        assertEquals(1, result.size(),
            "BVA11: Tangent point ahead of ray origin must return 1 point");

        // --- Ray orthogonal to segment from centre to ray origin ---

        // BVA12: Ray going sideways from outside the sphere — 0 points
        assertNull(
            SPHERE.findIntersections(new Ray(new Point(1, 2, 0), new Vector(0, 0, 1))),
            "BVA12: Ray going sideways from outside the sphere must return null");

        // BVA13: Ray going sideways from inside the sphere — 1 point
        result = SPHERE.findIntersections(new Ray(new Point(1, 0.5, 0), new Vector(0, 0, 1)));
        assertNotNull(result, "BVA13: Ray going sideways from inside the sphere must return a non-null list");
        assertEquals(1, result.size(),
            "BVA13: Ray going sideways from inside the sphere must return 1 intersection point");
    }

    /**
     * Test method for {@link Sphere#calcIntersections(primitives.Ray, double)}.
     * <p>
     * Uses a ray that crosses a unit sphere centered at (1,0,0) from outside:
     * the two hit points are at t=0 (on surface, discarded) and t=2.
     * Actually for the ray from (-1,0,0) in +X: t1=0 (surface), t2=2.
     * We use SPHERE (center (1,0,0), radius 1) and a ray from (-1,0,0) toward +X:
     * t1=1 (front surface at (0,0,0)), t2=3 (back surface at (2,0,0)).
     * Wait — let's use a clearer setup: sphere at origin, radius 1,
     * ray from (-2,0,0) in +X direction → t1=1 (hit at (-1,0,0)), t2=3 (hit at (1,0,0)).
     * </p>
     * <p>
     * Tests follow the diagram in §71.5 of AGENTS.md: six cases where the maximum
     * distance Q is placed before, between, and after the two sphere hit points.
     * </p>
     */
    @Test
    void testCalcIntersectionsMaxDistance() {
        // Sphere at origin, radius 1. Ray from (-2,0,0) in +X direction.
        // Hit points: t1 = 1 (point (-1,0,0)), t2 = 3 (point (1,0,0)).
        Sphere s = new Sphere(new Point(0, 0, 0), 1);
        Ray ray = new Ray(new Point(-2, 0, 0), new Vector(1, 0, 0));

        // ============ Equivalence Partitions Tests ==============

        // TC01: maxDistance is before the first hit (Q < t1) — no intersections
        assertNull(s.calcIntersections(ray, 0.5),
            "TC01: maxDistance before first hit must return null");

        // TC02: maxDistance is between the two hits (t1 < Q < t2) — only first hit
        var result = s.calcIntersections(ray, 2);
        assertNotNull(result, "TC02: maxDistance between t1 and t2 must return non-null");
        assertEquals(1, result.size(),
            "TC02: maxDistance between t1 and t2 must return only the first hit");

        // TC03: maxDistance is after both hits (Q > t2) — both hits returned
        result = s.calcIntersections(ray, 4);
        assertNotNull(result, "TC03: maxDistance beyond both hits must return non-null");
        assertEquals(2, result.size(),
            "TC03: maxDistance beyond both hits must return both hits");

        // =============== Boundary Values Tests ==================

        // TC04: maxDistance equals t1 exactly — first hit is included (boundary, inclusive)
        result = s.calcIntersections(ray, 1);
        assertNotNull(result, "TC04: maxDistance == t1 must return the first hit (inclusive boundary)");
        assertEquals(1, result.size(),
            "TC04: maxDistance == t1 must return exactly 1 hit");

        // TC05: maxDistance equals t2 exactly — both hits are included (boundary, inclusive)
        result = s.calcIntersections(ray, 3);
        assertNotNull(result, "TC05: maxDistance == t2 must return both hits (inclusive boundary)");
        assertEquals(2, result.size(),
            "TC05: maxDistance == t2 must return exactly 2 hits");

        // TC06: ray starts inside sphere — t1 < 0, only t2 = 1 is valid
        // Ray from (0,0,0) in +X: t2 = 1, t1 = -1 (behind). With maxDistance 0.5 — no hit.
        assertNull(s.calcIntersections(new Ray(new Point(0, 0, 0), new Vector(1, 0, 0)), 0.5),
            "TC06: ray inside sphere with maxDistance before the exit hit must return null");
    }
}
