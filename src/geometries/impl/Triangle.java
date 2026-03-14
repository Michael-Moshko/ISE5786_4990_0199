package geometries.impl;

import primitives.Point;
import primitives.Vector;

/**
 * Represents a triangle in 3D space.
 * <p>
 * A triangle is a convex polygon with exactly three vertices.
 * It inherits all validation and normal computation from {@link Polygon}.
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
}
