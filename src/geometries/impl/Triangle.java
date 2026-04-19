package geometries.impl;

import static primitives.Util.alignZero;

import java.util.List;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a triangle in 3D space.
 * <p>
 * A triangle is a flat shape with exactly three corners.
 * Unlike the general {@link Polygon}, the triangle uses a faster
 * inside-test based on the three edges.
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
        // First check if the ray hits the flat plane the triangle lies in
        List<Point> planeHit = _plane.findIntersections(ray);
        if (planeHit == null) return null;

        Point p = planeHit.getFirst();
        Vector n = _plane.getNormal(p);

        Point p1 = _vertices.get(0);
        Point p2 = _vertices.get(1);
        Point p3 = _vertices.get(2);

        // Edge vectors along the triangle sides
        Vector v1 = p2.subtract(p1);
        Vector v2 = p3.subtract(p2);
        Vector v3 = p1.subtract(p3);

        // Vectors from each corner to the hit point.
        // If the hit point is exactly on a corner, subtract() throws (zero vector) — return null.
        Vector u1, u2, u3;
        try { u1 = p.subtract(p1); } catch (IllegalArgumentException e) { return null; }
        try { u2 = p.subtract(p2); } catch (IllegalArgumentException e) { return null; }
        try { u3 = p.subtract(p3); } catch (IllegalArgumentException e) { return null; }

        // Check that all three edge cross-products point the same way as the normal.
        // If any of them is zero, the hit point is on an edge or corner — return null.
        double d1, d2, d3;
        try {
            d1 = alignZero(v1.crossProduct(u1).dotProduct(n));
            d2 = alignZero(v2.crossProduct(u2).dotProduct(n));
            d3 = alignZero(v3.crossProduct(u3).dotProduct(n));
        } catch (IllegalArgumentException e) {
            return null; // hit point is on a corner — treat as boundary, no intersection
        }

        // Point is on an edge or corner — no intersection per project rules
        if (d1 == 0 || d2 == 0 || d3 == 0) return null;

        // All signs match — the hit point is strictly inside the triangle
        return (d1 > 0 && d2 > 0 && d3 > 0) || (d1 < 0 && d2 < 0 && d3 < 0)
               ? List.of(p) : null;
    }
}
