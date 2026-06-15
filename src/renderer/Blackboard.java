package renderer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import primitives.Point;
import primitives.Vector;

import static primitives.Util.isZero;

/**
 * Generates sample points spread across a flat rectangular target area.
 * <p>
 * This class is the shared beam-generation engine used by every
 * super-sampling improvement (anti-aliasing, depth of field, soft
 * shadows, glossy/diffuse glass).  It knows nothing about which
 * improvement is using it — it only knows how to spread points
 * across a 2D area and map them to 3D world coordinates.
 * </p>
 * <p>
 * Configuration (all setters return {@code this} for chaining):
 * <ul>
 *   <li>{@link #setNumSamples(int)} — how many points to generate.</li>
 *   <li>{@link #setPattern(SamplingPattern)} — GRID, RANDOM, or JITTERED.</li>
 *   <li>{@link #setShape(SamplingShape)} — SQUARE or CIRCLE.</li>
 * </ul>
 * When {@code numSamples} is 1 the default behavior is preserved:
 * {@link #generatePoints} returns a single point at the exact center.
 * </p>
 * <p>
 * The GRID offsets are computed once and cached. RANDOM and JITTERED
 * offsets are regenerated on every call because they have a random
 * component that must vary per pixel.
 * </p>
 */
class Blackboard {

    // -----------------------------------------------------------------------
    // Configuration fields
    // -----------------------------------------------------------------------

    /** Total number of sample points to generate. Default is 1 (no super-sampling). */
    private int _numSamples = 1;

    /** The pattern used to place points across the target area. */
    private SamplingPattern _pattern = SamplingPattern.GRID;

    /** The shape of the target area (square or circle). */
    private SamplingShape _shape = SamplingShape.SQUARE;

    // -----------------------------------------------------------------------
    // Internal fields
    // -----------------------------------------------------------------------

    /**
     * Cached normalized offsets for the GRID pattern.
     * Each element is a two-element array [dx, dy] in [-0.5, 0.5].
     * Null means the cache is invalid and must be rebuilt.
     */
    private List<double[]> _cachedGridOffsets = null;

    /** The value of _numSamples that was used to build the cache. */
    private int _cachedForSamples = 0;

    /** Random number generator for RANDOM and JITTERED patterns. */
    private static final Random RANDOM = new Random();

    // -----------------------------------------------------------------------
    // Setters (fluent API)
    // -----------------------------------------------------------------------

    /**
     * Sets how many sample points to generate per call.
     * <p>
     * For the GRID and JITTERED patterns, this value is rounded up to
     * the nearest perfect square so that an n×n grid can be formed.
     * For RANDOM, the exact number requested is used.
     * Setting this to 1 disables super-sampling (one point at the center).
     * </p>
     *
     * @param numSamples the number of sample points (must be at least 1)
     * @return this Blackboard (for chaining)
     * @throws IllegalArgumentException if {@code numSamples} is less than 1
     */
    Blackboard setNumSamples(int numSamples) {
        if (numSamples < 1)
            throw new IllegalArgumentException("Number of samples must be at least 1");
        _numSamples = numSamples;
        _cachedGridOffsets = null; // invalidate cache
        return this;
    }

    /**
     * Sets the pattern used to place sample points across the target area.
     *
     * @param pattern the sampling pattern to use
     * @return this Blackboard (for chaining)
     */
    Blackboard setPattern(SamplingPattern pattern) {
        _pattern = pattern;
        _cachedGridOffsets = null; // invalidate cache
        return this;
    }

    /**
     * Sets the shape of the target area.
     *
     * @param shape the target area shape
     * @return this Blackboard (for chaining)
     */
    Blackboard setShape(SamplingShape shape) {
        _shape = shape;
        return this;
    }

    // -----------------------------------------------------------------------
    // Getters (used by Camera and tests)
    // -----------------------------------------------------------------------

    /**
     * Returns the number of samples configured for this blackboard.
     *
     * @return the number of sample points
     */
    int getNumSamples() {
        return _numSamples;
    }

    // -----------------------------------------------------------------------
    // Main method
    // -----------------------------------------------------------------------

