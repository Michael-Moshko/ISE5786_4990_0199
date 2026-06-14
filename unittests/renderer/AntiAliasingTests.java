package renderer;

import geometries.impl.*;
import lighting.*;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

/**
 * Demonstration tests for the anti-aliasing improvement.
 * <p>
 * Both tests render the same Grand Hall scene. The first test uses a single
 * ray per pixel (anti-aliasing off). The second test uses 81 rays per pixel
 * in a 9×9 grid (anti-aliasing on). Comparing the two output images clearly
 * shows the edge-smoothing effect on sphere silhouettes, curved cylinder
 * outlines, pillar edges, and diagonal floor tile boundaries.
 * </p>
 */
@SuppressWarnings("java:S109")
class AntiAliasingTests {

    AntiAliasingTests() { /* required by JavaDoc */ }

    // -----------------------------------------------------------------------
    // Scene builder — Grand Hall (same scene used for both tests)
    // -----------------------------------------------------------------------

    /** Builds a box from 6 polygons and adds it to the scene. */
    @SuppressWarnings("SameParameterValue")
    private void addBox(Scene scene, double cx, double cy, double cz,
                        double w, double h, double d, Material mat, Color em) {
        double hw = w / 2, hh = h / 2, hd = d / 2;
        Point p1 = new Point(cx - hw, cy - hh, cz + hd);
        Point p2 = new Point(cx + hw, cy - hh, cz + hd);
        Point p3 = new Point(cx + hw, cy + hh, cz + hd);
        Point p4 = new Point(cx - hw, cy + hh, cz + hd);
        Point p5 = new Point(cx - hw, cy - hh, cz - hd);
        Point p6 = new Point(cx + hw, cy - hh, cz - hd);
        Point p7 = new Point(cx + hw, cy + hh, cz - hd);
        Point p8 = new Point(cx - hw, cy + hh, cz - hd);
        scene.geometries.add(
                new Polygon(p1, p2, p3, p4).setEmission(em).setMaterial(mat),
                new Polygon(p6, p5, p8, p7).setEmission(em).setMaterial(mat),
                new Polygon(p4, p3, p7, p8).setEmission(em).setMaterial(mat),
                new Polygon(p1, p5, p6, p2).setEmission(em).setMaterial(mat),
                new Polygon(p2, p6, p7, p3).setEmission(em).setMaterial(mat),
                new Polygon(p5, p1, p4, p8).setEmission(em).setMaterial(mat)
        );
    }

    /** Builds a square-based pyramid and adds it to the scene. */
    private void addPyramid(Scene scene, double cx, double cz,
                            double size, Material mat) {
        double hs = size / 2;
        Point b1 = new Point(cx - hs, 0, cz + hs);
        Point b2 = new Point(cx + hs, 0, cz + hs);
        Point b3 = new Point(cx + hs, 0, cz - hs);
        Point b4 = new Point(cx - hs, 0, cz - hs);
        Point apex = new Point(cx, size, cz);
        scene.geometries.add(
                new Polygon(b1, b4, b3, b2).setEmission(Color.BLACK).setMaterial(mat),
                new Triangle(b1, b2, apex).setEmission(Color.BLACK).setMaterial(mat),
                new Triangle(b2, b3, apex).setEmission(Color.BLACK).setMaterial(mat),
                new Triangle(b3, b4, apex).setEmission(Color.BLACK).setMaterial(mat),
                new Triangle(b4, b1, apex).setEmission(Color.BLACK).setMaterial(mat)
        );
    }

    /**
     * Builds a pillar (shaft + capital + base plinth) and adds it to the scene.
     */
    private void addPillar(Scene scene, double cx, double cz,
                           Material shaftMat, Material capMat) {
        final double shaftW = 28;
        final double shaftH = 310;
        addBox(scene, cx, shaftH / 2, cz, shaftW, shaftH, shaftW, shaftMat, Color.BLACK);
        addBox(scene, cx, shaftH + 5, cz, shaftW * 1.6, 10, shaftW * 1.6, capMat, Color.BLACK);
        addBox(scene, cx, 5, cz, shaftW * 1.4, 10, shaftW * 1.4, capMat, Color.BLACK);
    }

