package renderer;

import geometries.impl.Cylinder;
import geometries.impl.Polygon;
import geometries.impl.Sphere;
import geometries.impl.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Double3;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * Performance measurement tests for Adaptive Super-Sampling (ASS).
 * <p>
 * All four tests render the exact same scene so the timings can be compared
 * fairly. The scene is built once and stored in a static field so that
 * every test run \u2014 even if it includes randomisation \u2014 uses the same geometry.
 * </p>
 * <p>
 * Each test method name shows clearly what is ON and what is OFF:
 * <ul>
 *   <li>{@link #testRender_NoASS_NoThreads()}  \u2014 baseline, slowest</li>
 *   <li>{@link #testRender_NoASS_WithThreads()} \u2014 threading only</li>
 *   <li>{@link #testRender_WithASS_NoThreads()} \u2014 ASS only</li>
 *   <li>{@link #testRender_WithASS_WithThreads()} \u2014 combined, fastest</li>
 * </ul>
 * Run each test individually for accurate timing measurements.
 * Close other applications and disconnect from the internet before measuring.
 * </p>
 */
@SuppressWarnings("java:S109")
class AdaptiveSuperSamplingTests {

    /**
     * Default constructor to satisfy JavaDoc generator.
     */
    AdaptiveSuperSamplingTests() { /* to satisfy JavaDoc generator */ }

    // -----------------------------------------------------------------------
    // Shared scene — built once, reused by every test
    // -----------------------------------------------------------------------

    /**
     * The scene used for all four measurement runs.
     * Stored statically so all runs use the exact same geometry and materials.
     * This is the Grand Hall scene — the teacher-approved picture from Stage 8.
     */
    private static final Scene SCENE = buildScene();

    /**
     * Anti-aliasing rays per pixel (MP1 improvement).
     * A 3x3 grid = 9 rays per pixel gives clear anti-aliasing.
     * ASS will reduce the actual rays shot in uniform areas.
     */
    private static final int AA_RAYS = 9;

    /**
     * Adaptive super-sampling recursion depth.
     * Depth 3 gives quality similar to a 5x5 grid but skips
     * many rays in areas where the pixel color is uniform.
     */
    private static final int ASS_DEPTH = 1;

    /**
     * Image width for measurements.
     */
    private static final int WIDTH = 1000;

    /**
     * Image height for measurements.
     */
    private static final int HEIGHT = 600;

    // ── Scene helper: axis-aligned box from 6 Polygons ────────────────────

    /**
     * Adds an axis-aligned box to the scene using six Polygons.
     *
     * @param scene the scene to add the box to
     * @param cx    centre x position
     * @param cy    centre y position
     * @param cz    centre z position
     * @param w     full width (x)
     * @param h     full height (y)
     * @param d     full depth (z)
     * @param mat   material for all faces
     * @param em    emission colour for all faces
     */
    @SuppressWarnings("SameParameterValue")
    private static void addBox(Scene scene, double cx, double cy, double cz,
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

    // ── Scene helper: square-based pyramid ────────────────────────────────

    /**
     * Adds a square-based pyramid to the scene.
     * The base sits flat on Y = 0.
     *
     * @param scene the scene to add the pyramid to
     * @param cx    base centre x
     * @param cz    base centre z
     * @param size  base side length (also the height)
     * @param mat   material for all faces
     */
    private static void addPyramid(Scene scene, double cx, double cz,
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

    // ── Scene helper: stone pillar (shaft + capital + base plinth) ─────────

    /**
     * Adds a stone pillar to the scene.
     * The pillar has a tall shaft, a wider capital on top, and a plinth at the base.
     *
     * @param scene    the scene to add the pillar to
     * @param cx       centre x of the pillar base
     * @param cz       centre z of the pillar base
     * @param shaftMat material for the shaft
     * @param capMat   material for the capital and plinth
     */
    private static void addPillar(Scene scene, double cx, double cz,
                                  Material shaftMat, Material capMat) {
        final double shaftW = 28;
        final double shaftH = 310;
        addBox(scene, cx, shaftH / 2, cz, shaftW, shaftH, shaftW, shaftMat, Color.BLACK);
        addBox(scene, cx, shaftH + 5, cz, shaftW * 1.6, 10, shaftW * 1.6, capMat, Color.BLACK);
        addBox(scene, cx, 5, cz, shaftW * 1.4, 10, shaftW * 1.4, capMat, Color.BLACK);
    }

    /**
     * Builds the Grand Hall scene — the picture the teacher loved from Stage 8.
     * <p>
     * The scene has a checkered marble floor, mirror walls, pillars, a glass
     * sphere with a glowing core, gems, pyramids, cylinders, and six lights.
     * </p>
     *
     * @return the fully built Grand Hall scene
     */
    private static Scene buildScene() {
        Scene scene = new Scene("Grand Hall");
        scene.setBackground(new Color(8, 5, 22));
        scene.setAmbientLight(new AmbientLight(new Color(18, 14, 28)));

        // ── MATERIALS ────────────────────────────────────────────────────────

        Material tileDark = new Material()
                .setKD(new Double3(0.10, 0.08, 0.18)).setKS(0.35).setShininess(50).setKR(0.18);
        Material tileLight = new Material()
                .setKD(new Double3(0.55, 0.52, 0.65)).setKS(0.35).setShininess(50).setKR(0.12);
        Material stoneMat = new Material()
                .setKD(new Double3(0.38, 0.36, 0.45)).setKS(0.25).setShininess(30).setKR(0.08);
        Material capMat = new Material()
                .setKD(new Double3(0.50, 0.48, 0.58)).setKS(0.20).setShininess(25).setKR(0.06);
        Material platMat = new Material()
                .setKD(new Double3(0.28, 0.27, 0.33)).setKS(0.40).setShininess(60).setKR(0.20);
        Material glassMat = new Material()
                .setKD(0.0).setKS(0.9).setShininess(200).setKT(0.88).setKR(0.05);
        Material rubyMat = new Material()
                .setKD(new Double3(0.85, 0.08, 0.15)).setKS(0.70).setShininess(120).setKR(0.12);
        Material sapphMat = new Material()
                .setKD(new Double3(0.08, 0.22, 0.92)).setKS(0.70).setShininess(120).setKR(0.20);
        Material emerMat = new Material()
                .setKD(new Double3(0.05, 0.80, 0.25)).setKS(0.65).setShininess(110).setKT(0.35).setKR(0.10);
        Material goldMat = new Material()
                .setKD(new Double3(0.90, 0.68, 0.05)).setKS(0.85).setShininess(90).setKR(0.55);
        Material amethMat = new Material()
                .setKD(new Double3(0.60, 0.10, 0.85)).setKS(0.65).setShininess(100).setKT(0.40).setKR(0.15);
        Material coralMat = new Material()
                .setKD(new Double3(0.95, 0.40, 0.20)).setKS(0.55).setShininess(80);
        Material iceMat = new Material()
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
                                new Point(x, 0, z + tile),
                                new Point(x + tile, 0, z + tile),
                                new Point(x + tile, 0, z),
                                new Point(x, 0, z)
                        ).setEmission(Color.BLACK).setMaterial(fm)
                );
            }
        }

        // ── BACK WALL — mirror ────────────────────────────────────────────────
        Material backWallMirror = new Material()
                .setKD(0.0).setKS(0.8).setShininess(300).setKR(0.85);
        scene.geometries.add(
                new Polygon(
                        new Point(-600, 0, -600),
                        new Point(600, 0, -600),
                        new Point(600, 420, -600),
                        new Point(-600, 420, -600)
                ).setEmission(Color.BLACK).setMaterial(backWallMirror)
        );

        // ── SIDE WALLS ────────────────────────────────────────────────────────
        Material sideWallMat = new Material()
                .setKD(new Double3(0.18, 0.14, 0.24)).setKS(0.08).setShininess(12).setKR(0.03);
        scene.geometries.add(
                new Polygon(
                        new Point(-600, 0, 200),
                        new Point(-600, 0, -600),
                        new Point(-600, 420, -600),
                        new Point(-600, 420, 200)
                ).setEmission(Color.BLACK).setMaterial(sideWallMat)
        );
        scene.geometries.add(
                new Polygon(
                        new Point(600, 0, -600),
                        new Point(600, 0, 200),
                        new Point(600, 420, 200),
                        new Point(600, 420, -600)
                ).setEmission(Color.BLACK).setMaterial(backWallMirror)
        );

        // ── CEILING ────────────────────────────────────────────────────────────
        Material ceilMat = new Material()
                .setKD(new Double3(0.12, 0.10, 0.20)).setKS(0.10).setShininess(10);
        scene.geometries.add(
                new Polygon(
                        new Point(-600, 420, 200),
                        new Point(600, 420, 200),
                        new Point(600, 420, -600),
                        new Point(-600, 420, -600)
                ).setEmission(Color.BLACK).setMaterial(ceilMat)
        );

        // ── PILLARS ───────────────────────────────────────────────────────────
        double[] pillarZ = {-120, -400};
        double[] pillarX = {-320, 320};
        for (double pz : pillarZ) {
            for (double px : pillarX) {
                addPillar(scene, px, pz, stoneMat, capMat);
            }
        }

        // ── STEPPED PEDESTAL ──────────────────────────────────────────────────
        addBox(scene, 0, 3, -260, 130, 6, 130, platMat, Color.BLACK);
        addBox(scene, 0, 9, -260, 108, 6, 108, platMat, Color.BLACK);
        addBox(scene, 0, 15, -260, 88, 6, 88, platMat, Color.BLACK);

        // ── CENTERPIECE: glass sphere with glowing core ───────────────────────
        scene.geometries.add(
                new Sphere(new Point(0, 80, -260), 62)
                        .setEmission(Color.BLACK).setMaterial(glassMat),
                new Sphere(new Point(0, 80, -260), 16)
                        .setEmission(new Color(255, 130, 40))
                        .setMaterial(new Material().setKD(0.0).setKT(1.0))
        );

        // ── FOREGROUND SPHERES ────────────────────────────────────────────────
        scene.geometries.add(
                new Sphere(new Point(-200, 27.5, -80), 28)
                        .setEmission(Color.BLACK).setMaterial(rubyMat),
                new Sphere(new Point(190, 21.5, -60), 22)
                        .setEmission(Color.BLACK).setMaterial(iceMat)
        );

        // ── MID-GROUND SPHERES ────────────────────────────────────────────────
        scene.geometries.add(
                new Sphere(new Point(-260, 34, -220), 34)
                        .setEmission(Color.BLACK).setMaterial(sapphMat),
                new Sphere(new Point(240, 60, -200), 28)
                        .setEmission(Color.BLACK).setMaterial(emerMat),
                new Sphere(new Point(100, 25.5, -290), 26)
                        .setEmission(Color.BLACK).setMaterial(amethMat)
        );

        // ── PYRAMIDS ──────────────────────────────────────────────────────────
        addPyramid(scene, -140, -370, 50, goldMat);
        addPyramid(scene, 155, -340, 44, goldMat);
        addPyramid(scene, -380, -480, 38, coralMat);

        // ── BOXES ─────────────────────────────────────────────────────────────
        addBox(scene, 310, 55, -420, 44, 44, 44, emerMat, Color.BLACK);
        addBox(scene, -100, 12, -130, 24, 24, 24, sapphMat, Color.BLACK);
        addBox(scene, -50, 22, -235, 14, 14, 14, goldMat, Color.BLACK);
        addBox(scene, 50, 22, -235, 14, 14, 14, goldMat, Color.BLACK);
        addBox(scene, -50, 22, -285, 14, 14, 14, goldMat, Color.BLACK);
        addBox(scene, 50, 22, -285, 14, 14, 14, goldMat, Color.BLACK);

        // ── CYLINDERS ─────────────────────────────────────────────────────────
        Material silverMat = new Material()
                .setKD(new Double3(0.55, 0.55, 0.60)).setKS(0.85).setShininess(200).setKR(0.45);
        scene.geometries.add(
                new Cylinder(18, new Ray(new Point(260, 0, -120), new Vector(0, 1, 0)), 90)
                        .setEmission(Color.BLACK).setMaterial(silverMat)
        );
        Material turqMat = new Material()
                .setKD(new Double3(0.05, 0.70, 0.65)).setKS(0.65).setShininess(120).setKR(0.15);
        scene.geometries.add(
                new Cylinder(14, new Ray(new Point(-220, 0, -150), new Vector(0.35, 1, -0.1)), 100)
                        .setEmission(Color.BLACK).setMaterial(turqMat)
        );

        // ── LIGHTS ────────────────────────────────────────────────────────────

        // 1. Warm orange orb at the glass sphere
        scene.lights.add(
                new PointLight(new Color(280, 140, 50), new Point(0, 80, -260))
                        .setKl(8E-5).setKq(1.5E-5)
        );

        // 2. Cyan spotlight from upper-left
        scene.lights.add(
                new SpotLight(
                        new Color(80, 220, 255),
                        new Point(-350, 380, 100),
                        new Vector(1, -1.8, -2.5)
                ).setKl(6E-6).setKq(5E-8).setNarrowBeam(3)
        );

        // 3. Magenta spotlight from upper-right
        scene.lights.add(
                new SpotLight(
                        new Color(255, 80, 200),
                        new Point(150, 300, 200),
                        new Vector(-0.8, -1.5, -3.0)
                ).setKl(8E-6).setKq(6E-8).setNarrowBeam(5)
        );

        // 4. Golden fill from above the pedestal
        scene.lights.add(
                new SpotLight(
                        new Color(200, 170, 80),
                        new Point(0, 400, -260),
                        new Vector(0, -1, 0)
                ).setKl(3E-5).setKq(2E-7).setNarrowBeam(5)
        );

        // 5. Cool ambient fill — keeps dark shadows from going fully black
        scene.lights.add(
                new DirectionalLight(new Color(12, 10, 25), new Vector(0.3, -1, -0.5))
        );

        // 6. Warm point light near the gold pyramids
        scene.lights.add(
                new PointLight(new Color(180, 130, 30), new Point(160, 100, -360))
                        .setKl(2E-4).setKq(4E-6)
        );

        return scene;
    }

    // -----------------------------------------------------------------------
    // Shared camera builder — same camera for all 4 runs
    // -----------------------------------------------------------------------

    /**
     * Creates a configured camera builder with the scene and common settings.
     * Anti-aliasing (MP1) is always enabled. Threading and ASS are set
     * by each individual test.
     * The camera angle matches the Stage 8 final test exactly.
     *
     * @return a camera builder ready for the test's specific settings
     */
    private Camera.Builder baseCamera() {
        return Camera.getBuilder()
                .setLocation(new Point(320, 220, 80))
                .setDirection(new Point(0, 60, -260), Vector.AXIS_Y)
                .setVpDistance(420)
                .setVpSize(500, 300)
                .setResolution(WIDTH, HEIGHT)
                // MP1 anti-aliasing is always ON — ASS works on top of it
                .setAntiAliasing(AA_RAYS)
                .setSamplingPattern(SamplingPattern.JITTERED)
                .setRayTracer(SCENE, RayTracerType.SIMPLE);
    }

    // -----------------------------------------------------------------------
    // The 4 measurement test methods
    // -----------------------------------------------------------------------

    /**
     * Renders the scene with anti-aliasing ON, but ASS OFF and no threads.
     * <p>
     * This is the slowest configuration and is the baseline for comparison.
     * Every pixel shoots all MP1 rays, one pixel at a time.
     * </p>
     */
    @Test
    @Disabled
    void testRender_NoASS_NoThreads() {
        long start = System.currentTimeMillis();

        baseCamera()
                // ASS OFF (depth 0 = disabled)
                .setAdaptiveSuperSampling(0)
                // No multi-threading
                .setMultithreading(0)
                .build()
                .renderImage()
                .writeToImage("GrandHall_ASS_OFF__Threads_OFF");

        long ms = System.currentTimeMillis() - start;
        System.out.printf("%-45s %,d ms  (%.1f s)%n",
                "[ASS=OFF  | Threads=OFF ]", ms, ms / 1000.0);
    }

    /**
     * Renders the scene with anti-aliasing ON, ASS OFF, and threads ON.
     * <p>
     * Shows the speedup from multi-threading alone.
     * Expected improvement over baseline: roughly 2 to 3 times faster,
     * depending on the number of logical CPU cores.
     * </p>
     */
    @Test
    void testRender_NoASS_WithThreads() {
        long start = System.currentTimeMillis();

        baseCamera()
                // ASS OFF (depth 0 = disabled)
                .setAdaptiveSuperSampling(0)
                // Parallel stream — JVM manages thread pool automatically
                .setMultithreading(-1)
                .setDebugPrint(5)
                .build()
                .renderImage()
                .writeToImage("GrandHall_ASS_OFF__Threads_ON");

        long ms = System.currentTimeMillis() - start;
        System.out.printf("%-45s %,d ms  (%.1f s)%n",
                "[ASS=OFF  | Threads=ON  ]", ms, ms / 1000.0);
    }

    /**
     * Renders the scene with anti-aliasing ON, ASS ON, and no threads.
     * <p>
     * Shows the speedup from adaptive super-sampling alone.
     * ASS skips rays in areas where the pixel color is uniform, so the
     * actual number of rays shot is much smaller than with the full grid.
     * Expected improvement over baseline: roughly 10 times faster.
     * </p>
     */
    @Test
    @Disabled
    void testRender_WithASS_NoThreads() {
        long start = System.currentTimeMillis();

        baseCamera()
                // ASS ON — depth 3 gives quality similar to a 5x5 grid
                .setAdaptiveSuperSampling(ASS_DEPTH)
                // No multi-threading
                .setMultithreading(0)
                .build()
                .renderImage()
                .writeToImage("GrandHall_ASS_ON__Threads_OFF");

        long ms = System.currentTimeMillis() - start;
        System.out.printf("%-45s %,d ms  (%.1f s)%n",
                "[ASS=ON   | Threads=OFF ]", ms, ms / 1000.0);
    }

    /**
     * Renders the scene with anti-aliasing ON, ASS ON, and threads ON.
     * <p>
     * The combined configuration — expected to be the fastest.
     * Both threading and ASS reduce work: ASS skips redundant rays,
     * and threading splits the remaining work across CPU cores.
     * Expected improvement over baseline: roughly 20 times faster or more.
     * </p>
     */
    @Test
    void testRender_WithASS_WithThreads() {
        long start = System.currentTimeMillis();

        baseCamera()
                // ASS ON — depth 3 gives quality similar to a 5x5 grid
                .setAdaptiveSuperSampling(1)
                // Parallel stream — JVM manages thread pool automatically
                .setMultithreading(-1)
                .setDebugPrint(5)
                .build()
                .renderImage()
                .writeToImage("GrandHall_ASS_ON__Threads_ON");

        long ms = System.currentTimeMillis() - start;
        System.out.printf("%-45s %,d ms  (%.1f s)%n",
                "[ASS=ON   | Threads=ON  ]", ms, ms / 1000.0);
    }
}
