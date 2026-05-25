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
 *   <li>Hardwood floor – warm reflective Plane (at Y = 0)</li>
 *   <li>Dark ceiling – absorbing Plane (at Y = 400)</li>
 *   <li>Basketball – orange opaque Sphere</li>
 *   <li>Left glass backboard – partially transparent Polygon</li>
 *   <li>Right glass backboard – partially transparent Polygon</li>
 *   <li>Left hoop rim – orange Cylinder</li>
 *   <li>Right hoop rim – orange Cylinder</li>
 *   <li>Left support pole – dark Cylinder</li>
 *   <li>Right support pole – dark Cylinder</li>
 *   <li>Centre-court diamond marking – cream Triangle</li>
 *   <li>Free-throw key marking – cream Triangle</li>
 *   <li>Three-point arc marking – cream Triangle</li>
 *   <li>Scoreboard left panel – emissive glowing Polygon</li>
 *   <li>Scoreboard right panel – emissive glowing Polygon</li>
 * </ol>
 *
 * @author Michael &amp; Moshe
 */
@SuppressWarnings("java:S109")
class BasketballCourtTests {

    /** Default constructor – satisfies JavaDoc generator. */
    BasketballCourtTests() { /* required by JavaDoc */ }

    // -----------------------------------------------------------------------
    // Colour palette
    // -----------------------------------------------------------------------

    /** Warm hardwood amber */
    private static final Color WOOD_COLOR  = new Color(150, 88, 30);
    /** NBA orange for ball and rims */
    private static final Color ORANGE      = new Color(220, 88, 14);
    /** Cream for court markings */
    private static final Color LINE_COLOR  = new Color(240, 220, 170);
    /** Steel-blue for glass backboards */
    private static final Color GLASS_COLOR = new Color(50, 90, 150);
    /** Dark red-orange scoreboard glow */
    private static final Color SCORE_GLOW  = new Color(255, 60, 5);
    /** Dark iron for poles */
    private static final Color POLE_COLOR  = new Color(40, 45, 50);

    // -----------------------------------------------------------------------
    // Materials
    // -----------------------------------------------------------------------

    /** Reflective hardwood floor */
    private static final Material FLOOR_MAT = new Material()
            .setKD(0.55).setKS(0.25).setShininess(80).setKR(0.1);
    /** Dark absorbing ceiling */
    private static final Material CEIL_MAT  = new Material()
            .setKD(0.2).setKS(0.02).setShininess(2);
    /** Orange basketball */
    private static final Material BALL_MAT  = new Material()
            .setKD(0.65).setKS(0.3).setShininess(60);
    /** Glass backboard – mostly transparent, no reflection (avoid double effect) */
    private static final Material GLASS_MAT = new Material()
            .setKD(0.05).setKS(0.5).setShininess(150).setKT(0.75);
    /** Metallic orange rim */
    private static final Material RIM_MAT   = new Material()
            .setKD(0.3).setKS(0.75).setShininess(200);
    /** Iron pole */
    private static final Material POLE_MAT  = new Material()
            .setKD(0.45).setKS(0.35).setShininess(60);
    /** Matte court marking – slightly dimmed to prevent overexposure */
    private static final Material LINE_MAT  = new Material()
            .setKD(0.55).setKS(0.05).setShininess(5);
    /** Glowing scoreboard panel */
    private static final Material SCORE_MAT = new Material()
            .setKD(0.1).setKS(0.15).setShininess(15);

    // -----------------------------------------------------------------------
    // Scene builder
    // -----------------------------------------------------------------------