    /**
     * Builds and returns the Grand Hall scene.
     * <p>
     * The scene has 40+ geometries and 6 light sources. Sphere edges,
     * cylinder outlines, pillar edges, pyramid edges, and diagonal floor
     * tile boundaries all show clear aliasing without anti-aliasing.
     * </p>
     *
     * @return the fully configured Grand Hall scene
     */
    private Scene buildGrandHallScene() {
        Scene scene = new Scene("Grand Hall");
        scene.setBackground(new Color(8, 5, 22));
        scene.setAmbientLight(new AmbientLight(new Color(18, 14, 28)));

        // ── MATERIALS ────────────────────────────────────────────────────────
        Material tileDark  = new Material()
                .setKD(new Double3(0.10, 0.08, 0.18)).setKS(0.35).setShininess(50).setKR(0.18);
        Material tileLight = new Material()
                .setKD(new Double3(0.55, 0.52, 0.65)).setKS(0.35).setShininess(50).setKR(0.12);

        Material stoneMat  = new Material()
                .setKD(new Double3(0.38, 0.36, 0.45)).setKS(0.25).setShininess(30).setKR(0.08);
        Material capMat    = new Material()
                .setKD(new Double3(0.50, 0.48, 0.58)).setKS(0.20).setShininess(25).setKR(0.06);

        Material platMat   = new Material()
                .setKD(new Double3(0.28, 0.27, 0.33)).setKS(0.40).setShininess(60).setKR(0.20);

        Material glassMat  = new Material()
                .setKD(0.0).setKS(0.9).setShininess(200).setKT(0.88).setKR(0.05);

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
        Material silverMat = new Material()
                .setKD(new Double3(0.55, 0.55, 0.60)).setKS(0.85).setShininess(200).setKR(0.45);
        Material turqMat   = new Material()
                .setKD(new Double3(0.05, 0.70, 0.65)).setKS(0.65).setShininess(120).setKR(0.15);

        // ── CHECKERED MARBLE FLOOR ────────────────────────────────────────────
        int tile = 80;
        for (int x = -600; x < 600; x += tile) {
            for (int z = -600; z < 200; z += tile) {
                int mx = (int) Math.floor(x / (double) tile);
                int mz = (int) Math.floor(z / (double) tile);
                Material fm = ((Math.abs(mx + mz) % 2) == 0) ? tileDark : tileLight;
                scene.geometries.add(
                        new Polygon(
                                new Point(x,          0, z + tile),
                                new Point(x + tile,   0, z + tile),
                                new Point(x + tile,   0, z),
                                new Point(x,          0, z)
                        ).setEmission(Color.BLACK).setMaterial(fm)
                );
            }
        }

        // ── WALLS ─────────────────────────────────────────────────────────────
        Material sideWallMat  = new Material()
                .setKD(new Double3(0.18, 0.14, 0.24)).setKS(0.08).setShininess(12).setKR(0.03);
        Material backWallMirror = new Material()
                .setKD(0.0).setKS(0.8).setShininess(300).setKR(0.85);

        scene.geometries.add(
                new Polygon(new Point(-600, 0, -600), new Point(600, 0, -600),
                        new Point(600, 420, -600), new Point(-600, 420, -600))
                        .setEmission(Color.BLACK).setMaterial(backWallMirror),
                new Polygon(new Point(-600, 0, 200), new Point(-600, 0, -600),
                        new Point(-600, 420, -600), new Point(-600, 420, 200))
                        .setEmission(Color.BLACK).setMaterial(sideWallMat),
                new Polygon(new Point(600, 0, -600), new Point(600, 0, 200),
                        new Point(600, 420, 200), new Point(600, 420, -600))
                        .setEmission(Color.BLACK).setMaterial(backWallMirror)
        );

        // ── CEILING ────────────────────────────────────────────────────────────
        Material ceilMat = new Material()
                .setKD(new Double3(0.12, 0.10, 0.20)).setKS(0.10).setShininess(10);
        scene.geometries.add(
                new Polygon(new Point(-600, 420, 200), new Point(600, 420, 200),
                        new Point(600, 420, -600), new Point(-600, 420, -600))
                        .setEmission(Color.BLACK).setMaterial(ceilMat)
        );

        // ── PILLARS ───────────────────────────────────────────────────────────
        double[] pillarZ = {-120, -400};
        double[] pillarX = {-320, 320};
        for (double pz : pillarZ)
            for (double px : pillarX)
                addPillar(scene, px, pz, stoneMat, capMat);

        // ── STEPPED PEDESTAL ─────────────────────────────────────────────────
        addBox(scene,  0,  3, -260, 130,  6, 130, platMat, Color.BLACK);
        addBox(scene,  0,  9, -260, 108,  6, 108, platMat, Color.BLACK);
        addBox(scene,  0, 15, -260,  88,  6,  88, platMat, Color.BLACK);

        // ── CENTERPIECE: glass sphere with glowing core ───────────────────────
        scene.geometries.add(
                new Sphere(new Point(0, 80, -260), 62)
                        .setEmission(Color.BLACK).setMaterial(glassMat),
                new Sphere(new Point(0, 80, -260), 16)
                        .setEmission(new Color(255, 130, 40))
                        .setMaterial(new Material().setKD(0.0).setKT(1.0))
        );

        // ── FOREGROUND OBJECTS ────────────────────────────────────────────────
        scene.geometries.add(
                new Sphere(new Point(-200, 27.5, -80), 28)
                        .setEmission(Color.BLACK).setMaterial(rubyMat),
                new Sphere(new Point(190, 21.5, -60), 22)
                        .setEmission(Color.BLACK).setMaterial(iceMat)
        );

        // ── MID-GROUND OBJECTS ────────────────────────────────────────────────
        scene.geometries.add(
                new Sphere(new Point(-260, 34, -220), 34)
                        .setEmission(Color.BLACK).setMaterial(sapphMat),
                new Sphere(new Point(240, 60, -200), 28)
                        .setEmission(Color.BLACK).setMaterial(emerMat),
                new Sphere(new Point(100, 25.5, -290), 26)
                        .setEmission(Color.BLACK).setMaterial(amethMat)
        );

        // ── PYRAMIDS ─────────────────────────────────────────────────────────
        addPyramid(scene, -140, -370, 50, goldMat);
        addPyramid(scene,  155, -340, 44, goldMat);
        addPyramid(scene, -380, -480, 38, coralMat);

        // ── BOXES ─────────────────────────────────────────────────────────────
        addBox(scene,  310,  55, -420, 44, 44, 44, emerMat,  Color.BLACK);
        addBox(scene, -100,  12, -130, 24, 24, 24, sapphMat, Color.BLACK);
        addBox(scene,  -50,  22, -235, 14, 14, 14, goldMat,  Color.BLACK);
        addBox(scene,   50,  22, -235, 14, 14, 14, goldMat,  Color.BLACK);
        addBox(scene,  -50,  22, -285, 14, 14, 14, goldMat,  Color.BLACK);
        addBox(scene,   50,  22, -285, 14, 14, 14, goldMat,  Color.BLACK);

        // ── CYLINDERS ─────────────────────────────────────────────────────────
        scene.geometries.add(
                new Cylinder(18, new Ray(new Point(260, 0, -120), new Vector(0, 1, 0)), 90)
                        .setEmission(Color.BLACK).setMaterial(silverMat),
                new Cylinder(14, new Ray(new Point(-220, 0, -150), new Vector(0.35, 1, -0.1)), 100)
                        .setEmission(Color.BLACK).setMaterial(turqMat)
        );

        // ── LIGHTING ──────────────────────────────────────────────────────────
        scene.lights.add(
                new PointLight(new Color(280, 140, 50), new Point(0, 80, -260))
                        .setKl(8E-5).setKq(1.5E-5)
        );
        scene.lights.add(
                new SpotLight(new Color(80, 220, 255), new Point(-350, 380, 100),
                        new Vector(1, -1.8, -2.5))
                        .setKl(6E-6).setKq(5E-8).setNarrowBeam(3)
        );
        scene.lights.add(
                new SpotLight(new Color(255, 80, 200), new Point(150, 300, 200),
                        new Vector(-0.8, -1.5, -3.0))
                        .setKl(8E-6).setKq(6E-8).setNarrowBeam(5)
        );
        scene.lights.add(
                new SpotLight(new Color(200, 170, 80), new Point(0, 400, -260),
                        new Vector(0, -1, 0))
                        .setKl(3E-5).setKq(2E-7).setNarrowBeam(5)
        );
        scene.lights.add(
                new DirectionalLight(new Color(12, 10, 25), new Vector(0.3, -1, -0.5))
        );
        scene.lights.add(
                new PointLight(new Color(180, 130, 30), new Point(160, 100, -360))
                        .setKl(2E-4).setKq(4E-6)
        );

        return scene;
    }

