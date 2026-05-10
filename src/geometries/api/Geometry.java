package geometries.api;

import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;

/**
 * Abstract base class for all geometric shapes in the scene.
 * <p>
 * Every concrete geometry must implement {@link #getNormal(Point)}, which
 * returns the outward surface normal at a given point on the shape.
 * </p>
 * <p>
 * Each shape also has an emission colour — the colour it produces on its own,
 * without needing any light source. By default this is black (no emission).
 * </p>
 *
 * @author Michael
 */
public abstract class Geometry extends Intersectable {

    /**
     * The colour this shape emits on its own.
     * Defaults to black, meaning the shape emits no colour unless changed.
     */
    private Color _emission = Color.BLACK;

    /**
     * The material properties of this shape.
     * Defaults to a fresh {@link Material} with all default values.
     */
    private Material _material = new Material();

    /**
     * Returns the emission colour of this shape.
     *
     * @return the emission colour (never {@code null})
     */
    public Color getEmission() {
        return _emission;
    }

    /**
     * Sets the emission colour of this shape and returns the shape itself
     * so the call can be chained with other setters.
     *
     * @param emission the new emission colour
     * @return this shape, to allow chained calls
     */
    public Geometry setEmission(Color emission) {
        _emission = emission;
        return this;
    }

    /**
     * Returns the material of this shape.
     *
     * @return the material (never {@code null})
     */
    public Material getMaterial() {
        return _material;
    }

    /**
     * Sets the material of this shape and returns the shape itself
     * so the call can be chained with other setters.
     *
     * @param material the new material
     * @return this shape, to allow chained calls
     */
    public Geometry setMaterial(Material material) {
        _material = material;
        return this;
    }

    /**
     * Returns the outward unit normal to the surface at the given point.
     *
     * @param point a point on the surface of this geometry
     * @return the outward unit normal vector at that point,
     *         or {@code null} if not yet implemented for this shape
     */
    public abstract Vector getNormal(Point point);
}
