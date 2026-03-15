package primitives;

import java.util.Objects;

/**
 * Represents an immutable point in a 3D Cartesian coordinate system.
 * <p>
 * A point defines a position in space. Arithmetic operations with vectors
 * produce new points or vectors; the original point is never modified.
 * </p>
 *
 * @author Michael
 */
public class Point {

    /** The origin point (0, 0, 0). */
    public static final Point ZERO = new Point(Double3.ZERO);

    /** The (x, y, z) coordinates of this point. */
    protected final Double3 _xyz;

    /**
     * Constructs a point from three coordinate values.
     *
     * @param x the x coordinate
     * @param y the y coordinate
     * @param z the z coordinate
     */
    public Point(double x, double y, double z) {
        _xyz = new Double3(x, y, z);
    }

    /**
     * Constructs a point from a {@link Double3} coordinate container.
     *
     * @param xyz the coordinate container
     */
    public Point(Double3 xyz) {
        _xyz = xyz;
    }

    /**
     * Returns the vector from {@code other} to this point.
     *
     * @param other the tail point of the resulting vector
     * @return a vector pointing from {@code other} to
     *         this point
     * @throws IllegalArgumentException if the two points are identical
     *                                  (result would be the zero vector)
     */
    public Vector subtract(Point other) {
        return new Vector(_xyz.subtract(other._xyz));
    }

    /**
     * Returns a new point obtained by shifting this point by the given vector.
     *
     * @param vector the displacement vector
     * @return the translated point
     */
    public Point add(Vector vector) {
        return new Point(_xyz.add(vector._xyz));
    }

    /**
     * Returns the squared Euclidean distance between this point and another.
     * <p>
     * Prefer this method over {@link #distance(Point)} when only a comparison
     * is needed, as it avoids a square root computation.
     * </p>
     *
     * @param other the other point
     * @return the squared distance between the two points
     */
    public double distanceSquared(Point other) {
        double dx = _xyz._d1() - other._xyz._d1();
        double dy = _xyz._d2() - other._xyz._d2();
        double dz = _xyz._d3() - other._xyz._d3();
        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Returns the Euclidean distance between this point and another.
     *
     * @param other the other point
     * @return the distance between the two points
     */
    public double distance(Point other) {
        return Math.sqrt(distanceSquared(other));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        return _xyz.equals(((Point) obj)._xyz);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_xyz);
    }

    @Override
    public String toString() {
        return "" + _xyz;
    }
}
