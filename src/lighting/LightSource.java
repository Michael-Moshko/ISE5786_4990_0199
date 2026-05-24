package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * A light source that has a real position or direction in the scene.
 * <p>
 * Each implementing class knows how to compute:
 * <ul>
 *   <li>The direction from the light to any point in the scene.</li>
 *   <li>The strength of the light as it arrives at any point in the scene.</li>
 * </ul>
 * </p>
 * <p>
 * Note: unlike the plain {@code getIntensity()} getter in {@link Light},
 * the methods here perform real calculations and may vary per point.
 * </p>
 */
public interface LightSource {

    /**
     * Returns the direction from this light source toward the given point.
     * <p>
     * The returned vector is always a unit vector (length = 1).
     * </p>
     *
     * @param point the point being lit
     * @return unit vector pointing from the light toward the point
     */
    Vector getL(Point point);

    /**
     * Returns the colour and strength of the light as it arrives at the given point.
     * <p>
     * This value may be weaker than the original intensity due to distance
     * or direction effects, depending on the type of light source.
     * </p>
     *
     * @param point the point being lit
     * @return the light intensity at the point
     */
    Color getIntensity(Point point);

    /**
     * Returns the distance from this light source to the given point.
     * <p>
     * Shadow rays use this to avoid counting blockers that are farther away than
     * the light itself.
     * </p>
     * <p>
     * For a directional light, which has no fixed position, this returns
     * {@link Double#POSITIVE_INFINITY}.
     * </p>
     *
     * @param point the point to measure from
     * @return the distance to the light, or infinity for directional lights
     */
    double getDistance(Point point);
}
