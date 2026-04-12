package geometries.impl;

import static primitives.Util.alignZero;

import java.util.List;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a triangle in 3D space.
 * <p>
 * A triangle is a convex polygon with exactly three vertices.
 * Unlike the general {@link Polygon}, the triangle uses an efficient
 * edge-based inside-test rather than the general convexity test.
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
        // Find the intersection with the supporting plane first
        List<Point> planeHit = _plane.findIntersections(ray);
        if (planeHit == null) return null;

        Point p = planeHit.get(0);
        Vector n = _plane.getNormal(p);

        Point p1 = _vertices.get(0);
        Point p2 = _vertices.get(1);
        Point p3 = _vertices.get(2);

        // Edge vectors
        Vector v1 = p2.subtract(p1);
        Vector v2 = p3.subtract(p2);
        Vector v3 = p1.subtract(p3);

        // Vectors from vertex to intersection point
        Vector u1 = p.subtract(p1);
        Vector u2 = p.subtract(p2);
        Vector u3 = p.subtract(p3);

        // Cross products of edge × vertex-to-point; must all have same sign w.r.t. n
        double d1 = alignZero(v1.crossProduct(u1).dotProduct(n));
        double d2 = alignZero(v2.crossProduct(u2).dotProduct(n));
        double d3 = alignZero(v3.crossProduct(u3).dotProduct(n));

        // Point is on an edge or vertex → no intersection per project rules
        if (d1 == 0 || d2 == 0 || d3 == 0) return null;

        // All same sign → point is strictly inside the triangle
        return (d1 > 0 && d2 > 0 && d3 > 0) || (d1 < 0 && d2 < 0 && d3 < 0)
               ? List.of(p) : null;
    }
}
