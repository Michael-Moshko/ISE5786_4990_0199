package renderer;

import org.junit.jupiter.api.Test;
import scene.JsonSceneParser;
import primitives.Point;
import primitives.Vector;
import scene.Scene;

/**
 * Tests for Stage 8 using JSON scene files.
 */
class Stage8JsonTests {

    /**
     * Test for refraction shadow scene using JSON.
     */
    @Test
    void testRefractionShadowJson() {
        Scene scene = new JsonSceneParser().parse("refractionShadow");
        Camera.getBuilder()
                .setLocation(new Point(0, 0, 1000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpDistance(1000).setVpSize(200, 200)
                .setResolution(600, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("refractionShadow_JSON");
    }

    /**
     * Test for reflection two spheres mirrored scene using JSON.
     */
    @Test
    void testReflectionTwoSpheresMirroredJson() {
        Scene scene = new JsonSceneParser().parse("reflectionTwoSpheresMirrored");
        Camera.getBuilder()
                .setLocation(new Point(0, 0, 10000))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpDistance(10000).setVpSize(2500, 2500)
                .setResolution(500, 500)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("reflectionTwoSpheresMirrored_JSON");
    }
}
