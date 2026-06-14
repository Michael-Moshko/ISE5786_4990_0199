package renderer;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Blackboard} sampling engine.
 * <p>
 * These tests verify that each sampling pattern and shape produces the
 * correct number of points, that all points lie within the expected area,
 * and that the coverage is reasonable.
 * </p>
 */
class BlackboardTests {

    BlackboardTests() { /* required by JavaDoc */ }

    /** Tolerance used when comparing floating-point distances. */
    private static final double DELTA = 1e-9;

    /**
     * Center and axes shared by all tests.
     * The target area is a 2×2 square centered at the origin,
     * lying in the XY plane (Z = 0).
     */
    private final Point  CENTER = new Point(0, 0, 5); // Z=5 to keep things off the origin
    private final double SIZE   = 2.0;                // sizeX and sizeY both = 2
    private final Vector AXIS_X = new Vector(1, 0, 0);
    private final Vector AXIS_Y = new Vector(0, 1, 0);

    /**
     * Largest distance a point in a 2×2 square can be from its center.
     * For SQUARE: half-diagonal = sqrt(2). For CIRCLE: radius = 1.0.
     */
    private static final double SQUARE_HALF_DIAGONAL = Math.sqrt(2.0);

    // ============ Equivalence Partitions Tests ==============

    /**
     * Tests that a 9-sample (3×3) GRID in a 2×2 square produces 9 distinct
     * points, all within the square boundary.
     */
    @Test
    void testGridPattern() {
        // ============ Equivalence Partitions Tests ==============
        // TC01: 9 samples, GRID pattern, SQUARE shape — standard use case

        Blackboard bb = new Blackboard()
                .setNumSamples(9)
                .setPattern(SamplingPattern.GRID)
                .setShape(SamplingShape.SQUARE);

        List<Point> points = bb.generatePoints(CENTER, SIZE, SIZE, AXIS_X, AXIS_Y);

        assertEquals(9, points.size(),
                "GRID 9 samples: expected exactly 9 points");

        // All points must be at most half-diagonal away from the center
        for (Point p : points)
            assertTrue(p.distance(CENTER) <= SQUARE_HALF_DIAGONAL + DELTA,
                    "GRID point is outside the pixel area: " + p);

        // All 9 points must be distinct
        for (int i = 0; i < points.size(); i++)
            for (int j = i + 1; j < points.size(); j++)
                assertNotEquals(points.get(i), points.get(j),
                        "GRID produced duplicate points at indices " + i + " and " + j);
    }

    /**
     * Tests that 9 RANDOM samples all lie within the square boundary
     * and that the correct count is returned.
     */
    @Test
    void testRandomPattern() {
        // ============ Equivalence Partitions Tests ==============
        // TC02: 9 samples, RANDOM pattern, SQUARE shape

        Blackboard bb = new Blackboard()
                .setNumSamples(9)
                .setPattern(SamplingPattern.RANDOM)
                .setShape(SamplingShape.SQUARE);

        List<Point> points = bb.generatePoints(CENTER, SIZE, SIZE, AXIS_X, AXIS_Y);

        assertEquals(9, points.size(),
                "RANDOM 9 samples: expected exactly 9 points");

        for (Point p : points)
            assertTrue(p.distance(CENTER) <= SQUARE_HALF_DIAGONAL + DELTA,
                    "RANDOM point is outside the pixel area: " + p);
    }

    /**
     * Tests that JITTERED samples all lie within the square boundary.
     */
    @Test
    void testJitteredPattern() {
        // ============ Equivalence Partitions Tests ==============
        // TC03: 9 samples, JITTERED pattern, SQUARE shape

        Blackboard bb = new Blackboard()
                .setNumSamples(9)
                .setPattern(SamplingPattern.JITTERED)
                .setShape(SamplingShape.SQUARE);

        List<Point> points = bb.generatePoints(CENTER, SIZE, SIZE, AXIS_X, AXIS_Y);

        assertFalse(points.isEmpty(), "JITTERED produced no points");

        for (Point p : points)
            assertTrue(p.distance(CENTER) <= SQUARE_HALF_DIAGONAL + DELTA,
                    "JITTERED point is outside the pixel area: " + p);
    }

    /**
     * Tests that CIRCLE shape filters out all points outside the inscribed circle.
     * The inscribed circle has radius = SIZE/2 = 1.0.
     */
    @Test
    void testCircleFilter() {
        // ============ Equivalence Partitions Tests ==============
        // TC04: 9 samples, GRID pattern, CIRCLE shape

        Blackboard bb = new Blackboard()
                .setNumSamples(9)
                .setPattern(SamplingPattern.GRID)
                .setShape(SamplingShape.CIRCLE);

        List<Point> points = bb.generatePoints(CENTER, SIZE, SIZE, AXIS_X, AXIS_Y);

        // The 3×3 grid inscribed-circle filter keeps the 5 central cells
        // (corners are outside the circle). We just check every returned
        // point is actually inside the circle.
        assertFalse(points.isEmpty(), "CIRCLE filter returned no points at all");

        double radius = SIZE / 2.0; // = 1.0
        for (Point p : points)
            assertTrue(p.distance(CENTER) <= radius + DELTA,
                    "CIRCLE filter failed: point outside circle at distance "
                            + p.distance(CENTER));
    }

    // =============== Boundary Values Tests ==================

    /**
     * Tests that a single-sample blackboard returns exactly the center point.
     */
    @Test
    void testSingleSample() {
        // =============== Boundary Values Tests ==================
        // TC05: numSamples = 1 — the "AA off" boundary case

        Blackboard bb = new Blackboard(); // default: 1 sample, GRID, SQUARE

        List<Point> points = bb.generatePoints(CENTER, SIZE, SIZE, AXIS_X, AXIS_Y);

        assertEquals(1, points.size(),
                "Single sample: expected exactly 1 point");
        assertEquals(0.0, points.get(0).distance(CENTER), DELTA,
                "Single sample: the one point must be exactly the center");
    }
}
