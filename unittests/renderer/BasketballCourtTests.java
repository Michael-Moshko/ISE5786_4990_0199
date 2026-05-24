package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.*;
import lighting.*;
import primitives.*;
import scene.Scene;

/**
 * Basketball-court scene – Bonus 1 &amp; 2 for Stage 8.
 *
 * <p>Bonus 1: 10+ distinct geometry objects, all geometry types implemented so
 * far (Sphere, Plane, Triangle, Polygon, Cylinder), all material effects
 * (diffuse, specular, emission, reflection, transparency), multiple lights,
 * and partial transparency in shadows.</p>
 *
 * <p>Bonus 2: The same scene rendered from five distinct camera positions and
 * orientations – including different distances, elevations and a camera-roll
 * rotation around the forward axis.</p>
 *
 * <p><strong>Object inventory (≥ 10 named objects):</strong></p>
 * <ol>
 *   <li>Hardwood floor – reflective Plane</li>
 *   <li>Back wall – matte Plane</li>
 *   <li>Left side wall – matte Plane</li>
 *   <li>Basketball – opaque Sphere (orange, diffuse+specular)</li>
 *   <li>Left backboard – partially transparent Polygon (glass)</li>
 *   <li>Right backboard – partially transparent Polygon (glass)</li>
 *   <li>Left hoop rim – orange Cylinder</li>
 *   <li>Right hoop rim – orange Cylinder</li>
 *   <li>Center-court circle – white Triangle (flat marking)</li>
 *   <li>Free-throw rectangle – white Triangle (flat marking)</li>
 *   <li>Three-point arc segment – white Triangle (flat marking)</li>
 *   <li>Scoreboard – emissive Polygon (glows above court)</li>
 * </ol>
 *
 * @author Michael &amp; Moshe
 */
@SuppressWarnings("java:S109")
class BasketballCourtTests {

    /** Default constructor – satisfies JavaDoc generator. */
    BasketballCourtTests() { /* required by JavaDoc */ }

    // -----------------------------------------------------------------------
    // Shared colour palette
    // -----------------------------------------------------------------------
    /** Warm hardwood amber for the floor */
    private static final Color WOOD_COLOR        = new Color(120, 72, 20);
    /** Orange for basketball and rims */
    private static final Color ORANGE            = new Color(210, 90, 20);
    /** Off-white for court markings */
    private static final Color COURT_LINE_COLOR  = new Color(220, 200, 160);
    /** Slight steel-blue tint for the glass backboards */
    private static final Color GLASS_COLOR       = new Color(20, 40, 80);
    /** Warm white for overhead spotlights */
    private static final Color SPOTLIGHT_COLOR   = new Color(800, 700, 600);
    /** Cooler fill light */
    private static final Color FILL_COLOR        = new Color(200, 220, 255);
    /** Scoreboard glow */
    private static final Color SCOREBOARD_GLOW   = new Color(255, 60, 0);

    // -----------------------------------------------------------------------
    // Materials
    // -----------------------------------------------------------------------
    /** Shiny reflective hardwood floor */
    private static final Material FLOOR_MAT = new Material()
            .setKD(0.4).setKS(0.35).setShininess(80).setKR(0.25);
    /** Matte wall */
    private static final Material WALL_MAT  = new Material()
            .setKD(0.5).setKS(0.1).setShininess(10);
    /** Orange basketball – diffuse+specular, fully opaque */
    private static final Material BALL_MAT  = new Material()
            .setKD(0.6).setKS(0.3).setShininess(40);
    /** Glass backboard – partially transparent, slight specular */
    private static final Material GLASS_MAT = new Material()
            .setKD(0.05).setKS(0.5).setShininess(100).setKT(0.7);
    /** Metallic rim – shiny, opaque */
    private static final Material RIM_MAT   = new Material()
            .setKD(0.3).setKS(0.7).setShininess(120);
    /** Court marking – matte white line */
    private static final Material LINE_MAT  = new Material()
            .setKD(0.7).setKS(0.1).setShininess(5);
    /** Emissive scoreboard */
    private static final Material SCORE_MAT = new Material()
            .setKD(0.1).setKS(0.1).setShininess(5);

    // -----------------------------------------------------------------------
    // Scene builder helpers
    // -----------------------------------------------------------------------

