package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * A light source that is infinitely far away, like the sun.
 * <p>
 * Because the light is so far away, every point in the scene receives the
 * same direction and the same strength of light. There is no falloff with
 * distance.
 * </p>
 */
public final class DirectionalLight extends Light implements LightSource {

    /** The direction the light is travelling (unit vector). */
    private final Vector _direction;

    /**
     * Creates a directional light with the given colour and direction.
     *
     * @param intensity the colour and strength of the light
     * @param direction the direction the light is travelling
     *                  (will be normalised before storing)
     */
    public DirectionalLight(Color intensity, Vector direction) {
        super(intensity);
        _direction = direction.normalize();
    }

    /**
     * Returns the direction from this light toward the given point.
     * <p>
     * For a directional light this is always the same stored direction,
     * regardless of which point is being lit.
     * </p>
     *
     * @param point the point being lit (not used)
     * @return the unit direction vector of this light
     */
    @Override
    public Vector getL(Point point) {
        return _direction;
    }

    /**
     * Returns the colour and strength of the light at the given point.
     * <p>
     * For a directional light the intensity does not change with distance,
     * so this always returns the original intensity.
     * </p>
     *
     * @param point the point being lit (not used)
     * @return the original light intensity
     */
    @Override
    public Color getIntensity(Point point) {
        return getIntensity();
    }

    /**
     * Returns infinity because a directional light has no fixed position.
     * <p>
     * There is no point in space where a directional light is located, so
     * its distance from any point is considered infinite.
     * </p>
     *
     * @param point the point to measure from (not used)
     * @return {@link Double#POSITIVE_INFINITY}
     */
    @Override
    public double getDistance(Point point) {
        return Double.POSITIVE_INFINITY;
    }
}
