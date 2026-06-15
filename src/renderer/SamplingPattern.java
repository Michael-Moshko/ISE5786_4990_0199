package renderer;

/**
 * The pattern used to spread sample points across the target area.
 * <p>
 * Choose a pattern when setting up the camera for super-sampling.
 * All three patterns keep the same configurable total number of samples.
 * </p>
 */
public enum SamplingPattern {

    /**
     * Regular grid: sample points are placed at the center of each cell
     * in an n×n grid.
     * <p>
     * This is the simplest pattern. The points are the same every time
     * (deterministic), so they can be reused across pixels without
     * re-computing.  The downside is that a perfectly regular grid can
     * cause faint striped artifacts in some directions.
     * </p>
     */
    GRID,

    /**
     * Random (stochastic): sample points are placed at random positions
     * inside the target area.
     * <p>
     * This avoids the regular pattern of GRID and produces more natural
     * edges, but may cluster or leave gaps. More samples are usually
     * needed than with GRID to get the same visual quality.
     * New random positions are generated for every pixel.
     * </p>
     */
    RANDOM,

    /**
     * Jittered: like GRID but each point is shifted by a small random
     * amount inside its own cell.
     * <p>
     * This combines the even coverage of GRID with the non-repeating
     * variation of RANDOM. New jitter offsets are generated for every
     * pixel because the random component must not repeat.
     * </p>
     */
    JITTERED
}
