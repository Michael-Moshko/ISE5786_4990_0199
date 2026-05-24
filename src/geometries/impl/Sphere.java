package geometries.impl;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import java.util.List;

import geometries.api.Intersectable.Intersection;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a sphere in 3D space, defined by a center point and a radius.
 *
 * @author Michael
 */
public final class Sphere extends RadialGeometry {

    /** The center point of the sphere. */
    private final Point _center;

    /**
     * Constructs a sphere with the given center and radius.
     *
     * @param center the center point of the sphere
     * @param radius the radius of the sphere
     */
    public Sphere(Point center, double radius) {
        super(radius);
        _center = center;
    }

    @Override
    public Vector getNormal(Point point) {
        return point.subtract(_center).normalize();
    }

    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        Point p0 = ray.origin();
        Vector v = ray.direction();

        // Vector from the ray start to the sphere center
        Vector u;
        try {
            u = _center.subtract(p0);
        } catch (IllegalArgumentException e) {
            // Ray starts exactly at the center — one hit at the far surface
            double t = _radius;
            if (alignZero(t - maxDistance) > 0) return null;
            return List.of(new Intersection(this, ray.getPoint(t)));
        }

        // How far along the ray is the closest point to the center
        double tm = v.dotProduct(u);
        // Squared distance from the center to the ray line
        double dSquared = u.lengthSquared() - tm * tm;
        // Ray misses the sphere completely — stop here
        double thSquared = alignZero(_radiusSquared - dSquared);
        if (thSquared < 0) return null;

        double th = Math.sqrt(thSquared);
        double t1 = alignZero(tm - th);
        double t2 = alignZero(tm + th);

        // Both hits are behind the ray start — nothing to return
        if (t2 <= 0) return null;

        boolean t1Valid = t1 > 0 && alignZero(t1 - maxDistance) <= 0;
        boolean t2Valid = alignZero(t2 - maxDistance) <= 0;

        // First hit is behind the ray start — check only second hit
        if (t1 <= 0)
            return t2Valid ? List.of(new Intersection(this, ray.getPoint(t2))) : null;
        // Ray just touches the surface at one point (tangent)
        if (isZero(t1 - t2))
            return t1Valid ? List.of(new Intersection(this, ray.getPoint(t1))) : null;
        // Two distinct hits — include those within maxDistance
        if (t1Valid && t2Valid)
            return List.of(new Intersection(this, ray.getPoint(t1)),
                           new Intersection(this, ray.getPoint(t2)));
        if (t1Valid)
            return List.of(new Intersection(this, ray.getPoint(t1)));
        if (t2Valid)
            return List.of(new Intersection(this, ray.getPoint(t2)));
        return null;
    }

    @Override
    public String toString() {
        return "Sphere[center=" + _center + ", radius=" + _radius + "]";
    }
}