    /**
     * Builds the basketball-court scene.
     *
     * <p>Coordinate system:</p>
     * <ul>
     *   <li>Y up, floor at Y = 0, ceiling at Y = 400</li>
     *   <li>Z axis: the court runs from Z = 0 (near basket) to Z = -700 (far basket)</li>
     *   <li>X axis: width spans X = -150 to X = +150</li>
     * </ul>
     * <p>Camera will be placed INSIDE or ABOVE this volume.
     * There are no side walls – only floor and ceiling to avoid
     * hiding objects from a camera placed outside the side boundaries.</p>
     */
    private Scene buildCourtScene() {
        Scene scene = new Scene("BasketballCourt");
        scene.setAmbientLight(new AmbientLight(new Color(20, 16, 12)));

        // ===================== GEOMETRY =====================

        // 1. Hardwood floor at Y = 0 (infinite reflective plane)
        scene.geometries.add(
            new Plane(new Point(0, 0, -350), new Vector(0, 1, 0))
                .setEmission(WOOD_COLOR)
                .setMaterial(FLOOR_MAT)
        );

        // 2. Dark ceiling at Y = 400 (large polygon, visible from below)
        //    Defined counter-clockwise from below so the normal points down
        scene.geometries.add(
            new Polygon(
                new Point(-500, 400, 200),
                new Point( 500, 400, 200),
                new Point( 500, 400, -900),
                new Point(-500, 400, -900)
            ).setEmission(new Color(10, 10, 16))
             .setMaterial(new Material().setKD(0.2).setKS(0.02).setShininess(2))
        );

        // 3. Basketball near centre court, resting on the floor (centre at Y=radius=28)
        scene.geometries.add(
            new Sphere(new Point(45, 28, -360), 28d)
                .setEmission(ORANGE)
                .setMaterial(BALL_MAT)
        );

        // ---- FAR BASKET (at Z = -660) ----

        // 4. Far glass backboard – Polygon at Z = -660
        scene.geometries.add(
            new Polygon(
                new Point(-40, 155, -660),
                new Point( 40, 155, -660),
                new Point( 40, 205, -660),
                new Point(-40, 205, -660)
            ).setEmission(GLASS_COLOR).setMaterial(GLASS_MAT)
        );

        // 5. Far hoop rim – short Cylinder (ring), centre at (0, 150, -650)
        scene.geometries.add(
            new Cylinder(22d,
                new Ray(new Point(0, 144, -650), new Vector(0, 1, 0)),
                6d)
                .setEmission(ORANGE)
                .setMaterial(RIM_MAT)
        );

        // 6. Far left support pole
        scene.geometries.add(
            new Cylinder(5d,
                new Ray(new Point(55, 0, -660), new Vector(0, 1, 0)),
                160d)
                .setEmission(POLE_COLOR)
                .setMaterial(POLE_MAT)
        );

        // ---- NEAR BASKET (at Z = -50) ----

        // 7. Near glass backboard – Polygon at Z = -50
        scene.geometries.add(
            new Polygon(
                new Point(-40, 155, -50),
                new Point( 40, 155, -50),
                new Point( 40, 205, -50),
                new Point(-40, 205, -50)
            ).setEmission(GLASS_COLOR).setMaterial(GLASS_MAT)
        );

        // 8. Near hoop rim – short Cylinder
        scene.geometries.add(
            new Cylinder(22d,
                new Ray(new Point(0, 144, -60), new Vector(0, 1, 0)),
                6d)
                .setEmission(ORANGE)
                .setMaterial(RIM_MAT)
        );

        // 9. Near right support pole
        scene.geometries.add(
            new Cylinder(5d,
                new Ray(new Point(55, 0, -50), new Vector(0, 1, 0)),
                160d)
                .setEmission(POLE_COLOR)
                .setMaterial(POLE_MAT)
        );

        // ---- COURT MARKINGS (at Y = 0.5 to prevent z-fighting) ----

        // 10. Centre-court diamond
        scene.geometries.add(
            new Triangle(
                new Point(-65, 0.5, -310),
                new Point(  0, 0.5, -250),
                new Point( 65, 0.5, -310)
            ).setEmission(LINE_COLOR).setMaterial(LINE_MAT)
        );

        // 11. Free-throw key (near basket, Z = -50 to -130)
        scene.geometries.add(
            new Triangle(
                new Point(-50, 0.5, -65),
                new Point( 50, 0.5, -65),
                new Point(-50, 0.5, -150)
            ).setEmission(LINE_COLOR).setMaterial(LINE_MAT)
        );

        // 12. Three-point arc (simplified triangle near basket)
        scene.geometries.add(
            new Triangle(
                new Point(-135, 0.5, -75),
                new Point( 135, 0.5, -75),
                new Point(   0, 0.5, -310)
            ).setEmission(LINE_COLOR).setMaterial(LINE_MAT)
        );

        // 13. Scoreboard left panel – emissive Polygon above centre court
        scene.geometries.add(
            new Polygon(
                new Point(-70, 385, -380),
                new Point(  0, 385, -380),
                new Point(  0, 345, -380),
                new Point(-70, 345, -380)
            ).setEmission(SCORE_GLOW).setMaterial(SCORE_MAT)
        );

        // 14. Scoreboard right panel
        scene.geometries.add(
            new Polygon(
                new Point(  0, 385, -380),
                new Point( 70, 385, -380),
                new Point( 70, 345, -380),
                new Point(  0, 345, -380)
            ).setEmission(new Color(30, 180, 30)).setMaterial(SCORE_MAT)
        );

        // ===================== LIGHTS =====================

        // Main overhead spot above centre court (proper attenuation for 390-unit height)
        scene.lights.add(
            new SpotLight(new Color(700, 600, 480),
                new Point(0, 390, -360),
                new Vector(0, -1, 0))
                .setKl(0).setKq(2.5E-5)
        );

        // Far-basket spot (above the far rim)
        scene.lights.add(
            new SpotLight(new Color(560, 460, 370),
                new Point(-80, 390, -665),
                new Vector(0.5, -1, 0.3))
                .setKl(0).setKq(3E-5)
        );

        // Near-basket spot (above the near rim)
        scene.lights.add(
            new SpotLight(new Color(560, 460, 370),
                new Point(80, 390, -40),
                new Vector(-0.5, -1, -0.3))
                .setKl(0).setKq(3E-5)
        );

        // Cool blue directional fill – soft ambient-style illumination from the side
        scene.lights.add(
            new DirectionalLight(new Color(30, 45, 80), new Vector(-0.5, -0.3, -0.5))
        );

        // Warm point light near scoreboard
        scene.lights.add(
            new PointLight(new Color(160, 65, 5), new Point(0, 348, -380))
                .setKl(0).setKq(8E-5)
        );

        return scene;
    }

