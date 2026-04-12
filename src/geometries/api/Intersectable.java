package geometries.api;

import java.util.List;

import primitives.Point;
import primitives.Ray;

/**
 * Abstract base class for all objects that can be intersected by a ray.
 * <p>
 * Centralises the responsibility for ray-intersection computations. Every
 * concrete geometry must implement {@link #findIntersections(Ray)}, which
 * returns all intersection points in front of the ray origin.
 * </p>
 * <p>
 * Defined as an abstract class (rather than an interface) to allow future
 * additions of shared fields or default behaviour without breaking the
 * existing class hierarchy.
 * </p>
 *
 * @author Michael
 */
public abstract class Intersectable {

    /**
     * Finds all intersection points between this object and the given ray.
     * <p>
     * Only points where the scalar parameter {@code t > 0} (i.e., in front of
     * the ray origin) are included. Points on the ray origin, on edges, or at
     * tangent contacts are not included.
     * </p>
     *
     * @param ray the ray to intersect with
     * @return an immutable list of intersection {@link Point}s, or {@code null}
     *         if there are no intersections
     */
    public abstract List<Point> findIntersections(Ray ray);
}