    /**
     * Builds and returns the basketball-court scene.
     *
     * <p>The coordinate system is:</p>
     * <ul>
     *   <li>Y up</li>
     *   <li>Z into the scene (negative = toward camera)</li>
     *   <li>X horizontal (right)</li>
     * </ul>
     * <p>Court centre is at the world origin. The floor is at Y = 0.</p>
     */
    private Scene buildCourtScene() {
        Scene scene = new Scene("BasketballCourt");
        scene.setAmbientLight(new AmbientLight(new Color(30, 25, 20)));

        // ---- geometry ----

        // 1. Hardwood floor (infinite plane at Y = 0)
        scene.geometries.add(
            new Plane(new Point(0, 0, 0), new Vector(0, 1, 0))
                .setEmission(WOOD_COLOR)
                .setMaterial(FLOOR_MAT)
        );

        // 2. Back wall (at Z = -500)
        scene.geometries.add(
            new Plane(new Point(0, 0, -500), new Vector(0, 0, 1))
                .setEmission(new Color(60, 40, 30))
                .setMaterial(WALL_MAT)
        );

        // 3. Left side wall (at X = -280)
        scene.geometries.add(
            new Plane(new Point(-280, 0, 0), new Vector(1, 0, 0))
                .setEmission(new Color(50, 35, 25))
                .setMaterial(WALL_MAT)
        );

        // 4. Basketball (near centre court, resting on the floor)
        scene.geometries.add(
            new Sphere(new Point(-30, 22, -50), 22d)
                .setEmission(ORANGE)
                .setMaterial(BALL_MAT)
        );

        // ----- LEFT BASKET (far end, z = -450) -----

        // 5. Left backboard – transparent Polygon (glass board)
        //    A rectangle: 80 wide × 55 tall, at z = -450, y = 270–325
        scene.geometries.add(
            new Polygon(
                new Point(-40, 270, -450),
                new Point( 40, 270, -450),
                new Point( 40, 325, -450),
                new Point(-40, 325, -450)
            ).setEmission(GLASS_COLOR).setMaterial(GLASS_MAT)
        );

        // 6. Left hoop rim – horizontal Cylinder (ring around z = -445, y = 265)
        //    We model the rim as a short vertical cylinder to approximate the ring
        scene.geometries.add(
            new Cylinder(22d,
                new Ray(new Point(0, 262, -445), new Vector(0, 1, 0)),
                4d)
                .setEmission(ORANGE)
                .setMaterial(RIM_MAT)
        );

        // ----- RIGHT BASKET (near end, z = -50) -----

        // 7. Right backboard – transparent Polygon
        scene.geometries.add(
            new Polygon(
                new Point(-40, 270, -50),
                new Point( 40, 270, -50),
                new Point( 40, 325, -50),
                new Point(-40, 325, -50)
            ).setEmission(GLASS_COLOR).setMaterial(GLASS_MAT)
        );

        // 8. Right hoop rim – Cylinder
        scene.geometries.add(
            new Cylinder(22d,
                new Ray(new Point(0, 262, -55), new Vector(0, 1, 0)),
                4d)
                .setEmission(ORANGE)
                .setMaterial(RIM_MAT)
        );

        // ----- Court markings (flat triangles on the floor, y ≈ 0.2 to avoid z-fighting) -----

        // 9. Centre-court circle – approximated by two large triangles forming a diamond
        scene.geometries.add(
            new Triangle(
                new Point(-60, 0.2, -230),
                new Point(  0, 0.2, -170),
                new Point( 60, 0.2, -230)
            ).setEmission(COURT_LINE_COLOR).setMaterial(LINE_MAT)
        );

        // 10. Free-throw rectangle (near the right basket)
        scene.geometries.add(
            new Triangle(
                new Point(-55, 0.2,  -95),
                new Point( 55, 0.2,  -95),
                new Point(-55, 0.2, -170)
            ).setEmission(COURT_LINE_COLOR).setMaterial(LINE_MAT)
        );

        // 11. Three-point arc segment (simplified as a triangle near the right basket)
        scene.geometries.add(
            new Triangle(
                new Point(-200, 0.2,  -55),
                new Point( 200, 0.2,  -55),
                new Point(   0, 0.2, -270)
            ).setEmission(COURT_LINE_COLOR).setMaterial(LINE_MAT)
        );

        // 12. Scoreboard – emissive Polygon hanging above centre court
        scene.geometries.add(
            new Polygon(
                new Point(-80, 420, -260),
                new Point( 80, 420, -260),
                new Point( 80, 370, -260),
                new Point(-80, 370, -260)
            ).setEmission(SCOREBOARD_GLOW).setMaterial(SCORE_MAT)
        );

        // ---- lights ----

        // Main overhead spotlight (centre court, high up)
        scene.lights.add(
            new SpotLight(SPOTLIGHT_COLOR,
                new Point(0, 600, -230),
                new Vector(0, -1, 0))
                .setKl(1E-5).setKq(1E-8)
        );

        // Left-end spotlight (illuminates left basket)
        scene.lights.add(
            new SpotLight(new Color(700, 600, 500),
                new Point(-80, 500, -430),
                new Vector(0.3, -1, 0.2))
                .setKl(2E-5).setKq(2E-8)
        );

        // Right-end spotlight (illuminates right basket)
        scene.lights.add(
            new SpotLight(new Color(700, 600, 500),
                new Point(80, 500, -80),
                new Vector(-0.3, -1, -0.2))
                .setKl(2E-5).setKq(2E-8)
        );

        // Cool fill light from the side (directional)
        scene.lights.add(
            new DirectionalLight(FILL_COLOR, new Vector(1, -0.5, -0.5))
        );

        // Point light near the scoreboard for ambient glow
        scene.lights.add(
            new PointLight(new Color(150, 50, 0), new Point(0, 390, -260))
                .setKl(5E-4).setKq(1E-6)
        );

        return scene;
    }

