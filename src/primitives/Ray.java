package primitives;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import java.util.List;
import java.util.Objects;

import geometries.api.Intersectable.Intersection;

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

    /**
     * A small distance used to shift the start of shadow, reflection, and
     * transparency rays away from the surface they originate from.
     * This prevents a ray from immediately hitting the same surface it just left.
     */
    public static final double DELTA = 0.1;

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
     * Constructs a ray with the start point shifted slightly along the normal.
     * <p>
     * This constructor is used to build shadow, reflection, and transparency
     * rays. It moves the start point a tiny distance along the surface normal
     * so the ray does not immediately hit the surface it came from.
     * </p>
     * <ul>
     *   <li>If the direction and normal point the same way (dot product &gt; 0),
     *       the origin is shifted in the normal direction.</li>
     *   <li>If they point opposite ways (dot product &lt; 0),
     *       the origin is shifted against the normal.</li>
     *   <li>If the dot product is zero, the origin is not shifted at all.</li>
     * </ul>
     *
     * @param origin    the original start point (before shifting)
     * @param direction the direction of the ray
     * @param normal    the surface normal used to determine the shift direction
     */
    public Ray(Point origin, Vector direction, Vector normal) {
        _direction = direction.normalize();
        double dn = alignZero(_direction.dotProduct(normal));
        if (isZero(dn)) {
            // Direction is parallel to the surface — no shift needed
            _origin = origin;
        } else {
            // Shift toward the side that the ray is going into
            _origin = origin.add(normal.scale(dn > 0 ? DELTA : -DELTA));
        }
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
     * Returns the intersection from the list that is closest to the start of
     * this ray.
     * <p>
     * If the list is {@code null} or empty, {@code null} is returned.
     * Uses squared distances to avoid unnecessary square-root calculations.
     * </p>
     *
     * @param intersections a list of intersections to search; may be {@code null}
     * @return the closest intersection to the ray origin, or {@code null} if the
     *         list is {@code null} or empty
     */
    public Intersection findClosestIntersection(List<Intersection> intersections) {
        if (intersections == null)
            return null;
        Intersection closest = null;
        double minDistSq = Double.POSITIVE_INFINITY;
        for (Intersection hit : intersections) {
            double distSq = _origin.distanceSquared(hit.point);
            if (distSq < minDistSq) {
                minDistSq = distSq;
                closest = hit;
            }
        }
        return closest;
    }

    /**
     * Returns the point from the list that is closest to the start of this ray.
     * <p>
     * If the list is {@code null}, {@code null} is returned.
     * This method reuses {@link #findClosestIntersection} to avoid duplicating logic.
     * </p>
     *
     * @param points a list of points to search; may be {@code null}
     * @return the closest point to the ray origin, or {@code null} if the list is {@code null}
     */
    public Point findClosestPoint(List<Point> points) {
        return points == null ? null
            : findClosestIntersection(
                points.stream()
                      .map(point -> new Intersection(null, point))
                      .toList()
              ).point;
    }
}
