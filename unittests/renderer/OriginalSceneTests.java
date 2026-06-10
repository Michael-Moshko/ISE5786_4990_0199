package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.*;
import lighting.*;
import primitives.*;
import scene.Scene;

/**
 * An original, vibrant, and complex scene showcasing the full capabilities of
 * the ray tracer.
 * Features a glowing core inside a glass sphere, sitting on a pedestal,
 * surrounded by floating geometries and enclosed by a V-shaped mirror
 * background
 * that creates a beautiful infinity-kaleidoscope effect.
 */
@SuppressWarnings("java:S109")
class OriginalSceneTests {

    OriginalSceneTests() {
        /* required by JavaDoc */ }

    /**
     * Helper method to create an axis-aligned box using 6 Polygons.
     */
    @SuppressWarnings("SameParameterValue")
    private void addBox(Scene scene, double cx, double cy, double cz, double w, double h, double d, Material mat,
            Color em) {
        double hw = w / 2, hh = h / 2, hd = d / 2;
        Point p1 = new Point(cx - hw, cy - hh, cz + hd);
        Point p2 = new Point(cx + hw, cy - hh, cz + hd);
        Point p3 = new Point(cx + hw, cy + hh, cz + hd);
        Point p4 = new Point(cx - hw, cy + hh, cz + hd);
        Point p5 = new Point(cx - hw, cy - hh, cz - hd);
        Point p6 = new Point(cx + hw, cy - hh, cz - hd);
        Point p7 = new Point(cx + hw, cy + hh, cz - hd);
        Point p8 = new Point(cx - hw, cy + hh, cz - hd);

        scene.geometries.add(new Polygon(p1, p2, p3, p4).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Polygon(p6, p5, p8, p7).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Polygon(p4, p3, p7, p8).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Polygon(p1, p5, p6, p2).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Polygon(p2, p6, p7, p3).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Polygon(p5, p1, p4, p8).setEmission(em).setMaterial(mat));
    }

    /**
     * Helper method to create a square-based pyramid using 4 Triangles and 1
     * Polygon.
     */
    @SuppressWarnings("SameParameterValue")
    private void addPyramid(Scene scene, double cx, double cy, double cz, double size, Material mat, Color em) {
        double hs = size / 2;
        Point base1 = new Point(cx - hs, cy, cz + hs);
        Point base2 = new Point(cx + hs, cy, cz + hs);
        Point base3 = new Point(cx + hs, cy, cz - hs);
        Point base4 = new Point(cx - hs, cy, cz - hs);
        Point apex = new Point(cx, cy + size, cz);

        // Base
        scene.geometries.add(new Polygon(base1, base4, base3, base2).setEmission(em).setMaterial(mat));
        // Sides
        scene.geometries.add(new Triangle(base1, base2, apex).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Triangle(base2, base3, apex).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Triangle(base3, base4, apex).setEmission(em).setMaterial(mat));
        scene.geometries.add(new Triangle(base4, base1, apex).setEmission(em).setMaterial(mat));
    }

