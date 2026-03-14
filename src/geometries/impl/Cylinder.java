package geometries.impl;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a finite cylinder (a tube with two flat end caps) in 3D space.
 * <p>
 * A cylinder is a {@link Tube} with a fixed height along its axis.
 * </p>
 *
 * @author Michael
 */
public final class Cylinder extends Tube {

    /** The height of the cylinder along its axis. */
    private final double _height;

    /**
     * Constructs a cylinder with the given radius, axis, and height.
     *
     * @param radius the radius of the cylinder
     * @param axis   the central axis ray of the cylinder
     * @param height the height of the cylinder along the axis direction
     */
    public Cylinder(double radius, Ray axis, double height) {
        super(radius, axis);
        _height = height;
    }

    @Override
    public String toString() {
        return "Cylinder[axis=" + _axis + ", radius=" + _radius + ", height=" + _height + "]";
    }
}
