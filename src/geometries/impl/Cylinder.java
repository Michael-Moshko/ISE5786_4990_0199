package geometries.impl;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

import java.util.ArrayList;
import java.util.List;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Represents a finite cylinder (a tube with two flat end caps) in 3D space.
 * <p>
 * A cylinder is a {@link Tube} with a fixed height along its axis.
 * </p>
 *
 * @author Michael
 */
public final class Cylinder extends Tube {

    /** The height of the cylinder along its axis. */
    private final double _height;

    /**
     * Constructs a cylinder with the given radius, axis, and height.
     *
     * @param radius the radius of the cylinder
     * @param axis   the central axis ray of the cylinder
     * @param height the height of the cylinder along the axis direction
     */
    public Cylinder(double radius, Ray axis, double height) {
        super(radius, axis);
        _height = height;
    }

    /**
     * Returns the outward surface normal of this cylinder at the given point.
     * <p>
     * The cylinder has three regions:
     * <ul>
     *   <li><b>Bottom cap</b> (at the start of the axis, t &le; 0): normal points away from the start — the negated axis direction.</li>
     *   <li><b>Top cap</b> (at the end of the axis, t &ge; height): normal is the axis direction.</li>
     *   <li><b>Curved side</b> (between the caps, 0 &lt; t &lt; height): normal points radially outward,
     *       the same as a regular tube normal.</li>
     * </ul>
     * Points exactly on the rim edge belong to the nearer cap, not the curved side.
     * </p>
     *
     * @param point a point on the surface of the cylinder
     * @return the outward unit normal vector at {@code point}
     */
    @Override
    public Vector getNormal(Point point) {
        Vector dir = _axis.direction();
        Point p0 = _axis.origin();
        double t = alignZero(dir.dotProduct(point.subtract(p0)));

        // Bottom cap (includes bottom rim edge: t <= 0)
        if (t <= 0)
            return dir.scale(-1);

        // Top cap (includes top rim edge: t >= height)
        if (alignZero(t - _height) >= 0)
            return dir;

        // Curved lateral surface
        return super.getNormal(point);
    }

    @Override
    public List<Point> findIntersections(Ray ray) {
        Vector dir = _axis.direction();
        Point  p0  = _axis.origin();

        List<Point> result = null;

        // --- 1. Lateral surface (delegate to infinite tube) ---
        List<Point> tubeHits = super.findIntersections(ray);
        if (tubeHits != null) {
            for (Point p : tubeHits) {
                // Keep only hits whose t-parameter along the axis is in (0, height)
                double tAxis = alignZero(dir.dotProduct(p.subtract(p0)));
                if (tAxis > 0 && alignZero(tAxis - _height) < 0) {
                    if (result == null) result = new ArrayList<>();
                    result.add(p);
                }
            }
        }

        // --- 2. Bottom cap (z = 0 plane, normal = -dir, reference point = p0) ---
        result = checkCap(ray, p0, dir.scale(-1), result);

        // --- 3. Top cap (z = height plane, normal = +dir, reference point = p0 + height*dir) ---
        Point topCenter = p0.add(dir.scale(_height));
        result = checkCap(ray, topCenter, dir, result);

        return result;
    }

    /**
     * Checks intersection of a ray with one flat cap of the cylinder.
     * <p>
     * A cap intersection is accepted only if it falls strictly inside the
     * cap disc (distance from centre &lt; radius). Points exactly on the rim
     * (tangent to the junction) are excluded per project rules.
     * </p>
     *
     * @param ray    the ray to intersect
     * @param center the centre of the cap
     * @param normal the outward normal of the cap (unit vector)
     * @param result the accumulated result list (may be {@code null})
     * @return the updated result list (or {@code null} if still no hits)
     */
    private List<Point> checkCap(Ray ray, Point center, Vector normal, List<Point> result) {
        double nv = normal.dotProduct(ray.direction());
        if (isZero(nv)) return result; // ray parallel to cap plane

        Vector diff;
        try {
            diff = center.subtract(ray.origin());
        } catch (IllegalArgumentException e) {
            return result; // ray origin == cap centre → t = 0, discarded
        }

        double t = alignZero(normal.dotProduct(diff) / nv);
        if (t <= 0) return result; // behind or on the ray origin

        Point hit = ray.getPoint(t);
        // Distance from cap centre must be strictly less than radius (rim excluded)
        double distSq = alignZero(hit.distanceSquared(center));
        if (distSq < _radiusSquared) {
            if (result == null) result = new ArrayList<>();
            result.add(hit);
        }
        return result;
    }

    @Override
    public String toString() {
        return "Cylinder[axis=" + _axis + ", radius=" + _radius + ", height=" + _height + "]";
    }
}
