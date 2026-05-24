package geometries.impl;

import java.util.ArrayList;
import java.util.List;

import geometries.api.Intersectable;
import geometries.api.Intersectable.Intersection;
import primitives.Ray;

/**
 * A container that holds several shapes and treats them as one scene.
 * <p>
 * When you call {@link #calcIntersections}, it checks each shape in the list
 * and collects all the intersections together.
 * </p>
 *
 * @author Michael
 */
public class Geometries extends Intersectable {

    /**
     * The list of shapes in this scene.
     * Using {@code List<Intersectable>} keeps the code flexible — the actual
     * list type ({@code ArrayList}) is only chosen when the list is created.
     */
    private final List<Intersectable> _geometries = new ArrayList<>();

    /**
     * Constructs an empty composite scene with no geometries.
     */
    public Geometries() {
    }

    /**
     * Constructs a composite scene pre-populated with the given geometries.
     *
     * @param geometries one or more geometries to add to the scene
     */
    public Geometries(Intersectable... geometries) {
        add(geometries);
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
    protected List<Intersection> calcIntersectionsHelper(Ray ray, double maxDistance) {
        List<Intersection> result = null;
        for (Intersectable geo : _geometries) {
            // Always call the public calcIntersections, not the protected helper,
            // and pass maxDistance so each child filters its own results.
            List<Intersection> hits = geo.calcIntersections(ray, maxDistance);
            if (hits != null) {
                if (result == null) result = new ArrayList<>(hits);
                else result.addAll(hits);
            }
        }
        return result;
    }
}
