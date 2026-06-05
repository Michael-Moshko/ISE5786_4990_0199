package renderer;

import org.junit.jupiter.api.Test;
import scene.CrownJsonParser;
import scene.JsonSceneParser;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import scene.Scene;
import geometries.impl.Plane;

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

    /**
     * Test for crown scene using JSON.
     * Camera is placed at a side angle to see the crown from the front,
     * with a reflective floor beneath it.
     */
    @Test
    void testCrownJson() {
        Scene scene = new CrownJsonParser().parse("crown");

        // Set a light gray background
        scene.setBackground(new Color(80, 80, 80));

        // Add a reflective floor plane beneath the crown
        scene.geometries.add(
                new Plane(new Point(0, 0, 0), new Vector(0, 0, 1))
                        .setEmission(new Color(30, 30, 30))
                        .setMaterial(new Material().setKR(0.4).setKD(0.3).setKS(0.3).setShininess(100))
        );

        // Camera from the side, slightly above, looking at the crown center
        Camera.getBuilder()
                .setLocation(new Point(0, -100, 40))
                .setDirection(new Point(0, 0, 15), new Vector(0, 0, 1))
                .setVpDistance(100).setVpSize(80, 80)
                .setResolution(800, 800)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("crown_JSON");
    }
}

