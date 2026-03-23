package geometries.impl;

import static primitives.Util.isZero;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents an infinite tube (a cylinder without caps) in 3D space,
 * defined by a central axis ray and a radius.
 *
 * @author Michael
 */
public class Tube extends RadialGeometry {

    /** The central axis of the tube. */
    protected final Ray _axis;

    /**
     * Constructs a tube with the given radius and axis ray.
     *
     * @param radius the radius of the tube
     * @param axis   the central axis of the tube
     */
    public Tube(double radius, Ray axis) {
        super(radius);
        _axis = axis;
    }

    @Override
    public Vector getNormal(Point point) {
        double t = _axis.direction().dotProduct(point.subtract(_axis.origin()));
        Point projection = isZero(t) ? _axis.origin() : _axis.origin().add(_axis.direction().scale(t));
        return point.subtract(projection).normalize();
    }

    @Override
    public String toString() {
        return "Tube[axis=" + _axis + ", radius=" + _radius + "]";
    }
}
