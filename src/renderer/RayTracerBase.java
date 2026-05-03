package renderer;

import primitives.Color;
import primitives.Ray;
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
public abstract class RayTracerBase {

    /** The scene that rays are traced against. */
    protected final Scene _scene;

    /**
     * Creates a ray tracer that works with the given scene.
     *
     * @param scene the scene to trace rays in
     */
    public RayTracerBase(Scene scene) {
        _scene = scene;
    }

    /**
     * Returns the colour seen along the given ray.
     *
     * @param ray the ray to trace
     * @return the colour seen along the ray
     */
    public abstract Color traceRay(Ray ray);
}
