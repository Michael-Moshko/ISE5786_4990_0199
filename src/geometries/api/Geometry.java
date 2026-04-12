package geometries.api;

import primitives.Point;
import primitives.Vector;

/**
 * Abstract base class for all geometric shapes in the scene.
 * <p>
 * Every concrete geometry must implement {@link #getNormal(Point)}, which
 * returns the outward surface normal at a given point on the shape.
 * </p>
 *
 * @author Michael
 */
public abstract class Geometry extends Intersectable {


    /**
     * Returns the outward unit normal to the surface at the given point.
     *
     * @param point a point on the surface of this geometry
     * @return the outward unit normal vector at that point,
     *         or {@code null} if not yet implemented for this shape
     */
    public abstract Vector getNormal(Point point);
}
