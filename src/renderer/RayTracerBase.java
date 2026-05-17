package renderer;

import static geometries.api.Intersectable.Intersection;
import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import lighting.LightSource;
import primitives.Color;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * Base class for all ray tracers.
 * <p>
 * A ray tracer takes a ray shot from the camera and returns the colour
 * that the camera "sees" along that ray.
 * </p>
 * <p>
 * This is an abstract class so that future ray tracers can add shared
 * fields or helper methods without breaking the existing code.
 * </p>
 */
abstract class RayTracerBase {

    /** The scene that rays are traced against. */
    protected final Scene _scene;

    /**
     * Creates a ray tracer that works with the given scene.
     *
     * @param scene the scene to trace rays in
     */
    RayTracerBase(Scene scene) {
        _scene = scene;
    }

    /**
     * Returns the colour seen along the given ray.
     *
     * @param ray the ray to trace
     * @return the colour seen along the ray
     */
    abstract Color traceRay(Ray ray);

    // -----------------------------------------------------------------------
    // Preprocessing helpers — shared by all ray tracer subclasses
    // -----------------------------------------------------------------------

    /**
     * Fills in the view-direction and surface-normal fields of the intersection.
     * <p>
     * Stores the ray direction, the surface normal at the hit point, and their
     * dot product. All later lighting calculations read these values from the
     * intersection object instead of recomputing them.
     * </p>
     * <p>
     * If the dot product is zero the ray is parallel to the surface, which means
     * there is no meaningful lighting at this point, and this method returns
     * {@code false} to tell the caller to skip the colour calculation.
     * </p>
     *
     * @param intersection the intersection to prepare
     * @param v            the direction of the ray that hit the surface
     * @return {@code true} if lighting should be computed;
     *         {@code false} if the ray is parallel to the surface
     */
    protected boolean preprocessIntersection(Intersection intersection, Vector v) {
        intersection.v = v;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
        return !isZero(intersection.vNormal);
    }

    /**
     * Fills in the light-direction and dot-product fields of the intersection.
     * <p>
     * Stores the current light source, the direction from that light to the hit
     * point, and the dot product of that direction with the surface normal.
     * </p>
     * <p>
     * Returns {@code true} only when the light and the camera are on the
     * <em>same side</em> of the surface (both dot products have the same sign).
     * If they are on opposite sides the light does not contribute to this point
     * from this viewing angle, and the caller should skip it.
     * </p>
     *
     * @param intersection the intersection to prepare (must have {@code normal}
     *                     and {@code vNormal} already set)
     * @param light        the light source to process
     * @return {@code true} if the light contributes to this point
     */
    protected boolean preprocessLightSource(Intersection intersection, LightSource light) {
        intersection.light = light;
        intersection.l = light.getL(intersection.point);
        intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.lNormal * intersection.vNormal > 0;
    }
}
