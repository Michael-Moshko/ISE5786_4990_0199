package renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import geometries.api.Intersectable;
import geometries.impl.Plane;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import primitives.Point;
import primitives.Vector;

/**
 * Integration tests that combine the Camera ray shooter with the
 * geometry intersection code from Stage 3.
 * <p>
 * For each test, a camera is set up facing a geometric shape. The test
 * fires one ray through every pixel of a 3x3 view plane, counts how many
 * intersection points are found in total, and checks that the count matches
 * the expected value.
 * </p>
 */
class CameraIntegrationTests {

    /** Default constructor to satisfy documentation tools. */
    CameraIntegrationTests() { /* Default constructor to satisfy documentation tools */ }

    // -----------------------------------------------------------------------
    // Shared camera settings for all integration tests
    // -----------------------------------------------------------------------

    /** Where the camera sits. */
    private static final Point LOCATION = Point.ZERO;

    /** The camera looks in the negative Z direction. */
    private static final Vector V_TO = new Vector(0, 0, -1);

    /** Up direction for the camera. */
    private static final Vector V_UP = Vector.AXIS_Y;

    /** A ready-to-use 3x3 camera at the origin, looking toward negative Z. */
    private static final Camera CAMERA = Camera.getBuilder()
            .setLocation(LOCATION)
            .setDirection(V_TO, V_UP)
            .setVpDistance(1)
            .setVpSize(3, 3)
            .setResolution(3, 3)
            .build();

    // -----------------------------------------------------------------------
    // Helper method
    // -----------------------------------------------------------------------

    /**
     * Fires one ray through every pixel of a 3x3 view plane and checks
     * that the total number of intersection points equals {@code expected}.
     *
     * @param camera   the camera to shoot rays from
     * @param shape    the shape to test against
     * @param expected the expected total number of intersection points
     * @param message  description of the test case (shown on failure)
     */
    private void assertCountIntersections(Camera camera, Intersectable shape,
                                          int expected, String message) {
        int count = 0;
        int nX = 3, nY = 3;
        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                var hits = shape.findIntersections(camera.constructRay(j, i));
                if (hits != null) count += hits.size();
            }
        }
        assertEquals(expected, count, message);
    }

    // -----------------------------------------------------------------------
    // Sphere tests
    // -----------------------------------------------------------------------

    /**
     * Tests for {@link Camera#constructRay(int, int)} with a {@link Sphere}.
     * <p>
     * Tests several sphere positions and sizes to check that the total number
     * of intersections from a 3x3 view plane matches the expected count.
     * </p>
     */
    @Test
    void testCameraWithSphere() {
        // ============ Equivalence Partitions Tests ==============

        // EP01: Small sphere in front of the view plane — only the center ray hits it (2 hits)
        assertCountIntersections(
                CAMERA,
                new Sphere(new Point(0, 0, -3), 1),
                2,
                "Small sphere in front — only center ray should produce 2 hits");

        // EP02: Sphere is very large and surrounds all rays — every ray hits it twice (18 hits)
        assertCountIntersections(
                CAMERA,
                new Sphere(new Point(0, 0, -2.5), 2.5),
                18,
                "Large sphere surrounding all rays should produce 18 hits");

        // EP03: Medium sphere — some rays miss it (10 hits)
        assertCountIntersections(
                CAMERA,
                new Sphere(new Point(0, 0, -2), 2),
                10,
                "Medium sphere — should produce 10 hits");

        // =============== Boundary Values Tests ==================

        // BV01: Small sphere very close to the view plane — only the center ray just reaches it (2 hits)
        assertCountIntersections(
                CAMERA,
                new Sphere(new Point(0, 0, -2.5), 0.5),
                2,
                "Small sphere close to view plane — center ray only, 2 hits");

        // BV02: Sphere is behind the camera — no ray can hit it (0 hits)
        assertCountIntersections(
                CAMERA,
                new Sphere(new Point(0, 0, 1), 0.5),
                0,
                "Sphere behind the camera — no hits expected");
    }

    // -----------------------------------------------------------------------
    // Plane tests
    // -----------------------------------------------------------------------

    /**
     * Tests for {@link Camera#constructRay(int, int)} with a {@link Plane}.
     * <p>
     * Tests planes at different angles to check the total intersection count.
     * </p>
     */
    @Test
    void testCameraWithPlane() {
        // ============ Equivalence Partitions Tests ==============

        // EP01: Flat plane perpendicular to the camera direction — all 9 rays hit it
        assertCountIntersections(
                CAMERA,
                new Plane(new Point(0, 0, -5), new Vector(0, 0, 1)),
                9,
                "Plane perpendicular to camera — all 9 rays should hit (9 hits)");

        // EP02: Plane tilted a little — all 9 rays still hit it
        assertCountIntersections(
                CAMERA,
                new Plane(new Point(0, 0, -5), new Vector(0, 1, 2)),
                9,
                "Slightly tilted plane — all 9 rays should still hit (9 hits)");

        // EP03: Plane tilted a lot — only the bottom 6 rays hit it, the top row misses
        assertCountIntersections(
                CAMERA,
                new Plane(new Point(0, 0, -5), new Vector(0, 1, 1)),
                6,
                "Steeply tilted plane — top row misses, 6 hits expected");
    }

    // -----------------------------------------------------------------------
    // Triangle tests
    // -----------------------------------------------------------------------

    /**
     * Tests for {@link Camera#constructRay(int, int)} with a {@link Triangle}.
     * <p>
     * Tests triangles of different sizes to check the total intersection count.
     * </p>
     */
    @Test
    void testCameraWithTriangle() {
        // ============ Equivalence Partitions Tests ==============

        // EP01: Small triangle — only the center ray hits it (1 hit)
        assertCountIntersections(
                CAMERA,
                new Triangle(
                        new Point(0, 1, -2),
                        new Point(1, -1, -2),
                        new Point(-1, -1, -2)),
                1,
                "Small triangle — only center ray hits (1 hit)");

        // =============== Boundary Values Tests ==================

        // BV01: Taller triangle — the center ray and the top-middle ray both hit (2 hits)
        assertCountIntersections(
                CAMERA,
                new Triangle(
                        new Point(0, 20, -2),
                        new Point(1, -1, -2),
                        new Point(-1, -1, -2)),
                2,
                "Taller triangle — center and top-middle rays hit (2 hits)");
    }
}
