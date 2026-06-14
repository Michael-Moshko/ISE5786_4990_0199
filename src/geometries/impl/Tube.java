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
        Vector dir = ray.direction();
        Vector v = _axis.direction();
        Point p0 = _axis.origin();

        // 1. Calculate dirOrthogonal = dir - (dir . v) * v
        double dirDotV = dir.dotProduct(v);
        Vector dirOrthogonal = null;
        if (primitives.Util.isZero(dirDotV)) {
            dirOrthogonal = dir;
        } else {
            Vector vProj = v.scale(dirDotV);
            try {
                dirOrthogonal = dir.subtract(vProj);
            } catch (IllegalArgumentException e) {
                // dir is parallel to v
            }
        }

        // If ray is parallel to the tube axis, there are no intersections.
        if (dirOrthogonal == null || primitives.Util.isZero(dirOrthogonal.lengthSquared())) {
            return null;
        }

        // 2. Calculate deltaP = P - P0
        Vector deltaP = null;
        try {
            deltaP = ray.origin().subtract(p0);
        } catch (IllegalArgumentException e) {
            // ray origin is exactly at P0
        }

        // 3. Calculate dpOrthogonal = deltaP - (deltaP . v) * v
        Vector dpOrthogonal = null;
        if (deltaP != null) {
            double dpDotV = deltaP.dotProduct(v);
            if (primitives.Util.isZero(dpDotV)) {
                dpOrthogonal = deltaP;
            } else {
                Vector dpProj = v.scale(dpDotV);
                try {
                    dpOrthogonal = deltaP.subtract(dpProj);
                } catch (IllegalArgumentException e) {
                    // deltaP is parallel to v
                }
            }
        }

        // 4. Set up the quadratic equation: A * t^2 + B * t + C = 0
        double a = dirOrthogonal.lengthSquared();
        double b = 0;
        if (dpOrthogonal != null) {
            b = 2 * dirOrthogonal.dotProduct(dpOrthogonal);
        }
        double c = -_radiusSquared;
        if (dpOrthogonal != null) {
            c += dpOrthogonal.lengthSquared();
        }

        double discriminant = primitives.Util.alignZero(b * b - 4 * a * c);
        if (discriminant <= 0) {
            return null; // No intersections or only one tangent point
        }

        double sqrtD = Math.sqrt(discriminant);
        double t1 = primitives.Util.alignZero((-b - sqrtD) / (2 * a));
        double t2 = primitives.Util.alignZero((-b + sqrtD) / (2 * a));

        List<Intersection> result = null;
        if (t1 > 0 && primitives.Util.alignZero(t1 - maxDistance) <= 0) {
            result = new java.util.ArrayList<>();
            result.add(new Intersection(this, ray.getPoint(t1)));
        }
        if (t2 > 0 && primitives.Util.alignZero(t2 - maxDistance) <= 0) {
            if (result == null) {
                result = new java.util.ArrayList<>();
            }
            result.add(new Intersection(this, ray.getPoint(t2)));
        }

        return result;
    }

    @Override
    public String toString() {
        return "Tube[axis=" + _axis + ", radius=" + _radius + "]";
    }
}
