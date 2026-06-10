package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.*;
import lighting.*;
import primitives.*;
import scene.Scene;

/**
 * These tests generate scenes that closely match the two reference images provided.
 * Re-designed to fix exposure issues (using kD instead of Emission for color)
 * and missing elements (using Boxes instead of unsupported Tube/Cylinder intersections).
 */
@SuppressWarnings("java:S109")
class ReferenceScenesTests {

    ReferenceScenesTests() { /* required by JavaDoc */ }

    /**
     * Helper method to create an axis-aligned box using 6 Polygons.
     */
    private void addBox(Scene scene, double cx, double cy, double cz, double w, double h, double d, Material mat) {
        double hw = w / 2;
        double hh = h / 2;
        double hd = d / 2;

        Point p1 = new Point(cx - hw, cy - hh, cz + hd);
        Point p2 = new Point(cx + hw, cy - hh, cz + hd);
        Point p3 = new Point(cx + hw, cy + hh, cz + hd);
        Point p4 = new Point(cx - hw, cy + hh, cz + hd);

        Point p5 = new Point(cx - hw, cy - hh, cz - hd);
        Point p6 = new Point(cx + hw, cy - hh, cz - hd);
        Point p7 = new Point(cx + hw, cy + hh, cz - hd);
        Point p8 = new Point(cx - hw, cy + hh, cz - hd);

        // Front (+Z)
        scene.geometries.add(new Polygon(p1, p2, p3, p4).setEmission(Color.BLACK).setMaterial(mat));
        // Back (-Z)
        scene.geometries.add(new Polygon(p6, p5, p8, p7).setEmission(Color.BLACK).setMaterial(mat));
        // Top (+Y)
        scene.geometries.add(new Polygon(p4, p3, p7, p8).setEmission(Color.BLACK).setMaterial(mat));
        // Bottom (-Y)
        scene.geometries.add(new Polygon(p1, p5, p6, p2).setEmission(Color.BLACK).setMaterial(mat));
        // Right (+X)
        scene.geometries.add(new Polygon(p2, p6, p7, p3).setEmission(Color.BLACK).setMaterial(mat));
        // Left (-X)
        scene.geometries.add(new Polygon(p5, p1, p4, p8).setEmission(Color.BLACK).setMaterial(mat));
    }

    /**
     * Helper method to create a glowing 6-pointed star on the back wall (Z = -799).
     */
    @SuppressWarnings("SameParameterValue")
    private void addStar(Scene scene, double cx, double cy, double cz, double size, Color color) {
        Material starMat = new Material().setKD(0.0);
        double w = size * 1.15;

        Point p1 = new Point(cx, cy + size, cz);
        Point p2 = new Point(cx - w/2, cy - size/2, cz);
        Point p3 = new Point(cx + w/2, cy - size/2, cz);
        scene.geometries.add(new Triangle(p2, p3, p1).setEmission(color).setMaterial(starMat));

        Point p4 = new Point(cx, cy - size, cz);
        Point p5 = new Point(cx - w/2, cy + size/2, cz);
        Point p6 = new Point(cx + w/2, cy + size/2, cz);
        scene.geometries.add(new Triangle(p6, p5, p4).setEmission(color).setMaterial(starMat));
    }

