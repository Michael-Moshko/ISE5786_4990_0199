package geometries.impl;

import geometries.api.Geometry;
import primitives.Point;
import primitives.Vector;

/**
 * Represents an infinite plane in 3D space.
 * <p>
 * A plane is defined either by three non-collinear points or by a point and
 * a normal vector. When constructed from three points, the normal is not yet
 * computed (deferred to a later stage).
 * </p>
 *
 * @author Michael
 */
public final class Plane extends Geometry {

    /** A point on the plane. */
    private final Point _point;
    /** The outward unit normal of the plane. */
    private final Vector _normal;

    /**
     * Constructs a plane through three non-collinear points.
     * <p>
     * At this stage only the first point is stored; the normal computation
     * will be completed in a later stage.
     * </p>
     *
     * @param p1 first point on the plane
     * @param p2 second point on the plane
     * @param p3 third point on the plane
     */
    public Plane(Point p1, Point p2, Point p3) {
        _point  = p1;
        Vector v1 = p2.subtract(p1);
        Vector v2 = p3.subtract(p1);
        _normal = v1.crossProduct(v2).normalize();
    }

    /**
     * Constructs a plane from a point on it and a normal direction.
     * <p>
     * The normal vector is normalized before being stored.
     * </p>
     *
     * @param point  a point on the plane
     * @param normal the normal direction (need not be a unit vector)
     */
    public Plane(Point point, Vector normal) {
        _point = point;
        _normal = normal.normalize();
    }

    @Override
    public Vector getNormal(Point point) {
        return _normal;
    }

    @Override
    public String toString() {
        return "Plane[point=" + _point + ", normal=" + _normal + "]";
    }
}
