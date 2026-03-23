package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Cylinder}.
 * <p>
 * The tests verify {@link Cylinder#getNormal(Point)} covering all three
 * surface regions (bottom cap, top cap, curved side) and four boundary
 * values (bottom rim edge, top rim edge, curved point at t=0 projection,
 * curved point at t=height projection).
 * </p>
 * <p>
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
}