    @Test
    void testGridRoom() {
        Scene scene = new Scene("GridRoom");
        scene.setBackground(new Color(20, 20, 20));
        scene.setAmbientLight(new AmbientLight(new Color(30, 30, 30)));

        Material floorMat = new Material().setKD(new Double3(0.8, 0.8, 0.8)).setKS(0.1).setShininess(10).setKR(0.05);

        // Planes for the room
        scene.geometries.add(
            new Plane(new Point(0, 0, 0), new Vector(0, 1, 0)).setEmission(Color.BLACK).setMaterial(floorMat),
            new Plane(new Point(0, 0, -800), new Vector(0, 0, 1)).setEmission(Color.BLACK).setMaterial(floorMat),
            new Plane(new Point(-600, 0, 0), new Vector(1, 0, 0)).setEmission(Color.BLACK).setMaterial(floorMat)
        );

        // Grid lines (Using very thin boxes instead of Cylinders)
        Material gridMat = new Material().setKD(new Double3(0.05, 0.05, 0.05));

        // Floor Grid
        for(int i = -600; i <= 600; i += 50) {
            addBox(scene, i, 0.5, -400, 1.5, 1, 1600, gridMat); // Z lines
        }
        for(int i = -800; i <= 100; i += 50) {
            addBox(scene, 0, 0.5, i, 1200, 1, 1.5, gridMat); // X lines
        }
        // Back Wall Grid (Z = -799.5)
        for(int i = -600; i <= 600; i += 50) {
            addBox(scene, i, 200, -799.5, 1.5, 400, 1, gridMat); // Y lines
        }
        for(int i = 0; i <= 400; i += 50) {
            addBox(scene, 0, i, -799.5, 1200, 1.5, 1, gridMat); // X lines
        }
        // Left Wall Grid (X = -599.5)
        for(int i = -800; i <= 100; i += 50) {
            addBox(scene, -599.5, 200, i, 1, 400, 1.5, gridMat); // Y lines
        }
        for(int i = 0; i <= 400; i += 50) {
            addBox(scene, -599.5, i, -350, 1, 1.5, 900, gridMat); // Z lines
        }

        // Spheres Materials (Color is now entirely in KD to avoid overexposure)
        Material matteMat = new Material().setKD(new Double3(0.85, 0.85, 0.85)).setKS(0.1).setShininess(5);
        Material shinyGreenMat = new Material().setKD(new Double3(0.1, 0.8, 0.1)).setKS(0.6).setShininess(150).setKR(0.1);
        Material shinyBlueMat = new Material().setKD(new Double3(0.1, 0.2, 0.85)).setKS(0.6).setShininess(150).setKR(0.1);
        Material shinyRedMat = new Material().setKD(new Double3(0.8, 0.1, 0.1)).setKS(0.6).setShininess(150).setKR(0.1);
        Material mirrorMat = new Material().setKD(0.0).setKS(0.8).setShininess(100).setKR(0.9);
        Material glassMat = new Material().setKD(0.0).setKS(0.8).setShininess(300).setKT(0.9);

        // Big spheres
        scene.geometries.add(
            new Sphere(new Point(-150, 65, -350), 60).setEmission(Color.BLACK).setMaterial(matteMat),
            new Sphere(new Point(30, 65, -400), 60).setEmission(Color.BLACK).setMaterial(glassMat),
            new Sphere(new Point(200, 65, -350), 60).setEmission(Color.BLACK).setMaterial(mirrorMat)
        );

        // Platforms under spheres
        addBox(scene, -150, 2.5, -350, 100, 5, 100, matteMat);
        addBox(scene, 30, 2.5, -400, 100, 5, 100, matteMat);
        addBox(scene, 200, 2.5, -350, 100, 5, 100, matteMat);

        // Mid spheres
        scene.geometries.add(
            new Sphere(new Point(-250, 35, -200), 30).setEmission(Color.BLACK).setMaterial(glassMat),
            new Sphere(new Point(-100, 45, -250), 40).setEmission(Color.BLACK).setMaterial(shinyBlueMat),
            new Sphere(new Point(70, 40, -220), 35).setEmission(Color.BLACK).setMaterial(shinyGreenMat),
            new Sphere(new Point(260, 40, -180), 35).setEmission(Color.BLACK).setMaterial(shinyRedMat)
        );

        // Front boxes
        Material glassBoxMat = new Material().setKD(0.0).setKS(0.8).setShininess(300).setKT(0.8);
        Material purpleMat = new Material().setKD(new Double3(0.6, 0.1, 0.8)).setKS(0.3).setShininess(50);
        Material cyanMat = new Material().setKD(new Double3(0.1, 0.8, 0.8)).setKS(0.3).setShininess(50);
        Material yellowGlassMat = new Material().setKD(new Double3(0.8, 0.8, 0.1)).setKS(0.6).setShininess(100).setKT(0.6);

        addBox(scene, 50, 25, -120, 45, 45, 45, glassBoxMat); // Glass box
        addBox(scene, -180, 15, -120, 20, 30, 20, purpleMat); // Purple box
        addBox(scene, -150, 10, -90, 40, 10, 20, cyanMat); // Cyan box
        addBox(scene, -100, 25, -140, 30, 40, 30, yellowGlassMat); // Yellow glass

        // Softened Lights so they don't blow out KD
        scene.lights.add(new SpotLight(new Color(250, 250, 250), new Point(300, 400, 100), new Vector(-1, -1, -1)).setKl(1E-5).setKq(1E-6));
        scene.lights.add(new DirectionalLight(new Color(40, 40, 50), new Vector(1, -0.5, -1)));

        // Camera
        Camera.getBuilder()
            .setLocation(new Point(0, 100, 150))
            .setDirection(new Point(0, 50, -200), Vector.AXIS_Y)
            .setVpDistance(500).setVpSize(500, 300)
            .setResolution(800, 480)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build().renderImage().writeToImage("image1_gridRoom");
    }

