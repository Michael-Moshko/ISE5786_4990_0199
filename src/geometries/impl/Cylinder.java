package geometries.impl;

import static primitives.Util.alignZero;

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
    public String toString() {
        return "Cylinder[axis=" + _axis + ", radius=" + _radius + ", height=" + _height + "]";
    }
}
