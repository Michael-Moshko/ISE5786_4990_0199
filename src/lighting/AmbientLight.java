package lighting;

import primitives.Color;

/**
 * Represents ambient light in a scene.
 * <p>
 * Ambient light hits every point in the scene equally, with no regard to
 * direction or position. It is the simplest kind of light.
 * </p>
 * <p>
 * This class is immutable.
 * </p>
 */
public final class AmbientLight {

    /**
     * Constant for "no ambient light" — intensity is black (zero).
     * Use this as the default instead of {@code null}.
     */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /** The colour and strength of this ambient light. */
    private final Color _intensity;

    /**
     * Creates an ambient light with the given intensity.
     *
     * @param intensity the colour and strength of the light
     */
    public AmbientLight(Color intensity) {
        _intensity = intensity;
    }

    /**
     * Returns the intensity of this ambient light.
     *
     * @return the colour and strength of the light
     */
    public Color getIntensity() {
        return _intensity;
    }
}
