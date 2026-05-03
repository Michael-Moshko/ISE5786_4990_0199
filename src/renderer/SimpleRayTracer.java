package renderer;

import java.util.List;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;

/**
 * A basic ray tracer.
 * <p>
 * For each ray, it finds the closest intersection point in the scene and
 * returns the colour at that point. If the ray hits nothing, it returns
 * the scene background colour.
 * </p>
 * <p>
 * At this stage the colour is determined only by the ambient light of the
 * scene, so every hit point returns the same colour.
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
        List<Point> intersections = _scene.geometries.findIntersections(ray);
        if (intersections == null)
            return _scene.background;
        Point closest = ray.findClosestPoint(intersections);
        return calcColor(closest);
    }

    /**
     * Returns the colour at a given point in the scene.
     * <p>
     * At this stage only ambient light is considered, so the colour is the
     * same for every point. Future stages will use the point to compute
     * local lighting, shadows, and reflections.
     * </p>
     *
     * @param point the point to compute the colour for (used in later stages)
     * @return the colour at the point
     */
    @SuppressWarnings("unused")
    private Color calcColor(Point point) {
        return _scene.ambientLight.getIntensity();
    }
}
