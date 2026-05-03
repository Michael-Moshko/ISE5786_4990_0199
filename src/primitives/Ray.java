package primitives;

import java.util.List;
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
     * Returns the point that is {@code t} steps along this ray from its start.
     * <p>
     * The result is the start point moved by {@code t} times the direction.
     * If {@code t} is so close to zero that the move would produce a zero
     * vector, the ray's start point is returned instead.
     * </p>
     *
     * @param t how far to move along the ray (can be negative)
     * @return the point at distance {@code t} from the ray start
     */
    public Point getPoint(double t) {
        try {
            return _origin.add(_direction.scale(t));
        } catch (IllegalArgumentException e) {
            return _origin;
        }
    }

    /**
     * Returns the point from the list that is closest to the start of this ray.
     * <p>
     * If the list is {@code null}, {@code null} is returned.
     * </p>
     *
     * @param points a list of points to search; may be {@code null}
     * @return the closest point to the ray origin, or {@code null} if the list is {@code null}
     */
    public Point findClosestPoint(List<Point> points) {
        if (points == null)
            return null;
        Point closest = null;
        double minDistSq = Double.POSITIVE_INFINITY;
        for (Point p : points) {
            double distSq = _origin.distanceSquared(p);
            if (distSq < minDistSq) {
                minDistSq = distSq;
                closest = p;
            }
        }
        return closest;
    }
}
