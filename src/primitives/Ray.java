package primitives;

import java.util.Objects;

/**
 * Represents a ray (half-line) in 3D space, defined by an origin point and a
 * direction vector.
 * <p>
 * The direction vector is always stored in normalized form (unit length).
 * The ray extends from the origin infinitely in the given direction.
 * </p>
 *
 * @author Michael
 */
public final class Ray {

    /** The starting point of the ray. */
    private final Point _origin;
    /** The unit direction vector of the ray. */
    private final Vector _direction;

    /**
     * Constructs a ray from an origin point and a direction vector.
     * <p>
     * The direction vector is normalized before being stored.
     * </p>
     *
     * @param origin    the starting point of the ray
     * @param direction the direction of the ray (need not be a unit vector)
     */
    public Ray(Point origin, Vector direction) {
        _origin = origin;
        _direction = direction.normalize();
    }

    /**
     * Returns the normalized direction vector of this ray.
     *
     * @return the unit direction vector
     */
    public Vector direction() {
        return _direction;
    }

    /**
     * Returns the origin point of this ray.
     *
     * @return the origin point
     */
    public Point origin() {
        return _origin;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Ray other = (Ray) obj;
        return _origin.equals(other._origin) && _direction.equals(other._direction);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_origin, _direction);
    }

    @Override
    public String toString() {
        return "Ray:" + _origin + _direction;
    }

    /**
     * Returns the point on this ray at the given scalar parameter.
     * <p>
     * Computes {@code P₀ + t·v̂}. If {@code t} is so close to zero that
     * the scaled direction vector would degenerate to the zero vector, the
     * ray origin is returned instead to prevent an {@link IllegalArgumentException}.
     * </p>
     *
     * @param t the scalar parameter along the ray direction
     * @return the point {@code P₀ + t·v̂}, or the ray origin when {@code t ≈ 0}
     */
    public Point getPoint(double t) {
        try {
            return _origin.add(_direction.scale(t));
        } catch (IllegalArgumentException e) {
            return _origin;
        }
    }
}
