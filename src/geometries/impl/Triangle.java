package geometries.impl;

import static primitives.Util.alignZero;

import java.util.List;

import geometries.api.Intersectable.Intersection;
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
     * @throws IllegalArgumentException if the vertices are not valid triangle vertices
     */
    public Triangle(Point p1, Point p2, Point p3) {
        super(p1, p2, p3);
    }

    @Override
    protected List<Intersection> calcIntersectionsHelper(Ray ray) {
        // Find the intersection with the supporting plane first.
        // Use findIntersections (backward-compatible) to get the point only.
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

        // Vectors from each vertex to the intersection point.
        // If the point is exactly at a vertex, subtract() throws (zero vector) → return null.
        Vector u1, u2, u3;
        try { u1 = p.subtract(p1); } catch (IllegalArgumentException e) { return null; }
        try { u2 = p.subtract(p2); } catch (IllegalArgumentException e) { return null; }
        try { u3 = p.subtract(p3); } catch (IllegalArgumentException e) { return null; }

        // Cross products of edge × vertex-to-point; must all have same sign w.r.t. n.
        // If the result is a zero vector the point is on a boundary — return null.
        double d1, d2, d3;
        try {
            d1 = alignZero(v1.crossProduct(u1).dotProduct(n));
            d2 = alignZero(v2.crossProduct(u2).dotProduct(n));
            d3 = alignZero(v3.crossProduct(u3).dotProduct(n));
        } catch (IllegalArgumentException e) {
            return null; // intersection point is on a vertex → on boundary
        }

        // Point is on an edge or vertex → no intersection per project rules
        if (d1 == 0 || d2 == 0 || d3 == 0) return null;

        // All same sign → point is strictly inside the triangle
        return (d1 > 0 && d2 > 0 && d3 > 0) || (d1 < 0 && d2 < 0 && d3 < 0)
               // Use 'this' (the triangle), not the plane
               ? List.of(new Intersection(this, p)) : null;
    }
}
