package renderer;

import static geometries.api.Intersectable.Intersection;

import primitives.Color;
import primitives.Ray;
import scene.Scene;

/**
 * A basic ray tracer.
 * <p>
 * For each ray, it finds the closest intersection in the scene and returns the
 * colour at that point. If the ray hits nothing, it returns the scene
 * background colour.
 * </p>
 * <p>
 * The colour at each hit point is the sum of the scene's ambient light
 * (scaled by the shape's material factor) and the shape's own emission colour.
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
        return calcColor(closest);
    }

    /**
     * Returns the colour at a given intersection point.
     * <p>
     * The colour is the sum of the ambient light (scaled by the shape's
     * ambient factor) and the shape's own emission colour.
     * Future stages will add local lighting, shadows, and reflections.
     * </p>
     *
     * @param intersection the intersection whose colour we want
     * @return the colour at that intersection
     */
    private Color calcColor(Intersection intersection) {
        return intersection.geometry.getEmission()
                .add(_scene.ambientLight.getIntensity()
                                        .scale(intersection.material.kA));
    }
}
