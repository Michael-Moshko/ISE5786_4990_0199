package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.*;
import lighting.*;
import primitives.*;
import scene.Scene;

/**
 * A grand hall scene with pillars, checkered marble floor, and vibrant geometric objects.
 * Camera is positioned high and to the side for a dramatic 3D perspective.
 */
@SuppressWarnings("java:S109")
class UpgradedSceneTests {

    UpgradedSceneTests() { /* required by JavaDoc */ }

    /** Axis-aligned box from 6 Polygons. */
    @SuppressWarnings("SameParameterValue")
    private void addBox(Scene scene, double cx, double cy, double cz,
                        double w, double h, double d, Material mat, Color em) {
        double hw = w/2, hh = h/2, hd = d/2;
        Point p1 = new Point(cx-hw, cy-hh, cz+hd); Point p2 = new Point(cx+hw, cy-hh, cz+hd);
        Point p3 = new Point(cx+hw, cy+hh, cz+hd); Point p4 = new Point(cx-hw, cy+hh, cz+hd);
        Point p5 = new Point(cx-hw, cy-hh, cz-hd); Point p6 = new Point(cx+hw, cy-hh, cz-hd);
        Point p7 = new Point(cx+hw, cy+hh, cz-hd); Point p8 = new Point(cx-hw, cy+hh, cz-hd);
        scene.geometries.add(
            new Polygon(p1,p2,p3,p4).setEmission(em).setMaterial(mat), // front
            new Polygon(p6,p5,p8,p7).setEmission(em).setMaterial(mat), // back
            new Polygon(p4,p3,p7,p8).setEmission(em).setMaterial(mat), // top
            new Polygon(p1,p5,p6,p2).setEmission(em).setMaterial(mat), // bottom
            new Polygon(p2,p6,p7,p3).setEmission(em).setMaterial(mat), // right
            new Polygon(p5,p1,p4,p8).setEmission(em).setMaterial(mat)  // left
        );
    }

    /** Square-based pyramid from 4 Triangles + 1 base Polygon. Base sits on Y = 0. */
    private void addPyramid(Scene scene, double cx, double cz,
                             double size, Material mat) {
        double hs = size/2;
        Point b1 = new Point(cx-hs, 0, cz+hs); Point b2 = new Point(cx+hs, 0, cz+hs);
        Point b3 = new Point(cx+hs, 0, cz-hs); Point b4 = new Point(cx-hs, 0, cz-hs);
        Point apex = new Point(cx, size, cz);
        scene.geometries.add(
            new Polygon(b1,b4,b3,b2).setEmission(Color.BLACK).setMaterial(mat),
            new Triangle(b1,b2,apex).setEmission(Color.BLACK).setMaterial(mat),
            new Triangle(b2,b3,apex).setEmission(Color.BLACK).setMaterial(mat),
            new Triangle(b3,b4,apex).setEmission(Color.BLACK).setMaterial(mat),
            new Triangle(b4,b1,apex).setEmission(Color.BLACK).setMaterial(mat)
        );
    }

    /**
     * A pillar built as a tall box (shaft 28 wide, 310 tall) with a capital on top.
     * cx/cz = base centre coordinates.
     */
    private void addPillar(Scene scene, double cx, double cz,
                            Material shaftMat, Material capMat) {
        final double shaftW = 28;
        final double shaftH = 310;
        // Shaft
        addBox(scene, cx, shaftH/2, cz, shaftW, shaftH, shaftW, shaftMat, Color.BLACK);
        // Capital (wider, flat box on top)
        addBox(scene, cx, shaftH + 5, cz, shaftW*1.6, 10, shaftW*1.6, capMat, Color.BLACK);
        // Base plinth
        addBox(scene, cx, 5, cz, shaftW*1.4, 10, shaftW*1.4, capMat, Color.BLACK);
    }

