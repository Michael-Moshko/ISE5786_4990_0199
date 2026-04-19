package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Cylinder}.
 * <p>
 * The tests verify {@link Cylinder#getNormal(Point)} and
 * {@link Cylinder#findIntersections(Ray)}.
 * </p>
 * <p>
 * Cylinder used throughout: axis along Z from (0,0,0), radius = 2, height = 6.
 * Surface points satisfy x²+y² = 4 (lateral), z=0 (bottom cap), z=6 (top cap).
 * </p>
 * Test methodology: Equivalence Partitions (EP) and Boundary Value Analysis (BVA).
 * </p>
 *
 * @author Michael
 */
class CylinderTests {

    /** Default constructor to satisfy JavaDoc generator. */
    CylinderTests() { /* to satisfy JavaDoc generator */ }

    /** Delta value for accuracy when comparing double values. */
    private static final double DELTA = 1e-6;

    /** Common cylinder: Z-axis, radius 2, height 6. */
    private static final Cylinder CYL = new Cylinder(2,
            new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)), 6);

    /**
     * Test method for {@link Cylinder#getNormal(Point)}.
     * <p>
     * The cylinder used throughout: axis along the Z-axis from (0,0,0),
     * radius 5, height 10.  Surface points use the 3-4-5 Pythagorean triple
     * so that all expected results are exact without irrational coordinates.
     * </p>
     */
    @Test
    void testGetNormal() {
        // Common fixture: axis along Z, origin (0,0,0), radius 5, height 10.
        Ray axis = new Ray(new Point(0, 0, 0), new Vector(0, 0, 1));
        Cylinder cylinder = new Cylinder(5, axis, 10);
        Vector axisDir = new Vector(0, 0, 1);

        // ============ Equivalence Partitions Tests ==============

        // TC01: Point on the bottom cap (z < 0 is impossible on a capped cylinder;
        //       use z = 0, interior point — clearly on the bottom face)
        //       Expected normal: negated axis direction = (0,0,-1)
        Point bottomInterior = new Point(3, 0, 0);
        Vector normalBottom = cylinder.getNormal(bottomInterior);
        assertEquals(1.0, normalBottom.length(), DELTA,
                     "Cylinder bottom-cap normal must be a unit vector");
        assertEquals(axisDir.scale(-1), normalBottom,
                     "Cylinder bottom-cap normal must equal -axisDir");

        // TC02: Point on the top cap (z = height = 10, strictly inside the circle)
        //       Expected normal: axis direction = (0,0,1)
        Point topInterior = new Point(3, 0, 10);
        Vector normalTop = cylinder.getNormal(topInterior);
        assertEquals(1.0, normalTop.length(), DELTA,
                     "Cylinder top-cap normal must be a unit vector");
        assertEquals(axisDir, normalTop,
                     "Cylinder top-cap normal must equal +axisDir");

        // TC03: Point on the curved lateral surface (0 < z < 10)
        //       Point (3,4,5): distance from Z-axis = 5 (on surface), z = 5 (mid-height)
        //       Expected normal: outward radial = (3,4,0)/5
        Point curvedPoint = new Point(3, 4, 5);
        Vector normalCurved = cylinder.getNormal(curvedPoint);
        assertEquals(1.0, normalCurved.length(), DELTA,
                     "Cylinder curved-side normal must be a unit vector");
        assertEquals(new Vector(3, 4, 0).normalize(), normalCurved,
                     "Cylinder curved-side normal must be radially outward");
        assertEquals(0.0, normalCurved.dotProduct(axisDir), DELTA,
                     "Cylinder curved-side normal must be perpendicular to the axis");

        // =============== Boundary Values Tests ==================

        // BV01: Point exactly on the bottom rim edge (z = 0, on the circle boundary)
        //       t = dir·(P - p0) = (0,0,1)·(3,4,0) = 0  → bottom cap branch
        //       Expected normal: -axisDir = (0,0,-1)
        Point bottomRim = new Point(3, 4, 0);
        Vector normalBottomRim = cylinder.getNormal(bottomRim);
        assertEquals(1.0, normalBottomRim.length(), DELTA,
                     "Cylinder bottom-rim normal must be a unit vector");
        assertEquals(axisDir.scale(-1), normalBottomRim,
                     "Cylinder bottom-rim edge belongs to the bottom cap: normal = -axisDir");

        // BV02: Point exactly on the top rim edge (z = height = 10, on the circle boundary)
        //       t = (0,0,1)·(3,4,10) = 10 = height → top cap branch
        //       Expected normal: +axisDir = (0,0,1)
        Point topRim = new Point(3, 4, 10);
        Vector normalTopRim = cylinder.getNormal(topRim);
        assertEquals(1.0, normalTopRim.length(), DELTA,
                     "Cylinder top-rim normal must be a unit vector");
        assertEquals(axisDir, normalTopRim,
                     "Cylinder top-rim edge belongs to the top cap: normal = +axisDir");

        // BV03: Curved-surface point whose projection O falls exactly at the axis origin
        //       t = (0,0,1)·(0,5,0) = 0 — yet it is a curved-surface point only if we
        //       treat t == 0 as bottom cap.  Instead pick a curved point at z just above 0.
        //       Use (0,5,1): t=1, strictly on curved side, projection O=(0,0,1).
        //       Expected normal: outward radial = (0,1,0)
        Point curvedNearBottom = new Point(0, 5, 1);
        Vector normalNearBottom = cylinder.getNormal(curvedNearBottom);
        assertEquals(1.0, normalNearBottom.length(), DELTA,
                     "Cylinder curved normal near bottom must be a unit vector");
        assertEquals(new Vector(0, 1, 0), normalNearBottom,
                     "Cylinder curved normal (near bottom) must be radially outward");

        // BV04: Curved-surface point whose t = height - epsilon (just below top cap)
        //       Use (0,5,9): t=9, strictly on curved side.
        //       Expected normal: outward radial = (0,1,0)
        Point curvedNearTop = new Point(0, 5, 9);
        Vector normalNearTop = cylinder.getNormal(curvedNearTop);
        assertEquals(1.0, normalNearTop.length(), DELTA,
                     "Cylinder curved normal near top must be a unit vector");
        assertEquals(new Vector(0, 1, 0), normalNearTop,
                     "Cylinder curved normal (near top) must be radially outward");
    }
    /**
     * Test method for {@link Cylinder#findIntersections(Ray)}.
     * <p>
     * Uses {@code CYL}: axis = Z-axis from (0,0,0), radius = 2, height = 6.
     * Cases are grouped by hit region: lateral surface, bottom cap, top cap,
     * diagonal crossings, and degenerate / tangent cases.
     * </p>
     */
    @Test
    void testFindIntersections() {
        List<Point> result;

        // =================================================================
        // GROUP A: Ray perpendicular to axis, hitting lateral surface
        // =================================================================

        // ============ Equivalence Partitions Tests ==============

        // EP A01: Ray from outside, perpendicular, crosses lateral — 2 points
        result = CYL.findIntersections(new Ray(new Point(-5, 0, 3), new Vector(1, 0, 0)));
        assertEquals(2, result.size(),
            "EP A01: Perpendicular ray crossing lateral surface must return 2 points");

        // EP A02: Ray from inside, perpendicular — 1 point (exits lateral)
        result = CYL.findIntersections(new Ray(new Point(0, 0, 3), new Vector(1, 0, 0)));
        assertEquals(1, result.size(),
            "EP A02: Perpendicular ray from inside must return 1 point");

        // EP A03: Ray outside above the cylinder (z > height) — no intersection
        assertNull(
            CYL.findIntersections(new Ray(new Point(-5, 0, 7), new Vector(1, 0, 0))),
            "EP A03: Perpendicular ray above cylinder must return null");

        // EP A04: Ray outside below the cylinder (z < 0) — no intersection
        assertNull(
            CYL.findIntersections(new Ray(new Point(-5, 0, -1), new Vector(1, 0, 0))),
            "EP A04: Perpendicular ray below cylinder must return null");

        // =============== Boundary Values Tests ==================

        // BVA A01: Ray at z=0 (bottom cap plane), perpendicular from outside — parallel to cap, null
        assertNull(
            CYL.findIntersections(new Ray(new Point(-5, 0, 0), new Vector(1, 0, 0))),
            "BVA A01: Perpendicular ray at z=0 (cap plane) must return null");

        // BVA A02: Ray at z=6 (top cap plane), perpendicular — null
        assertNull(
            CYL.findIntersections(new Ray(new Point(-5, 0, 6), new Vector(1, 0, 0))),
            "BVA A02: Perpendicular ray at z=6 (top cap plane) must return null");

        // BVA A03: Tangent to lateral surface from outside — 1 point
        result = CYL.findIntersections(new Ray(new Point(-5, 2, 3), new Vector(1, 0, 0)));
        assertEquals(1, result.size(),
            "BVA A03: Tangent perpendicular ray must return 1 point");

        // BVA A04: Ray from lateral surface going outward — 0 forward intersections
        assertNull(
            CYL.findIntersections(new Ray(new Point(2, 0, 3), new Vector(1, 0, 0))),
            "BVA A04: Ray from lateral surface going outward must return null");

        // BVA A05: Ray from lateral surface going inward — 1 forward intersection
        result = CYL.findIntersections(new Ray(new Point(2, 0, 3), new Vector(-1, 0, 0)));
        assertEquals(1, result.size(),
            "BVA A05: Ray from lateral surface going inward must return 1 point");

        // =================================================================
        // GROUP B: Ray parallel to axis
        // =================================================================

        // EP B01: Ray parallel to axis, outside — no intersection
        assertNull(
            CYL.findIntersections(new Ray(new Point(5, 0, -5), new Vector(0, 0, 1))),
            "EP B01: Ray parallel to axis outside cylinder must return null");

        // EP B02: Ray parallel to axis inside, from below — enters bottom cap, exits top cap
        result = CYL.findIntersections(new Ray(new Point(0, 0, -1), new Vector(0, 0, 1)));
        assertEquals(2, result.size(),
            "EP B02: Ray parallel to axis from below inside must return 2 (both caps)");

        // EP B03: Ray from above going down through both caps
        result = CYL.findIntersections(new Ray(new Point(0, 0, 7), new Vector(0, 0, -1)));
        assertEquals(2, result.size(),
            "EP B03: Ray from above parallel to axis must hit both caps (2 points)");

        // BVA B01: Ray parallel to axis, on lateral surface — no intersection
        assertNull(
            CYL.findIntersections(new Ray(new Point(2, 0, -1), new Vector(0, 0, 1))),
            "BVA B01: Ray parallel to axis on lateral surface must return null");

        // =================================================================
        // GROUP C: Ray hitting caps
        // =================================================================

        // EP C01: Ray aimed at bottom cap from below — 1 point
        result = CYL.findIntersections(new Ray(new Point(0, 0, -3), new Vector(0, 0, 1)));
        assertEquals(1, result.size(),
            "EP C01: Ray heading to bottom cap must return 1 point");

        // EP C02: Ray from inside going up hits top cap — 1 point
        result = CYL.findIntersections(new Ray(new Point(0, 0, 3), new Vector(0, 0, 1)));
        assertEquals(1, result.size(),
            "EP C02: Ray from inside going up must hit top cap (1 point)");

        // EP C03: Oblique ray into bottom cap from outside
        result = CYL.findIntersections(new Ray(new Point(0, 0, -2), new Vector(0, 0.5, 1)));
        assertEquals(1, result.size(),
            "EP C03: Oblique ray into bottom cap from below must return 1 point");

        // BVA C01: Ray aimed at the rim (junction) from outside — rim excluded
        assertNull(
            CYL.findIntersections(new Ray(new Point(0, 0, -1), new Vector(2, 0, 1))),
            "BVA C01: Ray aimed at the rim junction must return null (rim excluded)");

        // =================================================================
        // GROUP D: Oblique rays crossing multiple regions
        // =================================================================

        // EP D01: Enters lateral, exits top cap — 2 points
        result = CYL.findIntersections(new Ray(new Point(-5, 0, 3), new Vector(1, 0, 0.5)));
        assertEquals(2, result.size(),
            "EP D01: Oblique ray entering lateral and exiting top must return 2 points");

        // EP D02: Enters bottom cap, exits lateral — 2 points
        result = CYL.findIntersections(new Ray(new Point(0, 0, -1), new Vector(0.5, 0, 1)));
        assertEquals(2, result.size(),
            "EP D02: Oblique ray entering bottom cap and exiting lateral must return 2 points");

        // EP D03: Enters bottom cap, exits top cap — 2 points
        result = CYL.findIntersections(new Ray(new Point(0, 0, -1), new Vector(0, 0, 1)));
        assertEquals(2, result.size(),
            "EP D03: Ray through both caps must return 2 points");

        // EP D04: Oblique ray entirely outside — no intersection
        assertNull(
            CYL.findIntersections(new Ray(new Point(10, 10, 10), new Vector(1, 1, 1))),
            "EP D04: Oblique ray entirely outside cylinder must return null");

        // EP D05: Oblique ray from inside hitting lateral only — 1 point
        result = CYL.findIntersections(new Ray(new Point(0, 0, 3), new Vector(1, 1, 0.1)));
        assertEquals(1, result.size(),
            "EP D05: Slightly oblique ray from inside hitting lateral must return 1 point");

        // =================================================================
        // GROUP E: Cap-specific boundary values
        // =================================================================

        // BVA E01: Ray starting on bottom cap going up — 1 point (top cap)
        result = CYL.findIntersections(new Ray(new Point(0, 0, 0), new Vector(0, 0, 1)));
        assertEquals(1, result.size(),
            "BVA E01: Ray starting on bottom cap going up must return 1 point (top cap)");

        // BVA E02: Ray starting on top cap going down — 1 point (bottom cap)
        result = CYL.findIntersections(new Ray(new Point(0, 0, 6), new Vector(0, 0, -1)));
        assertEquals(1, result.size(),
            "BVA E02: Ray starting on top cap going down must return 1 point (bottom cap)");

        // BVA E03: Ray from far below aimed at bottom cap centre — 1 point
        result = CYL.findIntersections(new Ray(new Point(0, 0, -5), new Vector(0, 0, 1)));
        assertEquals(1, result.size(),
            "BVA E03: Ray aimed straight at bottom cap centre must return 1 point");
    }
}
