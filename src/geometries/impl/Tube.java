package geometries.impl;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import java.util.List;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents an infinite tube (a cylinder without caps) in 3D space,
 * defined by a central axis ray and a radius.
 * <p>
 * The intersection algorithm solves the quadratic vector equation derived by
 * projecting the ray onto the plane perpendicular to the tube axis:
 * </p>
 * <pre>
 *   |w + t·v_⊥|² = r²
 * </pre>
 * <p>
 * where {@code v_⊥} is the component of the ray direction perpendicular to
 * the axis, and {@code w} is the component of (P₀ − A) perpendicular to the
 * axis ({@code A} is the axis origin).
 * </p>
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
        // When t is zero the projection O equals p0 exactly; use it directly.
        Point o = isZero(t) ? p0 : p0.add(dir.scale(t));
        return point.subtract(o).normalize();
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        Vector v  = ray.direction();
        Vector va = _axis.direction();

        // Component of v perpendicular to the axis
        // vPerp = v - (v·va)·va
        double vDotVa = v.dotProduct(va);

        Vector vPerp;
        try {
            if (isZero(vDotVa)) {
                vPerp = v;
            } else {
                vPerp = v.add(va.scale(-vDotVa));
            }
        } catch (IllegalArgumentException e) {
            // v is parallel to the axis — ray inside the tube or along the surface, no intersections
            return null;
        }

        // Component of (P0 - A) perpendicular to the axis, where A = axis origin
        // wPerp = delta - (delta·va)·va, where delta = ray.origin - axis.origin
        Vector wPerp = null;
        Point rayOrigin = ray.origin();
        Point axisOrigin = _axis.origin();

        try {
            Vector delta = rayOrigin.subtract(axisOrigin);
            double deltaDotVa = delta.dotProduct(va);
            try {
                if (isZero(deltaDotVa)) {
                    wPerp = delta;
                } else {
                    wPerp = delta.add(va.scale(-deltaDotVa));
                }
            } catch (IllegalArgumentException e) {
                // delta is parallel to axis: wPerp = zero → ray origin is on axis
                wPerp = null;
            }
        } catch (IllegalArgumentException e) {
            // ray origin == axis origin, delta = 0, wPerp = null
            wPerp = null;
        }

        // Quadratic coefficients: a·t² + b·t + c = 0
        double a = vPerp.lengthSquared();
        // a should never be zero at this point (handled above), but guard anyway
        if (isZero(a)) return null;

        double b = wPerp == null ? 0 : 2 * vPerp.dotProduct(wPerp);
        double c = wPerp == null ? -_radiusSquared : wPerp.lengthSquared() - _radiusSquared;

        double discriminant = alignZero(b * b - 4 * a * c);
        if (discriminant < 0) return null;

        double sqrtD = Math.sqrt(discriminant);
        double t1 = alignZero((-b - sqrtD) / (2 * a));
        double t2 = alignZero((-b + sqrtD) / (2 * a));

        // Tangent: single root (discriminant == 0)
        if (isZero(t1 - t2)) {
            return t1 <= 0 ? null : List.of(ray.getPoint(t1));
        }

        // No forward intersections
        if (t2 <= 0) return null;
        if (t1 <= 0) return List.of(ray.getPoint(t2));
        return List.of(ray.getPoint(t1), ray.getPoint(t2));
    }

    @Override
    public String toString() {
        return "Tube[axis=" + _axis + ", radius=" + _radius + "]";
    }
}
