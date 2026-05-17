package lighting;

import primitives.Color;

/**
 * Base class for all light sources.
 * <p>
 * Stores the original colour and strength of the light.
 * Subclasses may apply further calculations (such as distance falloff)
 * when they compute how much light actually reaches a point in the scene.
 * </p>
 */
abstract class Light {

    /** The original colour and strength of this light. */
    protected final Color _intensity;

    /**
     * Sets up this light with the given colour and strength.
     *
     * @param intensity the original colour and strength of the light
     */
    protected Light(Color intensity) {
        _intensity = intensity;
    }

    /**
     * Returns the original colour and strength of this light.
     * <p>
     * This value does not depend on any point in the scene.
     * For light sources that dim with distance, use the
     * {@code getIntensity(Point)} method from {@link LightSource} instead.
     * </p>
     *
     * @return the original light intensity
     */
    public Color getIntensity() {
        return _intensity;
    }
}
