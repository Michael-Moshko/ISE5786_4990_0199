package renderer;

/**
 * A helper used by the camera to hand out pixels to worker threads and
 * to track how much of the image has been rendered.
 * <p>
 * One {@code PixelManager} is created per render call. Each thread asks
 * for the next available pixel with {@link #nextPixel()} and signals
 * that it finished with {@link #pixelDone()}.  Both methods are
 * thread-safe.
 * </p>
 *
 * @author Dan Zilberstein
 */
class PixelManager {

    /**
     * Holds the row and column of one pixel.
     *
     * @param col pixel column number
     * @param row pixel row number
     */
    record Pixel(int col, int row) {
    }

    /** Total number of rows in the image. */
    private int maxRows = 0;
    /** Total number of columns in the image. */
    private int maxCols = 0;
    /** Total number of pixels in the image. */
    private long totalPixels = 0L;

    /** The row that will be given out next. */
    private volatile int cRow = 0;
    /** The column that will be given out next (starts at -1 so first increment gives 0). */
    private volatile int cCol = -1;
    /** Number of pixels finished so far. */
    private volatile long pixels = 0L;
    /** Last progress percentage that was printed. */
    private volatile int lastPrinted = 0;

    /** Whether to print progress to the console. */
    private boolean print = false;
    /** How often to print (in tenths of a percent). */
    private long printInterval = 100L;

    /** Format string for the progress line. */
    private static final String PRINT_FORMAT = "%5.1f%%\r";

    /** Lock that keeps pixel hand-out atomic across threads. */
    private final Object mutexNext = new Object();
    /** Lock that keeps progress printing atomic across threads. */
    private final Object mutexPixels = new Object();

    /**
     * Creates a pixel manager for an image of the given size.
     *
     * @param maxRows  the number of pixel rows
     * @param maxCols  the number of pixel columns
     * @param interval optional print interval in seconds (omit or pass 0 to disable)
     * @throws IllegalArgumentException if more than one interval argument is supplied
     */
    PixelManager(int maxRows, int maxCols, double... interval) {
        if (interval.length > 1)
            throw new IllegalArgumentException("only up to one interval argument is allowed");
        this.maxRows = maxRows;
        this.maxCols = maxCols;
        totalPixels = (long) maxRows * maxCols;
        printInterval = interval.length == 0 ? printInterval : (long) (interval[0] * 10);
        print = printInterval != 0;
        if (print) System.out.printf(PRINT_FORMAT, 0d);
    }

    /**
     * Returns the next pixel that has not yet been assigned to a thread.
     * <p>
     * This method is the critical section: only one thread can be inside
     * it at a time.
     * </p>
     *
     * @return the next pixel to render, or {@code null} when all pixels
     *         have been handed out
     */
    Pixel nextPixel() {
        synchronized (mutexNext) {
            if (cRow == maxRows) return null;

            ++cCol;
            if (cCol < maxCols)
                return new Pixel(cRow, cCol);

            cCol = 0;
            ++cRow;
            if (cRow < maxRows)
                return new Pixel(cRow, cCol);
        }
        return null;
    }

    /**
     * Signals that one pixel has been fully rendered.
     * <p>
     * Updates the progress counter and prints a percentage line when the
     * configured interval has passed.
     * </p>
     */
    void pixelDone() {
        boolean flag = false;
        int percentage = 0;
        synchronized (mutexPixels) {
            ++pixels;
            if (print) {
                percentage = (int) (1000L * pixels / totalPixels);
                if (percentage - lastPrinted >= printInterval) {
                    lastPrinted = percentage;
                    flag = true;
                }
            }
            if (flag) System.out.printf(PRINT_FORMAT, percentage / 10d);
        }
    }
}