    /**
     * Generates a list of 3D points spread across the target area.
     * <p>
     * The target area is a flat rectangle centered on {@code center},
     * with width {@code sizeX} and height {@code sizeY}.  The two axis
     * vectors {@code axisX} and {@code axisY} must be orthogonal unit
     * vectors that lie in the plane of the target area.
     * </p>
     * <p>
     * If {@code numSamples} is 1, exactly one point is returned: the center.
     * </p>
     *
     * @param center the center of the target area in 3D space
     * @param sizeX  the width of the target area
     * @param sizeY  the height of the target area
     * @param axisX  the local X axis of the target area (unit vector)
     * @param axisY  the local Y axis of the target area (unit vector)
     * @return a list of sample points inside the target area
     */
    List<Point> generatePoints(Point center, double sizeX, double sizeY,
                               Vector axisX, Vector axisY) {
        // Fast path: no super-sampling needed
        if (_numSamples == 1)
            return List.of(center);

        List<double[]> offsets = buildOffsets();
        List<Point> points = new ArrayList<>(offsets.size());

        for (double[] offset : offsets) {
            double dx = offset[0] * sizeX; // map [-0.5,0.5] → [-sizeX/2, sizeX/2]
            double dy = offset[1] * sizeY; // map [-0.5,0.5] → [-sizeY/2, sizeY/2]
            Point p = center;
            if (!isZero(dx)) p = p.add(axisX.scale(dx));
            if (!isZero(dy)) p = p.add(axisY.scale(dy));
            points.add(p);
        }
        return points;
    }

    // -----------------------------------------------------------------------
    // Private helpers
    // -----------------------------------------------------------------------

    /**
     * Returns the list of normalized 2D offsets for the current configuration.
     * <p>
     * Each offset is a {@code double[2]} with values in the range [-0.5, 0.5].
     * For GRID, the list is cached and reused.
     * For RANDOM and JITTERED, the list is freshly generated every time.
     * </p>
     *
     * @return list of [dx, dy] normalized offsets
     */
    private List<double[]> buildOffsets() {
        return switch (_pattern) {
            case GRID     -> buildGridOffsets();
            case RANDOM   -> buildRandomOffsets();
            case JITTERED -> buildJitteredOffsets();
        };
    }

    /**
     * Builds a regular n×n grid of offsets in [-0.5, 0.5].
     * The result is cached so it is built only once per configuration.
     */
    private List<double[]> buildGridOffsets() {
        // Return cache if still valid
        if (_cachedGridOffsets != null && _cachedForSamples == _numSamples)
            return _cachedGridOffsets;

        int n = gridSide();
        List<double[]> offsets = new ArrayList<>(n * n);
        double step = 1.0 / n;

        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                double dx = (col + 0.5) * step - 0.5;
                double dy = (row + 0.5) * step - 0.5;

                if (_shape == SamplingShape.CIRCLE && !insideCircle(dx, dy))
                    continue; // skip points outside the inscribed circle

                offsets.add(new double[]{dx, dy});
            }
        }

        // If circle filtering removed too many, top up with center
        // (only happens with very coarse grids)
        if (offsets.isEmpty())
            offsets.add(new double[]{0.0, 0.0});

        _cachedGridOffsets = offsets;
        _cachedForSamples = _numSamples;
        return offsets;
    }

    /**
     * Generates random offsets in [-0.5, 0.5].
     * For CIRCLE shape, points outside the inscribed circle are discarded
     * and replaced until the requested count is reached.
     */
    private List<double[]> buildRandomOffsets() {
        List<double[]> offsets = new ArrayList<>(_numSamples);
        while (offsets.size() < _numSamples) {
            double dx = RANDOM.nextDouble() - 0.5;
            double dy = RANDOM.nextDouble() - 0.5;
            if (_shape == SamplingShape.CIRCLE && !insideCircle(dx, dy))
                continue;
            offsets.add(new double[]{dx, dy});
        }
        return offsets;
    }

    /**
     * Generates jittered offsets: a grid where each point is shifted by a
     * small random amount within its own cell.
     * For CIRCLE shape, points outside the inscribed circle are skipped.
     */
    private List<double[]> buildJitteredOffsets() {
        int n = gridSide();
        List<double[]> offsets = new ArrayList<>(n * n);
        double step = 1.0 / n;

        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                // Random position within the cell, mapped to [-0.5, 0.5]
                double dx = (col + RANDOM.nextDouble()) * step - 0.5;
                double dy = (row + RANDOM.nextDouble()) * step - 0.5;

                if (_shape == SamplingShape.CIRCLE && !insideCircle(dx, dy))
                    continue;

                offsets.add(new double[]{dx, dy});
            }
        }

        if (offsets.isEmpty())
            offsets.add(new double[]{0.0, 0.0});

        return offsets;
    }

    /**
     * Returns the side length n of the n×n grid for the current sample count.
     * Uses the square root rounded up so the grid always has at least
     * {@code _numSamples} cells.
     */
    private int gridSide() {
        return (int) Math.ceil(Math.sqrt(_numSamples));
    }

    /**
     * Returns true if the normalized offset (dx, dy) in [-0.5, 0.5]
     * falls inside the inscribed circle (radius = 0.5).
     *
     * @param dx normalized X offset
     * @param dy normalized Y offset
     * @return true if inside or on the circle
     */
    private boolean insideCircle(double dx, double dy) {
        return dx * dx + dy * dy <= 0.25; // 0.25 = 0.5^2
    }
}
