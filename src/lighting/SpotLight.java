package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

/**
 * A point light that shines in a specific direction (like a spotlight or flashlight).
 * <p>
 * In addition to the distance falloff of a regular {@link PointLight}, the
 * strength of this light also depends on how closely a point lines up with
 * the spotlight's direction.
 * Points directly in front receive full light; points off to the side or
 * behind receive less or no light.
 * </p>
 * <p>
 * An optional narrow-beam exponent can be set to focus the beam into a
 * tighter cone. The higher the exponent, the sharper the edge of the beam.
 * </p>
 */
public final class SpotLight extends PointLight {

    /** The direction the spotlight is pointing (unit vector). */
    private final Vector _direction;

    /**
     * The exponent used to narrow the beam.
     * A value of 1 gives a regular spotlight.
     * Higher values focus the beam into a tighter cone.
     */
    private int _narrowBeam = 1;

    /**
     * Creates a spotlight at the given position, pointing in the given direction.
     *
     * @param intensity  the colour and strength of the light
     * @param position   the position of the light in the scene
     * @param direction  the direction the light is pointing
     *                   (will be normalised before storing)
     */
    public SpotLight(Color intensity, Point position, Vector direction) {
        super(intensity, position);
        _direction = direction.normalize();
    }

    /**
     * Sets the narrow-beam exponent to focus the light into a tighter cone.
     * <p>
     * A value of 1 gives normal spotlight behaviour.
     * Higher values create a sharper, more focused beam.
     * </p>
     *
     * @param narrowBeam the exponent for the beam focus (must be at least 1)
     * @return this light, to allow chained calls
     */
    public SpotLight setNarrowBeam(int narrowBeam) {
        _narrowBeam = narrowBeam;
        return this;
    }

    // Override the attenuation setters so they return SpotLight (not PointLight),
    // which keeps method chaining working when called on a SpotLight variable.

    @Override
    public SpotLight setKc(double kC) {
        return (SpotLight) super.setKc(kC);
    }

    @Override
    public SpotLight setKl(double kL) {
        return (SpotLight) super.setKl(kL);
    }

    @Override
    public SpotLight setKq(double kQ) {
        return (SpotLight) super.setKq(kQ);
    }

    /**
     * Returns the colour and strength of the light as it arrives at the given point.
     * <p>
     * Starts with the point-light intensity (which includes distance attenuation),
     * then scales it by how closely the point lines up with the spotlight direction.
     * If the point is behind the spotlight, the intensity is zero (black).
     * </p>
     *
     * @param point the point being lit
     * @return the light intensity at the point
     */
    @Override
    public Color getIntensity(Point point) {
        // If the point is at the light's position, getL would throw; delegate to PointLight.
        Vector l;
        try {
            l = getL(point);
        } catch (IllegalArgumentException e) {
            return super.getIntensity(point);
        }
        // Angle factor: how closely the lit direction lines up with the spotlight direction
        double factor = _direction.dotProduct(l);
        if (factor <= 0)
            return Color.BLACK;
        // Apply the narrow-beam exponent to focus the beam
        if (_narrowBeam != 1)
            factor = Math.pow(factor, _narrowBeam);
        return super.getIntensity(point).scale(factor);
    }
}
