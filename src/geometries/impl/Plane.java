package geometries.impl;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import java.util.List;

import geometries.api.Geometry;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents an infinite plane in 3D space.
 * <p>
 * A plane is defined either by three non-collinear points or by a point and
 * a normal vector. When constructed from three points, the normal is computed
 * via the cross product of two edge vectors.
 * </p>
 *
 * @author Michael
 */
public final class Plane extends Geometry {

    /**
     * A reference point on the plane.
     */
    private final Point _point;
    /**
     * The outward unit normal of the plane.
     */
    private final Vector _normal;

    /**
     * Constructs a plane through three non-collinear points.
     * <p>
     * The normal is derived from the cross product of the two edge vectors
     * and is normalised before storage.
     * </p>
     *
     * @param p1 first point on the plane
     * @param p2 second point on the plane
     * @param p3 third point on the plane
     * @throws IllegalArgumentException if any two points coincide or all three
     *                                  are collinear
     */
    public Plane(Point p1, Point p2, Point p3) {
        _point = p1;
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
    public Vector getNormal(Point notused) {
        return _normal;
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        Vector v = ray.direction();
        double nv = _normal.dotProduct(v);
        // Ray is parallel to the plane (including when it lies inside the plane)
        if (isZero(nv)) return null;

        // Compute t = n·(Q - P₀) / n·v
        // Guard against P₀ == _point (subtract would throw for zero vector)
        Vector qMinusP0;
        try {
            qMinusP0 = _point.subtract(ray.origin());
        } catch (IllegalArgumentException e) {
            // Ray origin coincides with the reference point → t = 0 → no forward intersection
            return null;
        }

        double t = alignZero(_normal.dotProduct(qMinusP0) / nv);
        return t <= 0 ? null : List.of(ray.getPoint(t));
    }

    @Override
    public String toString() {
        return "Plane[point=" + _point + ", normal=" + _normal + "]";
    }
}
