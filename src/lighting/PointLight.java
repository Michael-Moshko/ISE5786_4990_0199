package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * A light source at a specific position in the scene.
 * <p>
 * The light radiates in all directions from its position.
 * Its strength decreases with distance according to the formula:
 * <br>
 * {@code intensity / (kC + kL * d + kQ * d^2)}
 * <br>
 * where {@code d} is the distance from the light to the point being lit,
 * and {@code kC}, {@code kL}, {@code kQ} are attenuation coefficients.
 * </p>
 */
public class PointLight extends Light implements LightSource {

    /** The position of this light in the scene. */
    private final Point _position;

    /** Constant attenuation coefficient. Default is 1 (no extra attenuation). */
    private double _kC = 1;

    /** Linear attenuation coefficient. Default is 0 (no linear attenuation). */
    private double _kL = 0;

    /** Quadratic attenuation coefficient. Default is 0 (no quadratic attenuation). */
    private double _kQ = 0;

    /**
     * Creates a point light at the given position with the given colour.
     *
     * @param intensity the colour and strength of the light
     * @param position  the position of the light in the scene
     */
    public PointLight(Color intensity, Point position) {
        super(intensity);
        _position = position;
    }

    /**
     * Sets the constant attenuation coefficient.
     *
     * @param kC the constant attenuation factor (must be positive)
     * @return this light, to allow chained calls
     */
    public PointLight setKc(double kC) {
        _kC = kC;
        return this;
    }

    /**
     * Sets the linear attenuation coefficient.
     *
     * @param kL the linear attenuation factor
     * @return this light, to allow chained calls
     */
    public PointLight setKl(double kL) {
        _kL = kL;
        return this;
    }

    /**
     * Sets the quadratic attenuation coefficient.
     *
     * @param kQ the quadratic attenuation factor
     * @return this light, to allow chained calls
     */
    public PointLight setKq(double kQ) {
        _kQ = kQ;
        return this;
    }

    /**
     * Returns the direction from this light toward the given point.
     * <p>
     * The returned vector is a unit vector pointing from the light position
     * toward the given point.
     * If the point is exactly at the light's position, the underlying vector
     * construction will throw an {@link IllegalArgumentException} because a
     * zero vector is not allowed.
     * </p>
     *
     * @param point the point being lit
     * @return unit vector from the light position toward the point
     * @throws IllegalArgumentException if the point is at the light's position
     */
    @Override
    public Vector getL(Point point) {
        return point.subtract(_position).normalize();
    }

    /**
     * Returns the colour and strength of the light as it arrives at the given point.
     * <p>
     * If the point is exactly at the light's position (distance is zero),
     * the original intensity is returned directly to avoid division by zero.
     * </p>
     *
     * @param point the point being lit
     * @return the light intensity at the point after distance attenuation
     */
    @Override
    public Color getIntensity(Point point) {
        double distSquared = _position.distanceSquared(point);
        // If the point is right at the light, return the original intensity
        if (distSquared == 0)
            return getIntensity();
        double dist = Math.sqrt(distSquared);
        double attenuation = _kC + _kL * dist + _kQ * distSquared;
        return getIntensity().scale(1.0 / attenuation);
    }

    /**
     * Returns the distance from this light to the given point.
     * <p>
     * Shadow rays use this to check only blockers that are between the
     * intersection point and the light — not objects on the far side of the light.
     * </p>
     *
     * @param point the point to measure from
     * @return the distance from this light's position to the point
     */
    @Override
    public double getDistance(Point point) {
        return _position.distance(point);
    }
}
