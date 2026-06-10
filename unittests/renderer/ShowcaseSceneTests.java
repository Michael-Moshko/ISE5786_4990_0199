package renderer;

import org.junit.jupiter.api.Test;

import geometries.impl.*;
import lighting.*;
import primitives.*;
import scene.Scene;

/**
 * A complex showcase scene designed to test all major ray tracer features.
 * Represents an "art gallery exhibit" on a table over a polished floor.
 * Features include: Mirror reflection, transparency (glass), colored shadows,
 * emission, diffuse/specular shading, and multiple light sources.
 */
@SuppressWarnings("java:S109")
class ShowcaseSceneTests {

    ShowcaseSceneTests() { /* required by JavaDoc */ }

    @Test
    void testArtGalleryShowcase() {
        Scene scene = new Scene("GalleryShowcase");

        // Very low ambient light to let our light sources do the heavy lifting
        scene.setAmbientLight(new AmbientLight(new Color(10, 10, 15)));
        scene.setBackground(new Color(5, 5, 10)); // Deep dark blue background

        // ==================== GEOMETRIES ====================

        // 1. The Gallery Floor (Plane) - Polished, highly reflective
        scene.geometries.add(
            new Plane(new Point(0, 0, 0), new Vector(0, 1, 0))
                .setEmission(new Color(15, 15, 15))
                .setMaterial(new Material()
                    .setKD(0.4).setKS(0.3).setShininess(80).setKR(0.35))
        );

        // 2-6. The Display Pedestal (Table)
        // Table Top (Polygon at Y=40) - Matte wood finish
        scene.geometries.add(
            new Polygon(
                new Point(-70, 40, -80),
                new Point(70, 40, -80),
                new Point(70, 40, -220),
                new Point(-70, 40, -220)
            )
            .setEmission(new Color(30, 15, 10))
            .setMaterial(new Material().setKD(0.7).setKS(0.1).setShininess(10))
        );

        // Table Legs (Cylinders) - Dark metallic finish
        Material legMaterial = new Material().setKD(0.4).setKS(0.5).setShininess(60).setKR(0.1);
        Color legColor = new Color(20, 20, 20);

        scene.geometries.add(
            new Cylinder(4d, new Ray(new Point(-60, 0, -90), Vector.AXIS_Y), 40d)
                .setEmission(legColor).setMaterial(legMaterial),
            new Cylinder(4d, new Ray(new Point(60, 0, -90), Vector.AXIS_Y), 40d)
                .setEmission(legColor).setMaterial(legMaterial),
            new Cylinder(4d, new Ray(new Point(60, 0, -210), Vector.AXIS_Y), 40d)
                .setEmission(legColor).setMaterial(legMaterial),
            new Cylinder(4d, new Ray(new Point(-60, 0, -210), Vector.AXIS_Y), 40d)
                .setEmission(legColor).setMaterial(legMaterial)
        );

        // 7. The Centerpiece (Sphere) - Pure glass, high transparency
        // Placed dead center on the table. Radius 25, so center is at Y=65 (40 + 25)
        scene.geometries.add(
            new Sphere(new Point(0, 65, -150), 25d)
                .setEmission(new Color(0, 0, 5)) // slight blue tint
                .setMaterial(new Material()
                    .setKD(0.05).setKS(0.8).setShininess(300).setKT(0.85))
        );

        // 8. The Shiny Accent (Sphere) - Perfect mirror chrome
        // Placed to the right on the table
        scene.geometries.add(
            new Sphere(new Point(40, 52, -120), 12d)
                .setEmission(new Color(0, 0, 0))
                .setMaterial(new Material()
                    .setKD(0.0).setKS(0.5).setShininess(100).setKR(0.85))
        );

        // 9. The Power Source (Sphere) - Highly emissive ruby orb
        // Placed to the left, glowing brightly
        scene.geometries.add(
            new Sphere(new Point(-40, 50, -110), 10d)
                .setEmission(new Color(250, 40, 20)) // strong glowing red
                .setMaterial(new Material()
                    .setKD(0.2).setKS(0.1).setShininess(10))
        );

        // 10-13. The Geometric Artifact (Pyramid made of Triangles)
        // Sitting behind the glass orb to showcase transparency distortion
        Point apex = new Point(0, 75, -190);
        Point baseLeft = new Point(-15, 40, -180);
        Point baseRight = new Point(15, 40, -180);
        Point baseBack = new Point(0, 40, -200);

        Material pyramidMat = new Material().setKD(0.6).setKS(0.4).setShininess(40);
        Color pyramidColor = new Color(10, 100, 60); // teal

        scene.geometries.add(
            new Triangle(baseLeft, baseRight, apex)
                .setEmission(pyramidColor).setMaterial(pyramidMat),
            new Triangle(baseRight, baseBack, apex)
                .setEmission(pyramidColor).setMaterial(pyramidMat),
            new Triangle(baseBack, baseLeft, apex)
                .setEmission(pyramidColor).setMaterial(pyramidMat)
            // Bottom face is flush with the table, no need to render
        );

        // ==================== LIGHTS ====================

        // Spotlight: The "Gallery Track Light" focusing straight down on the exhibit
        // Casts sharp specular highlights and drives the shadow engine
        scene.lights.add(
            new SpotLight(new Color(700, 650, 550),
                new Point(0, 250, -50),
                new Vector(0, -1, -0.5)) // Aiming down and slightly into the scene
                .setKl(2E-5).setKq(1E-7).setNarrowBeam(2)
        );

        // PointLight: A secondary cool blue fill light from the side
        // Adds depth and colors the shadows
        scene.lights.add(
            new PointLight(new Color(150, 200, 300),
                new Point(-120, 100, -60))
                .setKl(1E-4).setKq(5E-7)
        );

        // DirectionalLight: Faint moonlight/ambient wash from the back right
        scene.lights.add(
            new DirectionalLight(new Color(25, 20, 35),
                new Vector(-1, -0.5, 1))
        );

        // ==================== CAMERA & RENDER ====================

        Camera.getBuilder()
            // Elevated view, looking down at the table
            .setLocation(new Point(0, 180, 100))
            // Looking specifically at the center of the exhibit (the glass sphere)
            .setDirection(new Point(0, 50, -150), Vector.AXIS_Y)
            .setVpDistance(150)
            .setVpSize(500, 375) // 4:3 aspect ratio
            .setResolution(1000, 750) // High res for showcase quality
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build()
            .renderImage()
            .writeToImage("ArtGalleryShowcase_ComplexScene");
    }
}
