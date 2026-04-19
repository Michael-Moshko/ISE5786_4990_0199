package geometries.api;

import java.util.List;

import primitives.Point;
import primitives.Ray;

/**
 * Base class for all shapes that a ray can hit.
 * <p>
 * Every shape that is added to the scene must extend this class and
 * implement {@link #findIntersections(Ray)}, which gives back the
 * points where the ray hits the shape.
 * </p>
 * <p>
 * This is an abstract class instead of an interface so that we can
 * add shared fields or helper methods later without breaking anything.
 * </p>
 *
 * @author Michael
 */
public abstract class Intersectable {

    /**
     * Returns all points where the given ray hits this shape.
     * <p>
     * Only points that are in front of the ray's starting point are returned.
     * Points that are exactly at the start or behind it are ignored.
     * </p>
     *
     * @param ray the ray to check for hits
     * @return a list of hit points, or {@code null} if the ray misses
     */
    public abstract List<Point> findIntersections(Ray ray);
}
