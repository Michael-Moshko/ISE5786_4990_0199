package renderer;

import static geometries.api.Intersectable.Intersection;
import static primitives.Util.alignZero;

import lighting.LightSource;
import primitives.Color;
import primitives.Double3;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

/**
 * A ray tracer that uses the Phong reflection model.
 * <p>
 * For each ray, it finds the closest intersection in the scene and
 * computes the colour at that point. The colour combines:
 * <ul>
 *   <li>The object's own emission colour.</li>
 *   <li>Ambient light scaled by the material's ambient factor.</li>
 *   <li>Diffuse and specular contributions from each light source,
 *       provided the light can actually reach the point (shadow check).</li>
 * </ul>
 * If the ray hits nothing, the scene background colour is returned.
 * </p>
 */
class SimpleRayTracer extends RayTracerBase {

    /**
     * Creates a simple ray tracer for the given scene.
     *
     * @param scene the scene to trace rays in
     */
    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    public Color traceRay(Ray ray) {
        var intersections = _scene.geometries.calcIntersections(ray);
        if (intersections == null)
            return _scene.background;
        Intersection closest = ray.findClosestIntersection(intersections);
        return calcColor(closest, ray.direction());
    }

    // -----------------------------------------------------------------------
    // Colour calculation
    // -----------------------------------------------------------------------

    /**
     * Returns the colour at the given intersection point.
     * <p>
     * Combines ambient light, the object's emission, and the contributions
     * from all external light sources using the Phong model.
     * Returns black if the ray is parallel to the surface.
     * </p>
     *
     * @param intersection the intersection whose colour we want
     * @param v            the direction of the ray that caused this intersection
     * @return the colour at the intersection
     */
    private Color calcColor(Intersection intersection, Vector v) {
        if (!preprocessIntersection(intersection, v))
            return Color.BLACK;
        return _scene.ambientLight.getIntensity()
                     .scale(intersection.material.kA)
                     .add(calcLocalEffects(intersection));
    }

    /**
     * Computes the local colour contributions at the intersection.
     * <p>
     * Starts with the object's own emission colour, then adds the diffuse
     * and specular contributions from every light source in the scene.
     * A light source is skipped when it is on the opposite side of the
     * surface from the camera, or when its path to the point is blocked
     * by another object (shadow).
     * </p>
     *
     * @param intersection the intersection (with {@code normal} and {@code v} already set)
     * @return the local colour at this point
     */
    private Color calcLocalEffects(Intersection intersection) {
        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : _scene.lights) {
            if (preprocessLightSource(intersection, lightSource)
                    && unshaded(intersection)) {
                color = color.add(
                    lightSource.getIntensity(intersection.point)
                        .scale(calcDiffuse(intersection)
                               .add(calcSpecular(intersection)))
                );
            }
        }
        return color;
    }

    /**
     * Checks whether the light source can reach the intersection point.
     * <p>
     * Shoots a shadow ray from the intersection point toward the light source.
     * If another object blocks the path between the point and the light, the
     * point is in shadow and this method returns {@code false}.
     * Only objects that are closer to the point than the light itself count
     * as blockers — objects on the far side of the light are ignored.
     * </p>
     * <p>
     * The shadow ray start is shifted slightly along the surface normal so
     * the ray does not immediately re-hit the surface it came from.
     * </p>
     *
     * @param intersection the intersection (with {@code l}, {@code light}, and
     *                     {@code normal} already set)
     * @return {@code true} if the light reaches the point (no shadow);
     *         {@code false} if the point is in shadow
     */
    private boolean unshaded(Intersection intersection) {
        // The shadow ray goes from the hit point toward the light (opposite of l)
        Vector pointToLight = intersection.l.scale(-1);
        // Use the shifted constructor so the ray doesn't re-intersect this surface
        Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
        // Only count blockers that are closer than the light itself
        double lightDistance = intersection.light.getDistance(intersection.point);
        return _scene.geometries.calcIntersections(shadowRay, lightDistance) == null;
    }

    /**
     * Computes the diffuse reflection component at the intersection.
     * <p>
     * The result is the material's diffuse factor scaled by the absolute
     * value of the angle between the light direction and the surface normal.
     * </p>
     *
     * @param intersection the intersection (with {@code lNormal} already set)
     * @return the diffuse scaling factor for each colour channel
     */
    private Double3 calcDiffuse(Intersection intersection) {
        return intersection.material.kD.scale(Math.abs(intersection.lNormal));
    }

    /**
     * Computes the specular (highlight) reflection component at the intersection.
     * <p>
     * The result depends on how closely the reflected light direction lines up
     * with the view direction. The shininess exponent controls how sharp the
     * highlight is.
     * </p>
     *
     * @param intersection the intersection (with {@code l}, {@code normal},
     *                     {@code v}, and {@code lNormal} already set)
     * @return the specular scaling factor for each colour channel
     */
    private Double3 calcSpecular(Intersection intersection) {
        // Reflect the light direction around the surface normal: r = l - 2*(l·n)*n
        Vector r = intersection.l.subtract(
            intersection.normal.scale(2 * intersection.lNormal)
        );
        // The highlight grows as the reflected ray lines up with the view ray.
        // We negate v because v points toward the surface (away from the camera).
        double vr = alignZero(-intersection.v.dotProduct(r));
        if (vr <= 0)
            return Double3.ZERO;
        return intersection.material.kS.scale(Math.pow(vr, intersection.material.nShininess));
    }
}