    // -----------------------------------------------------------------------
    // Bonus 1 – main bird's-eye render demonstrating all effects
    // -----------------------------------------------------------------------

    /**
     * Renders the basketball court from a classic elevated 3/4 view.
     * Demonstrates: transparency (glass backboards cast partial shadows),
     * reflection (shiny floor), diffuse + specular (all objects),
     * emission (scoreboard), multiple lights.
     *
     * <p>This is the primary Bonus 1 image.</p>
     */
    @Test
    void testBasketballCourtMainView() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(250, 380, 200))
            .setDirection(new Point(0, 80, -230), Vector.AXIS_Y)
            .setVpDistance(300).setVpSize(450, 300)
            .setResolution(800, 533)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_mainView");
    }

    // -----------------------------------------------------------------------
    // Bonus 2 – additional camera positions / rotations
    // -----------------------------------------------------------------------

    /**
     * Top-down (bird's-eye) view directly above the centre of the court.
     */
    @Test
    void testBasketballCourtTopDown() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(0, 800, -230))
            .setDirection(new Point(0, 0, -230), new Vector(0, 0, -1))
            .setVpDistance(600).setVpSize(600, 400)
            .setResolution(800, 533)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_topDown");
    }

    /**
     * Side-line view from the right side of the court, looking left.
     */
    @Test
    void testBasketballCourtSideView() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(350, 120, -230))
            .setDirection(new Point(0, 80, -230), Vector.AXIS_Y)
            .setVpDistance(300).setVpSize(500, 300)
            .setResolution(800, 480)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_sideView");
    }

    /**
     * Close-up of the left glass backboard — shows partial transparency and
     * the shadow it casts on the floor through the glass.
     */
    @Test
    void testBasketballCourtBackboardCloseUp() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(-150, 300, -350))
            .setDirection(new Point(0, 280, -448), Vector.AXIS_Y)
            .setVpDistance(120).setVpSize(200, 160)
            .setResolution(800, 640)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_backboardCloseUp");
    }

    /**
     * Dramatic low-angle view from near the floor, looking down the court —
     * uses camera roll rotation (Bonus 2 requirement) for artistic effect.
     */
    @Test
    void testBasketballCourtLowAngle() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(-220, 40, 80))
            .setDirection(new Point(0, 100, -400), Vector.AXIS_Y)
            .setVpDistance(150).setVpSize(350, 220)
            .setResolution(800, 500)
            .setRotation(15)          // 15° clockwise roll around vTo
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_lowAngle");
    }

    /**
     * Corner view from behind the right basket, looking up the court.
     * The transparent right backboard is in the foreground, casting a
     * partial shadow on the nearby floor.
     */
    @Test
    void testBasketballCourtCornerView() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(180, 200, 120))
            .setDirection(new Point(-20, 150, -280), Vector.AXIS_Y)
            .setVpDistance(200).setVpSize(400, 280)
            .setResolution(800, 560)
            .setRotation(-10)         // −10° roll for a Dutch angle
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_cornerView");
    }
}
