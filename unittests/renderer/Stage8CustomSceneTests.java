package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.*;
import lighting.*;
import primitives.*;
import scene.Scene;

/**
 * Custom scene for Stage 8 – mandatory own-image requirement.
 *
 * <p>This scene combines four different geometry types (Plane, Sphere,
 * Triangle, Cylinder) and demonstrates all Stage 8 effects:</p>
 * <ul>
 *   <li>Partial transparency shadows – the glass cylinder casts a blue-tinted
 *       shadow on the reflective floor below it.</li>
 *   <li>Mirror reflection – the floor reflects all objects above it.</li>
 *   <li>Diffuse + specular shading on all solid objects.</li>
 *   <li>Emission – the inner sphere glows with its own warm colour.</li>
 * </ul>
 *
 * <p><strong>NOTE:</strong> No object has both transparency and reflection
 * at the same time, as advised in the project instructions.</p>
 *
 * @author Michael &amp; Moshe
 */
@SuppressWarnings("java:S109")
class Stage8CustomSceneTests {

    /** Default constructor – satisfies JavaDoc generator. */
    Stage8CustomSceneTests() { /* required by JavaDoc */ }

    /**
     * Renders the mandatory custom scene showcasing all Stage 8 effects:
     * partial-transparency shadows, reflection, emission, and multiple lights.
     */
    @Test
    void testStage8CustomScene() {
        Scene scene = new Scene("Stage8Custom");
        scene.setAmbientLight(new AmbientLight(new Color(15, 12, 10)));

        // 1. Reflective dark floor at Y = 0
        scene.geometries.add(
            new Plane(new Point(0, 0, -100), new Vector(0, 1, 0))
                .setEmission(new Color(30, 22, 15))
                .setMaterial(new Material()
                    .setKD(0.5).setKS(0.2).setShininess(60).setKR(0.15))
        );

        // 2. Glowing red-orange sphere (opaque, emissive) – centre of the scene
        //    Radius 30, sitting on the floor (Y = radius = 30)
        scene.geometries.add(
            new Sphere(new Point(0, 30, -120), 30d)
                .setEmission(new Color(180, 45, 10))
                .setMaterial(new Material()
                    .setKD(0.55).setKS(0.4).setShininess(80))
        );

        // 3. Semi-transparent blue glass cylinder around the sphere
        //    Axis from Y=0 to Y=70, radius 55 – casts a blue-tinted shadow on floor
        scene.geometries.add(
            new Cylinder(55d,
                new Ray(new Point(0, 0, -120), new Vector(0, 1, 0)),
                70d)
                .setEmission(new Color(15, 45, 110))
                .setMaterial(new Material()
                    .setKD(0.05).setKS(0.6).setShininess(200).setKT(0.6))
        );

        // 4. Left triangle ramp – dark teal matte (receives the tinted shadow)
        scene.geometries.add(
            new Triangle(
                new Point(-160, 0, -50),
                new Point(-160, 0, -220),
                new Point(-160, 100, -135)
            ).setEmission(new Color(12, 40, 42))
             .setMaterial(new Material()
                 .setKD(0.65).setKS(0.1).setShininess(15))
        );

        // 5. Right triangle ramp – slight reflection (mirrors the sphere)
        scene.geometries.add(
            new Triangle(
                new Point(160, 0, -50),
                new Point(160, 0, -220),
                new Point(160, 100, -135)
            ).setEmission(new Color(18, 18, 38))
             .setMaterial(new Material()
                 .setKD(0.3).setKS(0.45).setShininess(60).setKR(0.2))
        );

        // ---- Lights ----

        // Main warm spot from above (moderate intensity)
        scene.lights.add(
            new SpotLight(new Color(450, 380, 300),
                new Point(0, 300, 60),
                new Vector(0, -2, -3).normalize())
                .setKl(8E-5).setKq(8E-7)
        );

        // Left blue-white fill spot
        scene.lights.add(
            new SpotLight(new Color(160, 200, 300),
                new Point(-200, 200, -60),
                new Vector(1.2, -1.2, -0.7).normalize())
                .setKl(1.5E-4).setKq(1E-6)
        );

        // Right warm orange fill spot
        scene.lights.add(
            new SpotLight(new Color(300, 190, 90),
                new Point(200, 200, -60),
                new Vector(-1.2, -1.2, -0.7).normalize())
                .setKl(1.5E-4).setKq(1E-6)
        );

        // Gentle background directional light
        scene.lights.add(
            new DirectionalLight(new Color(20, 28, 42), new Vector(0, -0.2, -1))
        );

        // Camera – elevated 3/4 view from front-right
        Camera.getBuilder()
            .setLocation(new Point(100, 200, 250))
            .setDirection(new Point(0, 30, -120), Vector.AXIS_Y)
            .setVpDistance(220).setVpSize(400, 300)
            .setResolution(800, 600)
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("stage8_customScene");
    }
}
