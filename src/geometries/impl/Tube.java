package geometries.impl;

import java.util.List;

import geometries.api.Intersectable.Intersection;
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
        Vector dir = _axis.direction();
        Point p0 = _axis.origin();
        double t = dir.dotProduct(point.subtract(p0));
        // When t is zero the projection equals p0 exactly; use it directly.
        Point o = primitives.Util.isZero(t) ? p0 : p0.add(dir.scale(t));
        return point.subtract(o).normalize();
    }

    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        // Tube intersection is a bonus; full implementation deferred.
        return null;
    }

    @Override
    public String toString() {
        return "Tube[axis=" + _axis + ", radius=" + _radius + "]";
    }
}
