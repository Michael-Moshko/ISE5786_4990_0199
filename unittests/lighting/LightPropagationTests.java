package lighting;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * Unit tests for the light propagation methods of
 * {@link DirectionalLight}, {@link PointLight}, and {@link SpotLight}.
 * <p>
 * These tests check {@code getL(Point)} and {@code getIntensity(Point)}
 * directly, without rendering any image.
 * </p>
 */
class LightPropagationTests {

    /** A small tolerance for floating-point comparisons. */
    private static final double DELTA = 1e-10;

    // -----------------------------------------------------------------------
    // DirectionalLight
    // -----------------------------------------------------------------------

    /**
     * Tests {@link DirectionalLight#getL(Point)} and
     * {@link DirectionalLight#getIntensity(Point)}.
     */
    @Test
    void testDirectionalLightGetL() {
        Vector direction = new Vector(1, 0, 0);
        DirectionalLight light = new DirectionalLight(new Color(100, 200, 300), direction);

        // ============ Equivalence Partitions Tests ==============
        // TC01: The direction is always the same, regardless of the point
        assertEquals(direction.normalize(), light.getL(new Point(5, 3, 7)),
                "DirectionalLight.getL() should return the stored direction for any point");
    }

    /**
     * Tests that {@link DirectionalLight#getIntensity(Point)} returns the
     * original intensity for any point (no distance attenuation).
     */
    @Test
    void testDirectionalLightGetIntensity() {
        Color intensity = new Color(100, 200, 150);
        DirectionalLight light = new DirectionalLight(intensity, new Vector(0, 0, -1));

        // ============ Equivalence Partitions Tests ==============
        // TC01: Intensity is the same for any point (directional lights have no falloff)
        assertEquals(intensity, light.getIntensity(new Point(10, 20, 30)),
                "DirectionalLight.getIntensity() should return original intensity for any point");
    }

    // -----------------------------------------------------------------------
    // PointLight
    // -----------------------------------------------------------------------

    /**
     * Tests {@link PointLight#getL(Point)}.
     */
    @Test
    void testPointLightGetL() {
        Point lightPosition = new Point(0, 0, 0);
        PointLight light = new PointLight(new Color(255, 255, 255), lightPosition);

        // ============ Equivalence Partitions Tests ==============
        // TC01: A point in front of the light — the returned vector should point
        //       from the light toward the point and have length 1
        Point target = new Point(3, 4, 0);
        Vector l = light.getL(target);
        assertEquals(1.0, l.length(), DELTA,
                "PointLight.getL() should return a unit vector");
        assertEquals(new Vector(3, 4, 0).normalize(), l,
                "PointLight.getL() should point from the light position toward the given point");

        // =============== Boundary Values Tests ==================
        // TC02: The point is exactly at the light position — getL should throw
        //       because the resulting vector would be zero
        assertThrows(IllegalArgumentException.class,
                () -> light.getL(lightPosition),
                "PointLight.getL() should throw when the point is at the light position");
    }

    /**
     * Tests {@link PointLight#getIntensity(Point)}.
     */
    @Test
    @SuppressWarnings("java:S109")
    void testPointLightGetIntensity() {
        Color intensity = new Color(800, 800, 800);
        Point lightPosition = new Point(0, 0, 0);
        // Use only a constant attenuation of 1 to make the expected value easy to compute
        PointLight light = new PointLight(intensity, lightPosition).setKc(1).setKl(0).setKq(0);

        // ============ Equivalence Partitions Tests ==============
        // TC01: A point at distance 1 — intensity should equal the original (kC=1, d=1, kL=kQ=0)
        Color result = light.getIntensity(new Point(1, 0, 0));
        // attenuation = kC + kL*d + kQ*d^2 = 1 + 0 + 0 = 1
        assertEquals(intensity.reduce(1), result,
                "PointLight.getIntensity() should apply distance attenuation correctly");

        // =============== Boundary Values Tests ==================
        // TC02: The point is at the light position — should return the original intensity
        assertEquals(intensity, light.getIntensity(lightPosition),
                "PointLight.getIntensity() should return original intensity when distance is zero");
    }

    // -----------------------------------------------------------------------
    // SpotLight
    // -----------------------------------------------------------------------

    /**
     * Tests {@link SpotLight#getL(Point)}.
     */
    @Test
    void testSpotLightGetL() {
        Point lightPosition = new Point(0, 0, 0);
        Vector spotDirection = new Vector(0, 0, -1);
        SpotLight light = new SpotLight(new Color(255, 255, 255), lightPosition, spotDirection);

        // ============ Equivalence Partitions Tests ==============
        // TC01: A point in front of the light — the result is the same as for PointLight
        Point target = new Point(0, 0, -5);
        Vector l = light.getL(target);
        assertEquals(1.0, l.length(), DELTA,
                "SpotLight.getL() should return a unit vector");
        assertEquals(new Vector(0, 0, -5).normalize(), l,
                "SpotLight.getL() should point from the light toward the given point");

        // =============== Boundary Values Tests ==================
        // TC02: The point is exactly at the light position — should throw (zero vector)
        assertThrows(IllegalArgumentException.class,
                () -> light.getL(lightPosition),
                "SpotLight.getL() should throw when the point is at the light position");
    }

    /**
     * Tests {@link SpotLight#getIntensity(Point)}.
     */
    @Test
    @SuppressWarnings("java:S109")
    void testSpotLightGetIntensity() {
        Point lightPosition = new Point(0, 0, 0);
        Vector spotDirection = new Vector(0, 0, -1);
        Color rawIntensity = new Color(200, 200, 200);
        // Use kC=1, kL=0, kQ=0 for easy calculation
        SpotLight light = new SpotLight(rawIntensity, lightPosition, spotDirection)
                .setKc(1).setKl(0).setKq(0);

        // ============ Equivalence Partitions Tests ==============
        // TC01: A point directly in front of the spotlight (dot = 1) — intensity is positive
        Color frontResult = light.getIntensity(new Point(0, 0, -5));
        assertNotNull(frontResult, "SpotLight.getIntensity() should not return null for a point in front");
        assertFalse(frontResult.equals(Color.BLACK),
                "SpotLight.getIntensity() should return positive intensity for a point in front");

        // TC02: A point behind the spotlight (dot product is negative) — intensity should be black
        Color backResult = light.getIntensity(new Point(0, 0, 5));
        assertEquals(Color.BLACK, backResult,
                "SpotLight.getIntensity() should return black for a point behind the spotlight");

        // =============== Boundary Values Tests ==================
        // TC03: The point is at the light position — should return the original intensity
        assertEquals(rawIntensity, light.getIntensity(lightPosition),
                "SpotLight.getIntensity() should return original intensity when point is at the light");

        // TC04: The point is exactly at 90 degrees to the spotlight direction —
        //       the dot product of l and direction is 0, so intensity should be black
        Color sideResult = light.getIntensity(new Point(5, 0, 0));
        assertEquals(Color.BLACK, sideResult,
                "SpotLight.getIntensity() should return black when the point is at 90° to the spotlight direction");
    }
}
