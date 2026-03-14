package primitives;

import java.util.Objects;

import static primitives.Util.isZero;

/**
 * Represents an immutable vector in a 3D Cartesian coordinate system.
 * <p>
 * A vector defines a direction and magnitude. The zero vector (0,0,0) is
 * not allowed and will cause an {@link IllegalArgumentException} to be thrown.
 * </p>
 * <p>
 * All operations return a new {@code Vector}; this object is never modified.
 * </p>
 *
 * @author Michael
 */
public final class Vector extends Point {

    /** Unit vector along the X axis. */
    public static final Vector AXIS_X = new Vector(1, 0, 0);
    /** Unit vector along the Y axis. */
    public static final Vector AXIS_Y = new Vector(0, 1, 0);
    /** Unit vector along the Z axis. */
    public static final Vector AXIS_Z = new Vector(0, 0, 1);

    /**
     * Constructs a vector from three coordinate values.
     *
     * @param x the x component
     * @param y the y component
     * @param z the z component
     * @throws IllegalArgumentException if the resulting vector is the zero vector
     */
    public Vector(double x, double y, double z) {
        this(new Double3(x, y, z));
    }

    /**
     * Constructs a vector from a {@link Double3} coordinate container.
     *
     * @param xyz the coordinate container
     * @throws IllegalArgumentException if the resulting vector is the zero vector
     */
    public Vector(Double3 xyz) {
        super(xyz);
        if (_xyz.equals(Double3.ZERO))
            throw new IllegalArgumentException("Zero vector is not allowed");
    }

    /**
     * Returns the sum of this vector and another vector.
     *
     * @param other the vector to add
     * @return the resulting vector
     * @throws IllegalArgumentException if the result is the zero vector
     */
    public Vector add(Vector other) {
        return new Vector(_xyz.add(other._xyz));
    }

    /**
     * Returns the difference between this vector and another vector.
     *
     * @param other the vector to subtract
     * @return the resulting vector
     * @throws IllegalArgumentException if the result is the zero vector
     */
    public Vector subtract(Vector other) {
        return new Vector(_xyz.subtract(other._xyz));
    }

    /**
     * Returns a new vector scaled by the given scalar.
     *
     * @param t the scaling factor
     * @return the scaled vector
     * @throws IllegalArgumentException if {@code t} is zero
     */
    public Vector scale(double t) {
        if (isZero(t))
            throw new IllegalArgumentException("Cannot scale a vector by zero");
        return new Vector(_xyz.scale(t));
    }

    /**
     * Returns the dot product of this vector and another.
     *
     * @param other the other vector
     * @return the scalar dot product
     */
    public double dotProduct(Vector other) {
        return _xyz._d1() * other._xyz._d1()
                + _xyz._d2() * other._xyz._d2()
                + _xyz._d3() * other._xyz._d3();
    }

    /**
     * Returns the cross product of this vector and another.
     * <p>
     * The resulting vector is perpendicular to both operands.
     * </p>
     *
     * @param other the other vector
     * @return the cross product vector
     * @throws IllegalArgumentException if the two vectors are parallel
     *                                  (result would be the zero vector)
     */
    public Vector crossProduct(Vector other) {
        return new Vector(
                _xyz._d2() * other._xyz._d3() - _xyz._d3() * other._xyz._d2(),
                _xyz._d3() * other._xyz._d1() - _xyz._d1() * other._xyz._d3(),
                _xyz._d1() * other._xyz._d2() - _xyz._d2() * other._xyz._d1());
    }

    /**
     * Returns the squared length (magnitude) of this vector.
     * <p>
     * Prefer this over {@link #length()} when only a comparison is needed,
     * as it avoids a square root computation.
     * </p>
     *
     * @return the squared length of this vector
     */
    public double lengthSquared() {
        return dotProduct(this);
    }

    /**
     * Returns the length (magnitude) of this vector.
     *
     * @return the length of this vector
     */
    public double length() {
        return Math.sqrt(lengthSquared());
    }

    /**
     * Returns a unit vector in the same direction as this vector.
     *
     * @return the normalized vector
     */
    public Vector normalize() {
        return scale(1d / length());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_xyz);
    }

    @Override
    public String toString() {
        return "->" + super.toString();
    }
}
