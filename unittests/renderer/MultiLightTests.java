package renderer;

import static java.awt.Color.*;

import org.junit.jupiter.api.Test;

import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import primitives.*;
import scene.Scene;

/**
 * Tests that render scenes lit by all three external light types at the same
 * time — directional, point, and spotlight.
 * <p>
 * These tests verify that the Phong model sums contributions from multiple
 * sources correctly and that the result looks convincing without being
 * over-bright or washed out.
 * </p>
 * <p>
 * Geometry data is kept the same as in {@code LightsTests} so results can be
 * compared easily.  Each test method creates its own geometry objects so that
 * changes to material properties in one test never affect another.
 * </p>
 */
class MultiLightTests {

    /** Image width and height in pixels. */
    private static final int RESOLUTION = 500;

    /** Default constructor to satisfy JavaDoc generator. */
    MultiLightTests() { /* satisfies JavaDoc */ }

    // -----------------------------------------------------------------------
    // Shared geometry constants (values copied from LightsTests)
    // -----------------------------------------------------------------------

    /** Centre of the sphere used in sphere tests. */
    private static final Point  SPHERE_CENTER  = new Point(0, 0, -50);
    /** Radius of the sphere used in sphere tests. */
    private static final double SPHERE_RADIUS  = 50;

    /** Vertices for the two-triangle tests. */
    private static final Point[] VERTICES = {
        new Point(-110, -110, -150), // shared left-bottom
        new Point(95, 100, -150),    // shared right-top
        new Point(110, -110, -150),  // right-bottom
        new Point(-75, 78, 100)      // left-top
    };

    // -----------------------------------------------------------------------
    // Test: sphere lit by all three light types
    // -----------------------------------------------------------------------

    /**
     * Renders a sphere lit simultaneously by a directional light, a point
     * light, and a spotlight.
     * <p>
     * Each light has a different colour so its individual contribution is
     * visible in the final image.
     * </p>
     */
    @Test
    @SuppressWarnings("java:S109")
    void testSphereMultipleLights() {
        // The sphere — create locally so that material changes don't affect other tests
        var sphere = new Sphere(SPHERE_CENTER, SPHERE_RADIUS)
                .setEmission(new Color(BLUE).reduce(2))
                .setMaterial(new Material()
                        .setKD(0.5).setKS(0.5).setShininess(300));

        Scene scene = new Scene("Sphere — multiple lights");

        scene.geometries.add(sphere);

        // A cool-blue directional light coming from slightly above and to the right
        scene.lights.add(
                new DirectionalLight(new Color(150, 150, 255), new Vector(1, 1, -1)));

        // A warm-orange point light placed to the left and in front of the sphere
        scene.lights.add(
                new PointLight(new Color(500, 250, 100), new Point(-60, -40, 30))
                        .setKl(0.0005).setKq(0.00005));

        // A green spotlight aimed directly at the sphere from above-right
        scene.lights.add(
                new SpotLight(new Color(100, 500, 100), new Point(60, 80, 100),
                        new Vector(-1, -1, -2))
                        .setKl(0.0005).setKq(0.00005));

        Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, 0, 1000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpSize(150, 150).setVpDistance(1000)
                .setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("multiLightSphere");
    }

    // -----------------------------------------------------------------------
    // Test: two triangles lit by all three light types
    // -----------------------------------------------------------------------

    /**
     * Renders two joined triangles lit simultaneously by a directional light,
     * a point light, and a spotlight.
     * <p>
     * Each light has a different colour and position so the viewer can see
     * the separate contributions across the angled surfaces.
     * </p>
     */
    @Test
    @SuppressWarnings("java:S109")
    void testTrianglesMultipleLights() {
        // Triangles — created locally per test to avoid shared-state problems
        var material = new Material()
                .setKD(new Double3(0.3, 0.6, 0.4))
                .setKS(new Double3(0.3, 0.4, 0.5))
                .setShininess(200);

        var triangle1 = new Triangle(VERTICES[0], VERTICES[1], VERTICES[2])
                .setMaterial(material);
        var triangle2 = new Triangle(VERTICES[0], VERTICES[1], VERTICES[3])
                .setMaterial(material);

        Scene scene = new Scene("Triangles — multiple lights")
                .setAmbientLight(new AmbientLight(new Color(38, 38, 38)));

        scene.geometries.add(triangle1, triangle2);

        // A cool directional light from front-upper-right
        scene.lights.add(
                new DirectionalLight(new Color(200, 200, 400), new Vector(-1, -1, -1)));

        // A warm point light near the triangle surface on the right
        scene.lights.add(
                new PointLight(new Color(500, 200, 50), new Point(80, -30, -80))
                        .setKl(0.002).setKq(0.0004));

        // A purple spotlight aimed toward the left triangle from upper-left
        scene.lights.add(
                new SpotLight(new Color(300, 50, 400), new Point(-50, 80, -50),
                        new Vector(1, -1, -1))
                        .setKl(0.001).setKq(0.0002));

        Camera.getBuilder()
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setLocation(new Point(0, 0, 1000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpSize(200, 200).setVpDistance(1000)
                .setResolution(RESOLUTION, RESOLUTION)
                .build()
                .renderImage()
                .writeToImage("multiLightTriangles");
    }
}