    @Test
    void testKaleidoscopeOrbit() {
        Scene scene = new Scene("Kaleidoscope Orbit");
        scene.setBackground(new Color(10, 5, 15));
        scene.setAmbientLight(new AmbientLight(new Color(15, 10, 20)));

        // Core Materials
        Material glassMat = new Material().setKD(0.0).setKS(0.8).setShininess(150).setKT(0.9);

        // Vibrant Object Materials
        Material rubyMat = new Material().setKD(new Double3(0.8, 0.1, 0.2)).setKS(0.6).setShininess(100).setKR(0.1);
        Material sapphireMat = new Material().setKD(new Double3(0.1, 0.3, 0.9)).setKS(0.6).setShininess(100).setKR(0.2);
        Material emeraldMat = new Material().setKD(new Double3(0.1, 0.8, 0.3)).setKS(0.6).setShininess(100).setKT(0.4);
        Material goldMat = new Material().setKD(new Double3(0.8, 0.6, 0.1)).setKS(0.8).setShininess(80).setKR(0.5);
        Material platMat = new Material().setKD(new Double3(0.3, 0.3, 0.35)).setKS(0.2).setShininess(30);

        // 1. Floor (Checkered to show off 3D perspective)
        Material floorMatDark = new Material().setKD(new Double3(0.15, 0.15, 0.2)).setKS(0.3).setShininess(40)
                .setKR(0.15);
        Material floorMatLight = new Material().setKD(new Double3(0.3, 0.3, 0.35)).setKS(0.3).setShininess(40)
                .setKR(0.15);

        int tile = 100;
        for (int x = -1000; x < 1000; x += tile) {
            for (int z = -1000; z < 1000; z += tile) {
                int mapX = (int) Math.floor(x / (double) tile);
                int mapZ = (int) Math.floor(z / (double) tile);
                Material mat = (Math.abs(mapX + mapZ) % 2 == 0) ? floorMatDark : floorMatLight;

                Point p1 = new Point(x, 0, z + tile);
                Point p2 = new Point(x + tile, 0, z + tile);
                Point p3 = new Point(x + tile, 0, z);
                Point p4 = new Point(x, 0, z);
                scene.geometries.add(new Polygon(p1, p2, p3, p4).setEmission(Color.BLACK).setMaterial(mat));
            }
        }

        // 3. Stepped Pedestal
        addBox(scene, 0, 2.5, -250, 120, 5, 120, platMat, Color.BLACK);
        addBox(scene, 0, 7.5, -250, 100, 5, 100, platMat, Color.BLACK);
        addBox(scene, 0, 12.5, -250, 80, 5, 80, platMat, Color.BLACK);

        // 4. Centerpiece (Glass Sphere with glowing core)
        scene.geometries.add(
                new Sphere(new Point(0, 75, -250), 60).setEmission(Color.BLACK).setMaterial(glassMat),
                // Glowing core (KT=1.0 ensures light from the PointLight inside can escape
                // without shadows)
                new Sphere(new Point(0, 75, -250), 15).setEmission(new Color(250, 120, 40))
                        .setMaterial(new Material().setKD(0.0).setKT(1.0)));

        // 5. Floating Orbiting Objects
        scene.geometries.add(
                new Sphere(new Point(120, 40, -120), 20).setEmission(Color.BLACK).setMaterial(rubyMat),
                new Sphere(new Point(-140, 90, -180), 25).setEmission(Color.BLACK).setMaterial(sapphireMat));
        addBox(scene, 20, 175, -280, 30, 30, 30, emeraldMat, Color.BLACK);

        addPyramid(scene, 120, 0, -380, 40, goldMat, Color.BLACK);
        addPyramid(scene, -120, 0, -350, 50, goldMat, Color.BLACK);

        // ==================== LIGHTING ====================

        // Core Light (Radiates from the glowing sphere)
        scene.lights.add(new PointLight(new Color(300, 150, 50), new Point(0, 75, -250)).setKl(1E-4).setKq(2E-5));

        // Dramatic Colored Spotlights from above to give beautiful rim-lighting
        scene.lights.add(new SpotLight(new Color(150, 250, 250), new Point(200, 300, -50), new Vector(-2, -2, -2))
                .setKl(1E-5).setKq(1E-7).setNarrowBeam(2));
        scene.lights.add(new SpotLight(new Color(250, 100, 250), new Point(-200, 300, -50), new Vector(2, -2, -2))
                .setKl(1E-5).setKq(1E-7).setNarrowBeam(2));

        // Gentle Fill Light
        scene.lights.add(new DirectionalLight(new Color(20, 20, 30), new Vector(0, -1, -1)));

        // ==================== CAMERA ====================

        Camera.getBuilder()
                // Moved to the right and higher up, looking diagonally at the center (0, 70,
                // -250)
                .setLocation(new Point(300, 200, 50))
                .setDirection(new Point(0, 70, -250), Vector.AXIS_Y)
                .setVpDistance(400).setVpSize(500, 300)
                .setResolution(1000, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("OriginalMasterpiece_3D");
    }
}
