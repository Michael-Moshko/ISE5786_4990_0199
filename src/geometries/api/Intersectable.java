package geometries.api;

import java.util.List;

import lighting.LightSource;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Base class for all shapes that a ray can hit.
 * <p>
 * Every shape that is added to the scene must extend this class and
 * implement {@link #calcIntersectionsHelper(Ray, double)}, which returns the
 * intersections where the ray hits the shape together with the shape itself.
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
     * Holds a single intersection: the point where a ray hit a shape, and
     * the shape that was hit.
     * <p>
     * This class is used instead of a plain {@link Point} so that later
     * stages can access the hit shape's material, emission, and normal
     * without recalculating them.
     * </p>
     */
    public static final class Intersection {

        /** The shape that was hit. */
        public final Geometry geometry;

        /** The point on the shape where the ray hit. */
        public final Point point;

        /**
         * The material of the shape that was hit.
         * <p>
         * This is read from the geometry when the intersection is created.
         * If the geometry is {@code null} (which happens when a plain
         * {@link Point} is converted to an intersection inside
         * {@code findClosestPoint}), a default material is used instead.
         * </p>
         */
        public final Material material;

        // ---- fields filled in during lighting calculations (Stage 7) ----

        /** The direction from the camera toward this hit point. Set by the ray tracer. */
        public Vector v;

        /** The surface normal at this hit point. Set by the ray tracer. */
        public Vector normal;

        /** The dot product of {@code v} and {@code normal}. Set by the ray tracer. */
        public double vNormal;

        /** The light source currently being calculated. Set by the ray tracer. */
        public LightSource light;

        /** The direction from the current light to this hit point. Set by the ray tracer. */
        public Vector l;

        /** The dot product of {@code l} and {@code normal}. Set by the ray tracer. */
        public double lNormal;

        /**
         * Creates a new intersection record from a shape and a hit point.
         *
         * @param geometry the shape that was hit
         * @param point    the hit point on the shape
         */
        public Intersection(Geometry geometry, Point point) {
            this.geometry = geometry;
            this.point    = point;
            this.material = (geometry != null) ? geometry.getMaterial() : new Material();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Intersection other)) return false;
            // Geometries are compared by reference (same object), points by value
            return geometry == other.geometry && point.equals(other.point);
        }

        @Override
        public String toString() {
            return "Intersection{geometry=" + geometry + ", point=" + point + "}";
        }
    }

    /**
     * Returns all intersections between the given ray and this shape, up to
     * the given maximum distance from the ray's origin.
     * <p>
     * Each result includes both the hit point and the shape that was hit.
     * Only intersections in front of the ray's starting point and no farther
     * than {@code maxDistance} are returned.
     * </p>
     * <p>
     * This is the only method that subclasses must override.
     * </p>
     *
     * @param ray         the ray to check for hits
     * @param maxDistance only return hits whose distance along the ray is at
     *                    most this value; use {@link Double#POSITIVE_INFINITY}
     *                    for no limit
     * @return a list of intersections, or {@code null} if the ray misses
     */
    protected abstract List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance);

    /**
     * Returns all intersections between the given ray and this shape, up to
     * the given maximum distance from the ray's origin.
     * <p>
     * Each result pairs the hit point with the shape that was hit.
     * Only intersections in front of the ray's starting point and within
     * {@code maxDistance} are returned.
     * </p>
     *
     * @param ray         the ray to check for hits
     * @param maxDistance only return hits this close to the ray origin or closer
     * @return a list of intersections, or {@code null} if the ray misses
     */
    public final List<Intersection> calcIntersections(Ray ray, double maxDistance) {
        return calcIntersectionsHelper(ray, maxDistance);
    }

    /**
     * Returns all intersections between the given ray and this shape.
     * <p>
     * Each result pairs the hit point with the shape that was hit.
     * Only intersections in front of the ray's starting point are returned.
     * This is the same as calling {@link #calcIntersections(Ray, double)}
     * with {@link Double#POSITIVE_INFINITY} as the max distance.
     * </p>
     *
     * @param ray the ray to check for hits
     * @return a list of intersections, or {@code null} if the ray misses
     */
    public final List<Intersection> calcIntersections(Ray ray) {
        return calcIntersections(ray, Double.POSITIVE_INFINITY);
    }

    /**
     * Returns all points where the given ray hits this shape.
     * <p>
     * This method is kept for backward compatibility. Use
     * {@link #calcIntersections(Ray)} when you also need the hit shape.
     * Only points in front of the ray's starting point are returned.
     * </p>
     *
     * @param ray the ray to check for hits
     * @return a list of hit points, or {@code null} if the ray misses
     */
    public final List<Point> findIntersections(Ray ray) {
        var intersections = calcIntersections(ray);
        return intersections == null ? null
            : intersections.stream()
                           .map(intersection -> intersection.point)
                           .toList();
    }
}
