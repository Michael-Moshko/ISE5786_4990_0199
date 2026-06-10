package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.*;
import lighting.*;
import primitives.*;
import scene.Scene;

/**
 * A highly structural, vibrant 3D scene showcasing physical space and
 * perspective.
 * Features a glowing core inside a glass sphere on a pedestal,
 * resting in a gallery-like room with checkered floors, tall pillars, and
 * colorful geometry.
 */
@SuppressWarnings("java:S109")
class ShowcaseGallerySceneTests {

    ShowcaseGallerySceneTests() {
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
    void test3DGalleryPerspective() {
        Scene scene = new Scene("3D Gallery Perspective");
        scene.setBackground(new Color(15, 10, 20)); // Dark, moody background
        scene.setAmbientLight(new AmbientLight(new Color(10, 10, 15)));

        // ==================== MATERIALS ====================

        Material glassMat = new Material().setKD(0.05).setKS(0.8).setShininess(200).setKT(0.85);
        Material platMat = new Material().setKD(new Double3(0.4, 0.4, 0.45)).setKS(0.5).setShininess(50).setKR(0.1);

        // Vibrant Object Materials (Using KD for color, NOT Emission)
        Material rubyMat = new Material().setKD(new Double3(0.8, 0.05, 0.1)).setKS(0.7).setShininess(150).setKR(0.1);
        Material sapphireMat = new Material().setKD(new Double3(0.1, 0.2, 0.9)).setKS(0.7).setShininess(150).setKR(0.1);
        Material emeraldMat = new Material().setKD(new Double3(0.05, 0.8, 0.2)).setKS(0.5).setShininess(100).setKT(0.3);
        Material goldMat = new Material().setKD(new Double3(0.9, 0.6, 0.1)).setKS(0.8).setShininess(100).setKR(0.4);
        Material wallMat = new Material().setKD(new Double3(0.6, 0.6, 0.6)).setKS(0.1).setShininess(10);

        // ==================== ENVIRONMENT ====================

        // 1. The Checkered Floor (Highly reflective)
        Material floorMatDark = new Material().setKD(new Double3(0.1, 0.1, 0.15)).setKS(0.5).setShininess(60)
                .setKR(0.35);
        Material floorMatLight = new Material().setKD(new Double3(0.6, 0.6, 0.65)).setKS(0.5).setShininess(60)
                .setKR(0.35);

        int tile = 80;
        for (int x = -800; x < 800; x += tile) {
            for (int z = -800; z < 400; z += tile) {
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

        // 2. Room Walls (Built with Box/Polygons to give thickness and capture shadows)
        // Back Wall (-Z)
        addBox(scene, 0, 100, -700, 1400, 200, 20, wallMat, Color.BLACK);
        // Left Wall (-X)
        addBox(scene, -600, 100, -200, 20, 200, 1000, wallMat, Color.BLACK);

        // 3. Grand Pillars along the back wall
        addBox(scene, -300, 80, -650, 40, 160, 40, platMat, Color.BLACK);
        addBox(scene, 0, 80, -650, 40, 160, 40, platMat, Color.BLACK);
        addBox(scene, 300, 80, -650, 40, 160, 40, platMat, Color.BLACK);

        // ==================== OBJECTS (Calculated to rest exactly on surfaces)
        // ====================

        // 4. Stepped Pedestal (Center at X=0, Z=-250)
        // Heights are 5. Centers at 2.5, 7.5, 12.5. Total height = 15.
        addBox(scene, 0, 2.5, -250, 120, 5, 120, platMat, Color.BLACK);
        addBox(scene, 0, 7.5, -250, 100, 5, 100, platMat, Color.BLACK);
        addBox(scene, 0, 12.5, -250, 80, 5, 80, platMat, Color.BLACK);

        // 5. Centerpiece (Glass Sphere)
        // Pedestal top is at Y=15. Sphere radius is 60. Center must be 15 + 60 = 75.
        scene.geometries.add(
                new Sphere(new Point(0, 75, -250), 60).setEmission(Color.BLACK).setMaterial(glassMat),
                // Glowing core inside the glass sphere
                new Sphere(new Point(0, 75, -250), 15).setEmission(new Color(250, 120, 40))
                        .setMaterial(new Material().setKD(0.0).setKT(1.0)));

        // 6. Vibrant Geometries (Spread out, resting exactly on Y=0)
        // Ruby Sphere: radius 22 -> Y=22
        scene.geometries.add(new Sphere(new Point(180, 22, -100), 22).setEmission(Color.BLACK).setMaterial(rubyMat));

        // Sapphire Sphere: radius 28 -> Y=28
        scene.geometries
                .add(new Sphere(new Point(-180, 28, -180), 28).setEmission(Color.BLACK).setMaterial(sapphireMat));

        // Emerald Box: height 40 -> Y=20
        addBox(scene, 100, 20, -380, 40, 40, 40, emeraldMat, Color.BLACK);

        // Gold Pyramids: Helper places base exactly at cy (Y=0)
        addPyramid(scene, -220, 0, -380, 50, goldMat, Color.BLACK);
        addPyramid(scene, 250, 0, -280, 45, goldMat, Color.BLACK);

        // ==================== LIGHTING ====================

        // Core Light (Radiates from the glowing sphere, throws beautiful colored
        // shadows)
        scene.lights.add(new PointLight(new Color(400, 200, 100), new Point(0, 75, -250)).setKl(1E-4).setKq(2E-5));

        // Dramatic Spotlights (Proper attenuation applied so colors don't wash out)
        scene.lights.add(new SpotLight(new Color(250, 250, 300), new Point(200, 400, 100), new Vector(-1, -1.5, -1.5))
                .setKl(1E-4).setKq(2E-5).setNarrowBeam(1));

        scene.lights.add(new SpotLight(new Color(300, 150, 300), new Point(-300, 350, 50), new Vector(1, -1.2, -1.5))
                .setKl(1E-4).setKq(2E-5).setNarrowBeam(1));

        // Fill Light to ensure dark shadows aren't pitch black
        scene.lights.add(new DirectionalLight(new Color(25, 25, 30), new Vector(0.5, -1, -1)));

        // ==================== CAMERA ====================

        Camera.getBuilder()
                // Elevated view, off to the right and pushed back
                .setLocation(new Point(350, 250, 150))
                // Looking diagonally downwards towards the pedestal
                .setDirection(new Point(0, 50, -250), Vector.AXIS_Y)
                .setVpDistance(450)
                .setVpSize(500, 300)
                .setResolution(1000, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("GalleryShowcase_3D");
    }
}
