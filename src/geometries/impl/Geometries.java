package geometries.impl;

import java.util.ArrayList;
import java.util.List;

import geometries.api.Intersectable;
import primitives.Point;
import primitives.Ray;

/**
 * A composite geometry that groups multiple {@link Intersectable} objects
 * and treats them as a single scene for intersection purposes.
 * <p>
 * Implements the <em>Composite</em> design pattern: {@link #findIntersections}
 * iterates over all child geometries and aggregates their results.
 * </p>
 *
 * @author Michael
 */
public class Geometries extends Intersectable {

    /**
     * The list of intersectable geometries in this composite.
     * <p>
     * Typed as {@code List<Intersectable>} to respect DIP; the concrete type
     * ({@code ArrayList}) is used only at construction time.
     * </p>
     */
    private final List<Intersectable> _geometries;

    /**
     * Constructs an empty composite scene with no geometries.
     */
    public Geometries() {
        _geometries = new ArrayList<>();
    }

    /**
     * Constructs a composite scene pre-populated with the given geometries.
     *
     * @param geometries one or more geometries to add to the scene
     */
    public Geometries(Intersectable... geometries) {
        _geometries = new ArrayList<>(List.of(geometries));
    }

    /**
     * Adds one or more geometries to this composite scene.
     *
     * @param geometries the geometries to add
     */
    public void add(Intersectable... geometries) {
        _geometries.addAll(List.of(geometries));
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        List<Point> result = null;
        for (Intersectable geo : _geometries) {
            List<Point> hits = geo.findIntersections(ray);
            if (hits != null) {
                if (result == null) result = new ArrayList<>();
                result.addAll(hits);
            }
        }
        return result;
    }
}
