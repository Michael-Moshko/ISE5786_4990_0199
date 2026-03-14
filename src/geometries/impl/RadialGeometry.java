package geometries.impl;

import geometries.api.Geometry;

/**
 * Abstract base class for geometric shapes that are defined by a radius.
 * <p>
 * Provides the shared {@code radius} and {@code radiusSquared} fields used
 * by all radial shapes (e.g. {@link Sphere}, {@link Tube}, {@link Cylinder}).
 * </p>
 *
 * @author Michael
 */
public abstract class RadialGeometry extends Geometry {

    /** The radius of this shape. */
    protected final double _radius;
    /** The squared radius, stored to avoid repeated multiplication. */
    protected final double _radiusSquared;

    /**
     * Constructs a radial geometry with the given radius.
     *
     * @param radius the radius of the shape
     */
    protected RadialGeometry(double radius) {
        _radius = radius;
        _radiusSquared = radius * radius;
    }
}
