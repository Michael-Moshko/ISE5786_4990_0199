package renderer;

import static geometries.api.Intersectable.Intersection;
import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import primitives.Color;
import primitives.Double3;
import primitives.Ray;
import primitives.Vector;
import lighting.LightSource;
import scene.Scene;

/**
 * A ray tracer that uses the Phong reflection model.
 * <p>
 * For each ray, it finds the closest intersection in the scene and
 * computes the colour at that point. The colour combines:
 * <ul>
 *   <li>The object's own emission colour.</li>
 *   <li>Ambient light scaled by the material's ambient factor.</li>
 *   <li>Diffuse and specular contributions from each light source.</li>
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
    // Preprocessing helpers — fill in the Intersection cache
    // -----------------------------------------------------------------------

    /**
     * Fills in the view-direction and normal fields of the intersection.
     * <p>
     * If the ray is parallel to the surface (dot product is zero), there is
     * no meaningful lighting, and this method returns {@code false}.
     * </p>
     *
     * @param intersection the intersection to prepare
     * @param v            the direction of the ray that hit the surface
     * @return {@code true} if lighting should be computed; {@code false} if the
     *         ray is parallel to the surface
     */
    private boolean preprocessIntersection(Intersection intersection, Vector v) {
        intersection.v = v;
        intersection.normal = intersection.geometry.getNormal(intersection.point);
        intersection.vNormal = alignZero(intersection.v.dotProduct(intersection.normal));
        return !isZero(intersection.vNormal);
    }

    /**
     * Fills in the light-direction and dot-product fields of the intersection.
     * <p>
     * Returns {@code true} only when the light and the camera are on the same
     * side of the surface. If they are on opposite sides, the light does not
     * reach this point from this viewing angle, and the caller should skip it.
     * </p>
     *
     * @param intersection the intersection to prepare
     * @param light        the light source to process
     * @return {@code true} if the light contributes to this point
     */
    private boolean preprocessLightSource(Intersection intersection, LightSource light) {
        intersection.light = light;
        intersection.l = light.getL(intersection.point);
        intersection.lNormal = alignZero(intersection.l.dotProduct(intersection.normal));
        return intersection.lNormal * intersection.vNormal > 0;
    }

    // -----------------------------------------------------------------------
    // Colour calculation
    // -----------------------------------------------------------------------

    /**
     * Returns the colour at the given intersection point.
     * <p>
     * Combines ambient light, emission, and local lighting effects.
     * If the ray is parallel to the surface, black is returned.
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
     * Adds the object's emission colour and the diffuse and specular
     * contributions from every light source in the scene.
     * </p>
     *
     * @param intersection the intersection (with {@code normal} and {@code v} already set)
     * @return the local colour at this point
     */
    private Color calcLocalEffects(Intersection intersection) {
        Color color = intersection.geometry.getEmission();
        for (LightSource lightSource : _scene.lights) {
            if (preprocessLightSource(intersection, lightSource)) {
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
     * Computes the diffuse reflection component at the intersection.
     * <p>
     * The diffuse component is the material's diffuse factor multiplied by
     * the absolute value of the dot product between the light direction and
     * the surface normal.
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
     * The specular component depends on how closely the reflection of the light
     * direction lines up with the view direction.
     * </p>
     *
     * @param intersection the intersection (with {@code l}, {@code normal},
     *                     {@code v}, {@code lNormal}, and {@code nShininess} available)
     * @return the specular scaling factor for each colour channel
     */
    private Double3 calcSpecular(Intersection intersection) {
        // Compute the reflection of the light direction around the surface normal.
        // r = l - 2 * (l · n) * n
        Vector r = intersection.l.subtract(
            intersection.normal.scale(2 * intersection.lNormal)
        );
        // The specular value is max(0, -v · r) raised to the shininess power.
        double vr = alignZero(-intersection.v.dotProduct(r));
        if (vr <= 0)
            return Double3.ZERO;
        return intersection.material.kS.scale(Math.pow(vr, intersection.material.nShininess));
    }
}
