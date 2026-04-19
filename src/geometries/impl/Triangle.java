package geometries.impl;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import java.util.List;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a triangle in 3D space.
 * <p>
 * A triangle is a convex polygon with exactly three vertices.
 * The intersection calculation uses the Möller–Trumbore algorithm,
 * which computes the intersection directly via barycentric coordinates
 * without an explicit plane step.
 * </p>
 *
 * @author Michael
 */
public final class Triangle extends Polygon {

    /**
     * Constructs a triangle from three vertices.
     *
     * @param p1 first vertex
     * @param p2 second vertex
     * @param p3 third vertex
     * @throws IllegalArgumentException if the vertices are collinear or
     *                                  otherwise do not form a valid triangle
     */
    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        Point p0 = ray.origin();
        Vector v  = ray.direction();

        Point p1 = _vertices.get(0);
        Point p2 = _vertices.get(1);
        Point p3 = _vertices.get(2);

        // Edge vectors from p1
        Vector edge1 = p2.subtract(p1);
        Vector edge2 = p3.subtract(p1);

        // Möller–Trumbore: h = v × edge2
        Vector h = v.crossProduct(edge2);
        double a = edge1.dotProduct(h);

        // Ray is parallel to the triangle plane (or degenerate)
        if (isZero(a)) return null;

        double f = 1.0 / a;

        // Vector from p1 to ray origin
        Vector s;
        try {
            s = p0.subtract(p1);
        } catch (IllegalArgumentException e) {
            // Ray origin is p1 — barycentric u = 0, check remaining parameters
            s = null;
        }

        double u;
        if (s == null) {
            u = 0;
        } else {
            u = f * s.dotProduct(h);
        }

        // u outside [0,1] → outside triangle (reject edge/vertex contacts with == 0 or == 1)
        if (alignZero(u) <= 0 || alignZero(u - 1) >= 0) return null;

        // q = s × edge1
        Vector q;
        if (s == null) {
            // s is zero vector, so q = 0 × edge1 = 0, which is not valid
            return null;
        }
        try {
            q = s.crossProduct(edge1);
        } catch (IllegalArgumentException e) {
            return null;
        }

        double vCoord = f * v.dotProduct(q);

        // v outside [0,1] or u+v > 1 → outside triangle
        if (alignZero(vCoord) <= 0 || alignZero(u + vCoord - 1) >= 0) return null;

        // Compute t (parameter along the ray)
        double t = alignZero(f * edge2.dotProduct(q));

        // Only forward intersections (t > 0)
        return t <= 0 ? null : List.of(ray.getPoint(t));
    }
}