    // -----------------------------------------------------------------------
    // Bonus 1 – primary image
    // -----------------------------------------------------------------------

    /**
     * Renders the basketball court from a classic elevated 3/4 view.
     *
     * <p>This is the primary Bonus 1 image. Shows transparency (glass
     * backboards cast partial shadows), reflection (shiny hardwood floor),
     * diffuse + specular shading, emission (scoreboard), and five lights.</p>
     */
    @Test
    void testBasketballCourtMainView() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(100, 160, 400))
            .setDirection(new Point(0, 80, -360), Vector.AXIS_Y)
            .setVpDistance(280).setVpSize(560, 380)
            .setResolution(800, 543)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_mainView");
    }

    // -----------------------------------------------------------------------
    // Bonus 2 – five additional camera positions / orientations
    // -----------------------------------------------------------------------

    /**
     * Bird's-eye view from inside the gym looking almost straight down.
     * Camera is at Y=350, below the ceiling, looking straight down.
     */
    @Test
    void testBasketballCourtTopDown() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(0, 395, -360))
            .setDirection(new Point(0, 0, -360), new Vector(0, 0, -1))
            .setVpDistance(300).setVpSize(580, 420)
            .setResolution(800, 579)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_topDown");
    }

    /**
     * Side-line view from the right side, looking across.
     * Camera is at X = 0 (inside the court width) so walls don't block view.
     */
    @Test
    void testBasketballCourtSideView() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(0, 120, 350))
            .setDirection(new Point(-60, 100, -350), Vector.AXIS_Y)
            .setVpDistance(350).setVpSize(700, 380)
            .setResolution(800, 435)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_sideView");
    }

    /**
     * Close-up of the far glass backboard from slightly in front.
     * Shows the partial transparency shadow on the floor below.
     */
    @Test
    void testBasketballCourtBackboardCloseUp() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(-80, 175, -560))
            .setDirection(new Point(0, 165, -658), Vector.AXIS_Y)
            .setVpDistance(80).setVpSize(180, 140)
            .setResolution(800, 622)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_backboardCloseUp");
    }

    /**
     * Dramatic low-angle shot from near floor level with a 12-degree clockwise roll.
     */
    @Test
    void testBasketballCourtLowAngle() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(0, 35, 350))
            .setDirection(new Point(30, 100, -400), Vector.AXIS_Y)
            .setVpDistance(180).setVpSize(380, 240)
            .setResolution(800, 505)
            .setRotation(12)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_lowAngle");
    }

    /**
     * Corner view from above and to the side with a -8-degree Dutch angle.
     */
    @Test
    void testBasketballCourtCornerView() {
        Scene scene = buildCourtScene();
        Camera.getBuilder()
            .setLocation(new Point(0, 200, 350))
            .setDirection(new Point(-50, 70, -350), Vector.AXIS_Y)
            .setVpDistance(280).setVpSize(520, 360)
            .setResolution(800, 554)
            .setRotation(-8)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("basketballCourt_cornerView");
    }
}
