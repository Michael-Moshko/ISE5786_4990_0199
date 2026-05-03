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
 * Integration tests that combine camera ray construction with geometry
 * intersection calculations.
 * <p>
 * Each test fires one ray through every pixel of the view plane, adds up all
 * intersection points found, and checks that the total count matches the
 * expected value.
 * </p>
 */
class CameraIntersectionIntegration {

    /** Default constructor to satisfy documentation tools. */
    CameraIntersectionIntegration() { /* Default constructor to satisfy documentation tools */ }

    // -----------------------------------------------------------------------
    // Shared constants
    // -----------------------------------------------------------------------

    /** Number of pixel columns used in all tests. */
    private static final int NX = 3;

    /** Number of pixel rows used in all tests. */
    private static final int NY = 3;

    /** View-plane width and height used in all tests. */
    private static final int VP_SIZE = 3;

    /** Distance from camera to view plane used in all tests. */
    private static final int VP_DISTANCE = 1;

    // -----------------------------------------------------------------------
    // Shared cameras — each camera is built only once for the whole module
    // -----------------------------------------------------------------------

    /**
     * Camera at the origin looking in the negative Z direction.
     * Used in most sphere and plane tests.
     */
    private static final Camera CAMERA_AT_ORIGIN = Camera.getBuilder()
            .setLocation(Point.ZERO)
            .setDirection(new Vector(0, 0, -1), Vector.AXIS_Y)
            .setVpDistance(VP_DISTANCE)
            .setVpSize(VP_SIZE, VP_SIZE)
            .setResolution(NX, NY)
            .build();

    /**
     * Camera placed one unit behind the origin on the Z axis, looking
     * in the negative Z direction.
     * Used in the sphere test where the sphere is big enough to wrap around
     * all rays from a camera that is slightly further back.
     */
    private static final Camera CAMERA_BEHIND_ORIGIN = Camera.getBuilder()
            .setLocation(new Point(0, 0, 0.5))
            .setDirection(new Vector(0, 0, -1), Vector.AXIS_Y)
            .setVpDistance(VP_DISTANCE)
            .setVpSize(VP_SIZE, VP_SIZE)
            .setResolution(NX, NY)
            .build();

    // -----------------------------------------------------------------------
    // Helper method
    // -----------------------------------------------------------------------

    /**
     * Fires one ray through every pixel of the camera's view plane, counts all
     * intersection points with the given shape, and checks that the total equals
     * the expected value.
     *
     * @param camera   the camera to shoot rays from
     * @param shape    the shape to intersect with each ray
     * @param expected the total number of intersection points expected
     * @param testName a short name for this test case (shown on failure)
     */
    private void assertIntersectionsCount(Camera camera, Intersectable shape,
                                          int expected, String testName) {
        int count = 0;
        for (int row = 0; row < NY; row++) {
            for (int col = 0; col < NX; col++) {
                var hits = shape.findIntersections(camera.constructRay(col, row));
                if (hits != null) {
                    count += hits.size();
                }
            }
        }
        assertEquals(expected, count,
                testName + ": total intersection count is wrong");
    }

    // -----------------------------------------------------------------------
    // Sphere integration tests
    // -----------------------------------------------------------------------

    /**
     * Integration tests for {@link Camera#constructRay(int, int)} with a
     * {@link Sphere}.
     * <p>
     * Covers all sphere scenarios from the course slides: small sphere (center
     * ray only), large sphere (all rays pass through), medium sphere (some rays
     * miss), camera inside sphere, and sphere behind the camera.
     * </p>
     */
    @Test
    void testCameraRaySphereIntegration() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Small sphere in front of the view plane — only the center ray hits it
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Sphere(new Point(0, 0, -3), 1),
                2,
                "TC01: small sphere, center ray only");

        // TC02: Large sphere that wraps all rays — every ray hits it twice
        assertIntersectionsCount(
                CAMERA_BEHIND_ORIGIN,
                new Sphere(new Point(0, 0, -2.5), 2.5),
                18,
                "TC02: large sphere, all 9 rays hit twice");

        // TC03: Medium sphere — only 5 rays hit it, each at two points
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Sphere(new Point(0, 0, -2.5), 2),
                10,
                "TC03: medium sphere, 5 rays hit twice each");

        // =============== Boundary Values Tests ==================

        // TC04: Camera is inside the sphere — every ray exits through the far side only
        assertIntersectionsCount(
                CAMERA_BEHIND_ORIGIN,
                new Sphere(new Point(0, 0, -1), 4),
                9,
                "TC04: camera inside sphere, 9 rays each hit once");

        // TC05: Sphere is behind the camera — no ray reaches it
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Sphere(new Point(0, 0, 1), 0.5),
                0,
                "TC05: sphere behind camera, 0 hits");
    }

    // -----------------------------------------------------------------------
    // Plane integration tests
    // -----------------------------------------------------------------------

    /**
     * Integration tests for {@link Camera#constructRay(int, int)} with a
     * {@link Plane}.
     * <p>
     * Covers all plane scenarios from the course slides: plane perpendicular
     * to the view direction (all rays hit), slightly tilted plane (all rays
     * still hit), and a steeply tilted plane (top row misses).
     * </p>
     */
    @Test
    void testCameraRayPlaneIntegration() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Plane perpendicular to the camera — all 9 rays hit it
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Plane(new Point(0, 0, -5), new Vector(0, 0, 1)),
                9,
                "TC01: plane perpendicular to camera, 9 hits");

        // TC02: Plane tilted slightly — all 9 rays still hit it
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Plane(new Point(0, 0, -5), new Vector(0, 1, 2)),
                9,
                "TC02: slightly tilted plane, 9 hits");

        // =============== Boundary Values Tests ==================

        // TC03: Plane tilted steeply — top row misses, bottom 6 rays hit
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Plane(new Point(0, 0, -5), new Vector(0, 1, 1)),
                6,
                "TC03: steeply tilted plane, 6 hits");
    }

    // -----------------------------------------------------------------------
    // Triangle integration tests
    // -----------------------------------------------------------------------

    /**
     * Integration tests for {@link Camera#constructRay(int, int)} with a
     * {@link Triangle}.
     * <p>
     * Covers all triangle scenarios from the course slides: a small triangle
     * (only center ray hits) and a tall triangle (center and top-middle rays
     * both hit).
     * </p>
     */
    @Test
    void testCameraRayTriangleIntegration() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Small triangle — only the center ray hits
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Triangle(
                        new Point(0, 1, -2),
                        new Point(1, -1, -2),
                        new Point(-1, -1, -2)),
                1,
                "TC01: small triangle, 1 hit");

        // =============== Boundary Values Tests ==================

        // TC02: Tall triangle — center ray and top-middle ray both hit
        assertIntersectionsCount(
                CAMERA_AT_ORIGIN,
                new Triangle(
                        new Point(0, 20, -2),
                        new Point(1, -1, -2),
                        new Point(-1, -1, -2)),
                2,
                "TC02: tall triangle, 2 hits");
    }
}