    @Test
    void testGrandHallScene() {

        Scene scene = new Scene("Grand Hall");
        // Deep indigo sky — visible through the open top of the hall
        scene.setBackground(new Color(8, 5, 22));
        scene.setAmbientLight(new AmbientLight(new Color(18, 14, 28)));

        // ── MATERIALS ────────────────────────────────────────────────────────

        // Floor tiles  (moderate reflection, no transmission)
        Material tileDark  = new Material()
            .setKD(new Double3(0.10, 0.08, 0.18)).setKS(0.35).setShininess(50).setKR(0.18);
        Material tileLight = new Material()
            .setKD(new Double3(0.55, 0.52, 0.65)).setKS(0.35).setShininess(50).setKR(0.12);

        // Pillar stone — cool grey-blue
        Material stoneMat  = new Material()
            .setKD(new Double3(0.38, 0.36, 0.45)).setKS(0.25).setShininess(30).setKR(0.08);
        Material capMat    = new Material()
            .setKD(new Double3(0.50, 0.48, 0.58)).setKS(0.20).setShininess(25).setKR(0.06);

        // Stepped pedestal — dark platinum
        Material platMat   = new Material()
            .setKD(new Double3(0.28, 0.27, 0.33)).setKS(0.40).setShininess(60).setKR(0.20);

        // Glass sphere
        Material glassMat  = new Material()
            .setKD(0.0).setKS(0.9).setShininess(200).setKT(0.88).setKR(0.05);

        // Gems & metals
        Material rubyMat   = new Material()
            .setKD(new Double3(0.85, 0.08, 0.15)).setKS(0.70).setShininess(120).setKR(0.12);
        Material sapphMat  = new Material()
            .setKD(new Double3(0.08, 0.22, 0.92)).setKS(0.70).setShininess(120).setKR(0.20);
        Material emerMat   = new Material()
            .setKD(new Double3(0.05, 0.80, 0.25)).setKS(0.65).setShininess(110).setKT(0.35).setKR(0.10);
        Material goldMat   = new Material()
            .setKD(new Double3(0.90, 0.68, 0.05)).setKS(0.85).setShininess(90).setKR(0.55);
        Material amethMat  = new Material()
            .setKD(new Double3(0.60, 0.10, 0.85)).setKS(0.65).setShininess(100).setKT(0.40).setKR(0.15);
        Material coralMat  = new Material()
            .setKD(new Double3(0.95, 0.40, 0.20)).setKS(0.55).setShininess(80);
        Material iceMat    = new Material()
            .setKD(new Double3(0.72, 0.88, 1.00)).setKS(0.80).setShininess(160).setKT(0.70).setKR(0.10);

        // ── CHECKERED MARBLE FLOOR ────────────────────────────────────────────
        int tile = 80;
        for (int x = -600; x < 600; x += tile) {
            for (int z = -600; z < 200; z += tile) {
                int mx = (int) Math.floor(x / (double) tile);
                int mz = (int) Math.floor(z / (double) tile);
                Material fm = ((Math.abs(mx + mz) % 2) == 0) ? tileDark : tileLight;
                scene.geometries.add(
                    new Polygon(
                        new Point(x,       0, z+tile),
                        new Point(x+tile,  0, z+tile),
                        new Point(x+tile,  0, z),
                        new Point(x,       0, z)
                    ).setEmission(Color.BLACK).setMaterial(fm)
                );
            }
        }

        // ── SIDE WALLS & BACK WALL ─────────────────────────────────────────
        Material sideWallMat = new Material()
            .setKD(new Double3(0.18, 0.14, 0.24)).setKS(0.08).setShininess(12).setKR(0.03);

        // The entire back wall is a high-quality mirror to reflect the scene.
        // KD = 0 removes diffuse color, KR = 0.85 gives a clean reflection.
        Material backWallMirror = new Material()
            .setKD(0.0).setKS(0.8).setShininess(300).setKR(0.85);

        // Back wall — mirror
        scene.geometries.add(
            new Polygon(
                new Point(-600, 0,   -600),
                new Point( 600, 0,   -600),
                new Point( 600, 420, -600),
                new Point(-600, 420, -600)
            ).setEmission(Color.BLACK).setMaterial(backWallMirror)
        );

        // Left wall
        scene.geometries.add(
            new Polygon(
                new Point(-600, 0,  200),
                new Point(-600, 0, -600),
                new Point(-600, 420, -600),
                new Point(-600, 420, 200)
            ).setEmission(Color.BLACK).setMaterial(sideWallMat)
        );

        // Right wall — mirror
        scene.geometries.add(
            new Polygon(
                new Point(600, 0, -600),
                new Point(600, 0,  200),
                new Point(600, 420, 200),
                new Point(600, 420, -600)
            ).setEmission(Color.BLACK).setMaterial(backWallMirror)
        );

        // ── CEILING ────────────────────────────────────────────────────────────
        Material ceilMat = new Material()
            .setKD(new Double3(0.12, 0.10, 0.20)).setKS(0.10).setShininess(10);
        scene.geometries.add(
            new Polygon(
                new Point(-600, 420,  200),
                new Point( 600, 420,  200),
                new Point( 600, 420, -600),
                new Point(-600, 420, -600)
            ).setEmission(Color.BLACK).setMaterial(ceilMat)
        );

        // ── PILLARS ───────────────────────────────────────────────────────────
        // Four pairs: left & right, near & far
        double[] pillarZ = {-120, -400};
        double[] pillarX = {-320, 320};
        for (double pz : pillarZ) {
            for (double px : pillarX) {
                addPillar(scene, px, pz, stoneMat, capMat);
            }
        }

        // ── STEPPED PEDESTAL (centre of hall) ────────────────────────────────
        addBox(scene,  0,  3, -260, 130,  6, 130, platMat, Color.BLACK);
        addBox(scene,  0,  9, -260, 108,  6, 108, platMat, Color.BLACK);
        addBox(scene,  0, 15, -260,  88,  6,  88, platMat, Color.BLACK);

        // ── CENTERPIECE: glass sphere with glowing core ──────────────────────
        scene.geometries.add(
            new Sphere(new Point(0, 80, -260), 62)
                .setEmission(Color.BLACK).setMaterial(glassMat),
            new Sphere(new Point(0, 80, -260), 16)
                .setEmission(new Color(255, 130, 40))
                .setMaterial(new Material().setKD(0.0).setKT(1.0))
        );

        // ── FOREGROUND OBJECTS (close to camera, spread in X & Z) ────────────
        // Ruby sphere — front-left
        // FIX: Pushing the sphere slightly "into" the floor (Y=28 -> Y=27.5) to ground it perfectly.
        scene.geometries.add(
            new Sphere(new Point(-200, 27.5, -80), 28)
                .setEmission(Color.BLACK).setMaterial(rubyMat)
        );
        // Ice sphere — front-right
        // FIX: Sinking this sphere slightly (Y=22 -> Y=21.5) to fix the gap artifact.
        scene.geometries.add(
            new Sphere(new Point(190, 21.5, -60), 22)
                .setEmission(Color.BLACK).setMaterial(iceMat)
        );

        // ── MID-GROUND OBJECTS ────────────────────────────────────────────────
        // Sapphire sphere — mid-left
        scene.geometries.add(
            new Sphere(new Point(-260, 34, -220), 34)
                .setEmission(Color.BLACK).setMaterial(sapphMat)
        );
        // Emerald sphere — mid-right, slightly elevated (floating)
        scene.geometries.add(
            new Sphere(new Point(240, 60, -200), 28)
                .setEmission(Color.BLACK).setMaterial(emerMat)
        );
        // Amethyst sphere — just right of centre, mid
        // FIX: Grounded and moved slightly away from the gold pyramid to prevent them touching visually.
        scene.geometries.add(
            new Sphere(new Point(100, 25.5, -290), 26)
                .setEmission(Color.BLACK).setMaterial(amethMat)
        );

        // Gold pyramids — flanking the pedestal
        addPyramid(scene, -140, -370, 50, goldMat);
        addPyramid(scene,  155, -340, 44, goldMat);

        // Coral pyramid — far-left background
        addPyramid(scene, -380, -480, 38, coralMat);

        // Emerald box — right background, like a floating cube
        addBox(scene, 310, 55, -420, 44, 44, 44, emerMat, Color.BLACK);

        // Sapphire small box — left foreground, low to floor
        addBox(scene, -100, 12, -130, 24, 24, 24, sapphMat, Color.BLACK);

        // Gold decorative boxes on pedestal corners
        addBox(scene, -50, 22, -235, 14, 14, 14, goldMat, Color.BLACK);
        addBox(scene,  50, 22, -235, 14, 14, 14, goldMat, Color.BLACK);
        addBox(scene, -50, 22, -285, 14, 14, 14, goldMat, Color.BLACK);
        addBox(scene,  50, 22, -285, 14, 14, 14, goldMat, Color.BLACK);

        // ── CYLINDERS ─────────────────────────────────────────────────────────

        // Metallic silver upright cylinder — right side, standing on the floor.
        // Axis points straight up (+Y). Base centre at floor level (Y=0).
        Material silverMat = new Material()
            .setKD(new Double3(0.55, 0.55, 0.60)).setKS(0.85).setShininess(200).setKR(0.45);
        scene.geometries.add(
            new Cylinder(18, new Ray(new Point(260, 0, -120), new Vector(0, 1, 0)), 90)
                .setEmission(Color.BLACK).setMaterial(silverMat)
        );

        // Slanted turquoise cylinder — leaning to the side in the left background.
        // The lecturer specifically requested one slanted (non-vertical) cylinder.
        // The axis direction (0.35, 1, -0.1) makes it lean rightward and slightly back.
        Material turqMat = new Material()
            .setKD(new Double3(0.05, 0.70, 0.65)).setKS(0.65).setShininess(120).setKR(0.15);
        scene.geometries.add(
            new Cylinder(14, new Ray(new Point(-220, 0, -150), new Vector(0.35, 1, -0.1)), 100)
                .setEmission(Color.BLACK).setMaterial(turqMat)
        );

        // ── LIGHTING ──────────────────────────────────────────────────────────

        // 1. Core orb light — warm orange radiating outward from the glass sphere
        scene.lights.add(
            new PointLight(new Color(280, 140, 50), new Point(0, 80, -260))
                .setKl(8E-5).setKq(1.5E-5)
        );

        // 2. Cyan spotlight from upper-left — gives cool rim-lighting on right sides
        scene.lights.add(
            new SpotLight(
                new Color(80, 220, 255),
                new Point(-350, 380, 100),
                new Vector(1, -1.8, -2.5)
            ).setKl(6E-6).setKq(5E-8).setNarrowBeam(3)
        );

        // 3. Magenta spotlight from upper-right — warm dramatic fill from opposite side
        scene.lights.add(
            new SpotLight(
                new Color(255, 80, 200),
                new Point(150, 300, 200),
                new Vector(-0.8, -1.5, -3.0)
            ).setKl(8E-6).setKq(6E-8).setNarrowBeam(5)
        );

        // 4. Soft golden fill from directly above the pedestal
        scene.lights.add(
            new SpotLight(
                new Color(200, 170, 80),
                new Point(0, 400, -260),
                new Vector(0, -1, 0)
            ).setKl(3E-5).setKq(2E-7).setNarrowBeam(5)
        );

        // 5. Cool ambient directional — fills in dark shadow areas slightly
        scene.lights.add(
            new DirectionalLight(new Color(12, 10, 25), new Vector(0.3, -1, -0.5))
        );

        // 6. Warm point light near the gold pyramids (right side)
        scene.lights.add(
            new PointLight(new Color(180, 130, 30), new Point(160, 100, -360))
                .setKl(2E-4).setKq(4E-6)
        );

        // ── CAMERA ────────────────────────────────────────────────────────────
        Camera.getBuilder()
            .setLocation(new Point(320, 220, 80))
            .setDirection(new Point(0, 60, -260), Vector.AXIS_Y)
            .setVpDistance(420)
            .setVpSize(500, 300)
            .setResolution(1000, 600)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("GrandHall_Scene_GroundedSpheres");
    }
}
