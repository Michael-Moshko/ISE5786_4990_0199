package renderer;

/**
 * The shape of the target area used when generating sample points.
 * <p>
 * A square area is simpler to fill evenly. A circle produces a more
 * natural, rotationally symmetric result but requires filtering out
 * points that fall outside the circle after generating them in the
 * enclosing square.
 * </p>
 */
public enum SamplingShape {

    /**
     * Use the full rectangular pixel area as the sampling region.
     * <p>
     * Every generated point stays inside the rectangle. This is the
     * simplest choice and works well for anti-aliasing.
     * </p>
     */
    SQUARE,

    /**
     * Use the circle inscribed in the pixel rectangle as the sampling region.
     * <p>
     * Points are generated inside the enclosing square first, and any
     * point that falls outside the circle is thrown away. The total
     * number of samples is still equal to the requested count because
     * extra candidate points are generated to compensate for the ones
     * that are filtered out (roughly 4/π ≈ 1.273 times as many
     * candidates are needed on average).
     * </p>
     */
    CIRCLE
}