    // -----------------------------------------------------------------------
    // Test methods
    // -----------------------------------------------------------------------

    /**
     * Renders the Grand Hall scene with a single ray per pixel (anti-aliasing off).
     * <p>
     * Sphere edges, cylinder outlines, and diagonal tile boundaries all show
     * visible jagged staircase artifacts. This is the "before" image.
     * </p>
     */
    @Test
    void testWithoutAntiAliasing() {
        long start = System.currentTimeMillis();

        Camera.getBuilder()
                .setLocation(new Point(320, 220, 80))
                .setDirection(new Point(0, 60, -260), Vector.AXIS_Y)
                .setVpDistance(420)
                .setVpSize(500, 300)
                .setResolution(1000, 600)
                // Anti-aliasing OFF — 0 threads = single-threaded (default)
                .setMultithreading(0)
                .setRayTracer(buildGrandHallScene(), RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("GrandHall_AntiAliasing_OFF");

        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("Grand Hall — AntiAliasing OFF  — render time: %d ms%n", elapsed);
    }

    /**
     * Renders the Grand Hall scene with 81 rays per pixel in a 9×9 GRID.
     * <p>
     * Sphere edges, cylinder silhouettes, pillar edges, and diagonal tile
     * boundaries are all visibly smoother than in the OFF image. This is
     * the "after" image. Multi-threading is used to keep render time reasonable.
     * </p>
     */
    @Test
    void testWithAntiAliasing() {
        long start = System.currentTimeMillis();

        Camera.getBuilder()
                .setLocation(new Point(320, 220, 80))
                .setDirection(new Point(0, 60, -260), Vector.AXIS_Y)
                .setVpDistance(420)
                .setVpSize(500, 300)
                .setResolution(1000, 600)
                // Anti-aliasing ON — 9 rays per pixel, 3×3 GRID.
                // A 3×3 grid already shows very clear edge smoothing on sphere
                // silhouettes and diagonal floor tile boundaries. Increase to 25
                // (5×5) or 49 (7×7) if more quality is needed, but expect
                // roughly n² times the single-ray render time even with parallelism.
                .setAntiAliasing(25 )
                .setSamplingPattern(SamplingPattern.GRID)
                .setSamplingShape(SamplingShape.SQUARE)
                // -1 = parallel stream (fastest; JVM manages thread pool automatically)
                .setMultithreading(-1)
                .setDebugPrint(1)
                .setRayTracer(buildGrandHallScene(), RayTracerType.SIMPLE)
                .build()
                .renderImage()
                .writeToImage("GrandHall_AntiAliasing_ON_3x3");

        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("Grand Hall — AntiAliasing ON (9×9, parallel stream) — render time: %d ms%n",
                elapsed);
    }
}
