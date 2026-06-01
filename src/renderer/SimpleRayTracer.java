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

    /** Maximum depth of recursion for calculating reflections and refractions. */
    private static final int MAX_CALC_COLOR_LEVEL = 10;

    /**
     * Minimum attenuation coefficient below which a colour contribution is
     * considered negligible and is skipped (cuts off infinite recursion and
     * very dark transparency chains).
     */
    private static final Double3 MIN_CALC_COLOR_K = new Double3(0.001);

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
        return calcColor(closest, ray, MAX_CALC_COLOR_LEVEL, Double3.ONE);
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
     * @param ray          the ray that caused this intersection
     * @param level        the remaining recursion level
     * @param k            the accumulated attenuation coefficient
     * @return the colour at the intersection
     */
    private Color calcColor(Intersection intersection, Ray ray, int level, Double3 k) {
        if (!preprocessIntersection(intersection, ray.direction()))
            return Color.BLACK;
        Color color = _scene.ambientLight.getIntensity()
                     .scale(intersection.material.kA)
                     .add(calcLocalEffects(intersection));
        return 1 == level ? color : color.add(calcGlobalEffects(intersection, ray, level, k));
    }

    /**
     * Computes the global colour contributions at the intersection (reflections and refractions).
     *
     * @param intersection the intersection whose colour we want
     * @param ray          the ray that caused this intersection
     * @param level        the remaining recursion level
     * @param k            the accumulated attenuation coefficient
     * @return the global colour contributions
     */
    private Color calcGlobalEffects(Intersection intersection, Ray ray, int level, Double3 k) {
        Color color = Color.BLACK;
        Double3 kr = intersection.material.kR;
        Double3 kkr = kr.product(k);
        if (kkr.isGreaterThan(MIN_CALC_COLOR_K)) {
            Ray reflectedRay = constructReflectedRay(intersection);
            color = color.add(calcGlobalEffect(reflectedRay, level, kr, kkr));
        }
        Double3 kt = intersection.material.kT;
        Double3 kkt = kt.product(k);
        if (kkt.isGreaterThan(MIN_CALC_COLOR_K)) {
            Ray refractedRay = constructRefractedRay(intersection);
            color = color.add(calcGlobalEffect(refractedRay, level, kt, kkt));
        }
        return color;
    }

    /**
     * Computes the colour of a reflected or refracted ray.
     *
     * @param ray   the reflected or refracted ray
     * @param level the remaining recursion level
     * @param kx    the attenuation coefficient of the material (kR or kT)
     * @param kkx   the accumulated attenuation coefficient (kkR or kkT)
     * @return the colour seen by the ray, scaled by kx
     */
    private Color calcGlobalEffect(Ray ray, int level, Double3 kx, Double3 kkx) {
        var intersections = _scene.geometries.calcIntersections(ray);
        if (intersections == null)
            return _scene.background.scale(kx);
        Intersection closest = ray.findClosestIntersection(intersections);
        return calcColor(closest, ray, level - 1, kkx).scale(kx);
    }

    /**
     * Constructs the reflected ray at the given intersection point.
     *
     * @param intersection the intersection
     * @return the reflected ray
     */
    private Ray constructReflectedRay(Intersection intersection) {
        Vector v = intersection.v;
        Vector n = intersection.normal;
        double vn = intersection.vNormal;
        Vector r = v.subtract(n.scale(2 * vn));
        return new Ray(intersection.point, r, n);
    }

    /**
     * Constructs the refracted ray at the given intersection point.
     *
     * @param intersection the intersection
     * @return the refracted ray
     */
    private Ray constructRefractedRay(Intersection intersection) {
        return new Ray(intersection.point, intersection.v, intersection.normal);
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
            if (preprocessLightSource(intersection, lightSource)) {
                Double3 ktr = transparency(intersection);
                if (ktr.isGreaterThan(MIN_CALC_COLOR_K)) {
                    color = color.add(
                        lightSource.getIntensity(intersection.point)
                            .scale(ktr)
                            .scale(calcDiffuse(intersection)
                                   .add(calcSpecular(intersection)))
                    );
                }
            }
        }
        return color;
    }

    /**
     * Computes the cumulative light-attenuation factor caused by transparent
     * objects that lie between the intersection point and the light source.
     * <p>
     * Shoots a shadow ray from the intersection point toward the light source.
     * For each blocker that is closer to the point than the light, the
     * attenuation is multiplied by that blocker's transparency coefficient
     * {@code kT}. Fully opaque blockers ({@code kT = 0}) return
     * {@link Double3#ZERO} immediately, producing complete shadow. If no
     * blocker is found, {@link Double3#ONE} is returned (fully lit).
     * </p>
     * <p>
     * The shadow ray start is shifted slightly along the surface normal so
     * the ray does not immediately re-hit the surface it came from.
     * </p>
     *
     * @param intersection the intersection (with {@code l}, {@code light}, and
     *                     {@code normal} already set)
     * @return the RGB attenuation factor in [0,1]³;
     *         {@link Double3#ONE} means fully lit, {@link Double3#ZERO} means fully in shadow
     */
    private Double3 transparency(Intersection intersection) {
        // Shadow ray goes from the hit point toward the light (opposite of l)
        Vector pointToLight = intersection.l.scale(-1);
        // Shift start along the normal so the ray doesn't re-hit this surface
        Ray shadowRay = new Ray(intersection.point, pointToLight, intersection.normal);
        // Only consider blockers closer than the light itself
        double lightDistance = intersection.light.getDistance(intersection.point);

        var blockers = _scene.geometries.calcIntersections(shadowRay, lightDistance);
        if (blockers == null)
            return Double3.ONE; // nothing blocks the light → fully lit

        Double3 ktr = Double3.ONE;
        for (var blocker : blockers) {
            ktr = ktr.product(blocker.material.kT);
            if (!ktr.isGreaterThan(MIN_CALC_COLOR_K))
                return Double3.ZERO; // attenuation is negligible → full shadow
        }
        return ktr;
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