    @Test
    void testJengaAndBubbles() {
        Scene scene = new Scene("JengaBubbles");
        scene.setBackground(new Color(25, 15, 30));
        scene.setAmbientLight(new AmbientLight(new Color(20, 20, 30)));

        // Floor - Checkered Tiles
        Material floorMatDark = new Material().setKD(new Double3(0.2, 0.2, 0.25)).setKS(0.3).setShininess(40).setKR(0.2);
        Material floorMatLight = new Material().setKD(new Double3(0.4, 0.4, 0.45)).setKS(0.3).setShininess(40).setKR(0.2);

        int tile = 80;
        for(int x = -1600; x < 1600; x += tile) {
            for(int z = -2000; z < 400; z += tile) {
                int mapX = (int)Math.floor(x / (double)tile);
                int mapZ = (int)Math.floor(z / (double)tile);
                Material mat = (Math.abs(mapX + mapZ) % 2 == 0) ? floorMatDark : floorMatLight;

                Point p1 = new Point(x, 0, z+tile);
                Point p2 = new Point(x + tile, 0, z+tile);
                Point p3 = new Point(x + tile, 0, z);
                Point p4 = new Point(x, 0, z);
                scene.geometries.add(new Polygon(p1, p2, p3, p4).setEmission(Color.BLACK).setMaterial(mat));
            }
        }

        // Walls
        Material wallMat = new Material().setKD(new Double3(0.5, 0.35, 0.6)).setKS(0.1).setShininess(5);
        scene.geometries.add(
            new Plane(new Point(0, 0, -800), new Vector(0, 0, 1)).setEmission(Color.BLACK).setMaterial(wallMat),
            new Plane(new Point(-400, 0, 0), new Vector(1, 0, 0)).setEmission(Color.BLACK).setMaterial(wallMat)
        );

        // Table (Center)
        Material woodMat = new Material().setKD(new Double3(0.65, 0.45, 0.25)).setKS(0.2).setShininess(20);
        addBox(scene, 0, 70, -300, 360, 6, 200, woodMat); // Top

        // Table Legs (Using Boxes since Cylinders may lack full intersection support)
        Material legMat = new Material().setKD(new Double3(0.1, 0.1, 0.1)).setKS(0.3).setShininess(30);
        addBox(scene, -160, 33.5, -220, 10, 67, 10, legMat);
        addBox(scene, 160, 33.5, -220, 10, 67, 10, legMat);
        addBox(scene, -160, 33.5, -380, 10, 67, 10, legMat);
        addBox(scene, 160, 33.5, -380, 10, 67, 10, legMat);

        // Jenga Tower 1 (Left, Orange/Wood)
        Material jengaOrange = new Material().setKD(new Double3(0.85, 0.55, 0.15)).setKS(0.1).setShininess(10);
        for (int level = 0; level < 12; level++) {
            double cy = 73 + 4 + level * 8;
            if (level % 2 == 0) {
                addBox(scene, -120 - 15, cy, -300, 14, 8, 45, jengaOrange);
                addBox(scene, -120,      cy, -300, 14, 8, 45, jengaOrange);
                addBox(scene, -120 + 15, cy, -300, 14, 8, 45, jengaOrange);
            } else {
                addBox(scene, -120, cy, -300 - 15, 45, 8, 14, jengaOrange);
                addBox(scene, -120, cy, -300,      45, 8, 14, jengaOrange);
                addBox(scene, -120, cy, -300 + 15, 45, 8, 14, jengaOrange);
            }
        }

        // Jenga Tower 2 (Right, Blue & Green)
        Material jengaBlue = new Material().setKD(new Double3(0.15, 0.4, 0.8)).setKS(0.1).setShininess(10);
        Material jengaGreen = new Material().setKD(new Double3(0.15, 0.7, 0.3)).setKS(0.1).setShininess(10);
        for (int level = 0; level < 10; level++) {
            double cy = 73 + 4 + level * 8;
            Material levelMat = (level % 3 == 0) ? jengaGreen : jengaBlue;
            if (level % 2 == 0) {
                addBox(scene, 100 - 15, cy, -250, 14, 8, 45, levelMat);
                addBox(scene, 100,      cy, -250, 14, 8, 45, levelMat);
                addBox(scene, 100 + 15, cy, -250, 14, 8, 45, levelMat);
            } else {
                addBox(scene, 100, cy, -250 - 15, 45, 8, 14, levelMat);
                addBox(scene, 100, cy, -250,      45, 8, 14, levelMat);
                addBox(scene, 100, cy, -250 + 15, 45, 8, 14, levelMat);
            }
        }

        // Glass Bubble
        Material glassMat = new Material().setKD(0.0).setKS(0.4).setShininess(80).setKT(0.85);
        Material glowingRedMat = new Material().setKD(new Double3(0.8, 0.1, 0.1)).setKS(0.6).setShininess(100);
        scene.geometries.add(
            new Sphere(new Point(-20, 95, -260), 22).setEmission(Color.BLACK).setMaterial(glassMat),
            new Sphere(new Point(-20, 95, -260), 8).setEmission(new Color(150, 20, 20)).setMaterial(glowingRedMat)
        );

        // Small scattered items
        Material woodCyan = new Material().setKD(new Double3(0.1, 0.8, 0.9)).setKS(0.2).setShininess(20);
        Material woodMagenta = new Material().setKD(new Double3(0.8, 0.1, 0.8)).setKS(0.2).setShininess(20);
        Material woodGreen = new Material().setKD(new Double3(0.4, 0.8, 0.4)).setKS(0.2).setShininess(20);

        scene.geometries.add(
            new Sphere(new Point(-60, 78, -200), 5).setEmission(Color.BLACK).setMaterial(woodCyan),
            new Sphere(new Point(20, 78, -220), 5).setEmission(Color.BLACK).setMaterial(woodMagenta)
        );
        addBox(scene, -50, 83, -300, 6, 20, 6, woodGreen); // Instead of small cylinder

        // Wall Stars (Using actual Emission so they glow)
        addStar(scene, -300, 300, -799, 15, new Color(250, 50, 250));
        addStar(scene, -150, 280, -799, 10, new Color(50, 250, 250));
        addStar(scene, -50, 290, -799, 12, new Color(50, 150, 250));
        addStar(scene, 50, 270, -799, 10, new Color(200, 50, 250));
        addStar(scene, 180, 310, -799, 12, new Color(50, 250, 250));

        // Softened Lights
        scene.lights.add(new SpotLight(new Color(300, 250, 200), new Point(0, 400, -100), new Vector(0, -1, -0.5)).setKl(5E-5).setKq(5E-7).setNarrowBeam(2));
        scene.lights.add(new PointLight(new Color(100, 80, 120), new Point(0, 250, -600)).setKl(5E-5).setKq(1E-6));
        scene.lights.add(new DirectionalLight(new Color(25, 25, 30), new Vector(-1, -0.5, -1)));

        // Camera
        Camera.getBuilder()
            .setLocation(new Point(0, 180, 150))
            .setDirection(new Point(0, 70, -300), Vector.AXIS_Y)
            .setVpDistance(500).setVpSize(500, 300)
            .setResolution(800, 480)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build().renderImage().writeToImage("image2_jengaTable");
    }
}
