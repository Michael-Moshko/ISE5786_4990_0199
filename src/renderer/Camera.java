package renderer;

import java.util.LinkedList;
import java.util.List;
import java.util.MissingResourceException;
import java.util.stream.IntStream;
import primitives.Color;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import scene.Scene;

import static primitives.Util.isZero;

/**
 * Represents a camera in the 3D scene.
 * <p>
 * The camera has a position and three direction vectors (forward, up, right).
 * It also knows about the view plane: how far it is, how big it is, and how
 * many pixels it has. Use {@link Camera#getBuilder()} to create a camera.
 * </p>
 * <p>
 * Anti-aliasing is built in: call {@link Builder#setAntiAliasing(int)} on
 * the builder to shoot more than one ray per pixel. Setting it to 1 (the
 * default) keeps the original single-ray behavior with no extra cost.
 * </p>
 * <p>
 * Multi-threaded rendering is supported via {@link Builder#setMultithreading(int)}.
 * See that method for the meaning of each numeric value.
 * </p>
 * <p>
 * This class implements {@link Cloneable} so the Builder can safely copy the
 * camera object when {@code build()} is called.
 * </p>
 */
public class Camera implements Cloneable {

    // -----------------------------------------------------------------------
    // Position and direction fields
    // -----------------------------------------------------------------------

    /** The position of the camera in 3D space. */
    private Point _p0;

    /** The direction the camera is looking (unit vector). */
    private Vector _vTo;

    /** The upward direction of the camera (unit vector, perpendicular to _vTo). */
    private Vector _vUp;

    /** The rightward direction (unit vector, computed from _vTo and _vUp). */
    private Vector _vRight;

    // -----------------------------------------------------------------------
    // View-plane settings
    // -----------------------------------------------------------------------

    /** Distance from the camera to the view plane. Must be positive. */
    private double _distance;

    /** Physical width of the view plane. Must be positive. */
    private double _width;

    /** Physical height of the view plane. Must be positive. */
    private double _height;

    /** Number of pixel columns (X resolution). Default is 1. */
    private int _nX = 1;

    /** Number of pixel rows (Y resolution). Default is 1. */
    private int _nY = 1;

    // -----------------------------------------------------------------------
    // Computed helper fields (filled in by build())
    // -----------------------------------------------------------------------

    /** The center point of the view plane in 3D space. */
    private Point _vpCenter;

    /** The width of one pixel on the view plane. */
    private double _pixelWidth;

    /** The height of one pixel on the view plane. */
    private double _pixelHeight;

    // -----------------------------------------------------------------------
    // Rendering fields (set by Builder)
    // -----------------------------------------------------------------------

    /** Writes pixel colours to the image file. */
    private ImageWriter _imageWriter;

    /** Traces each ray and returns a colour. */
    private RayTracerBase _rayTracer;

    // -----------------------------------------------------------------------
    // Multi-threading and progress fields
    // -----------------------------------------------------------------------

    /**
     * How many worker threads to use when rendering.
     * <ul>
     *   <li>0 — single-threaded (default)</li>
     *   <li>-1 — parallel stream (Java Fork-Join pool)</li>
     *   <li>-2 — raw threads: auto-detect count (logical cores minus spare threads)</li>
     *   <li>positive — raw threads: exactly this many threads</li>
     * </ul>
     */
    private int _threadsCount = 0;

    /**
     * How many logical processor cores to leave free for the JVM and OS
     * when the thread count is set to -2 (auto-detect).
     */
    private static final int SPARE_THREADS = 2;

    /**
     * How often to print progress to the console, in percent of pixels done.
     * 0 means no printing (the default).
     */
    private double _printInterval = 0;

    /**
     * Manages pixel hand-out and progress tracking across threads.
     * Created fresh at the start of each {@link #renderImage()} call.
     */
    private PixelManager _pixelManager;

    // -----------------------------------------------------------------------
    // Super-sampling fields
    // -----------------------------------------------------------------------

    /**
     * The shared beam-generation engine.
     * When its numSamples is 1 (the default), no super-sampling is done.
     */
    private Blackboard _blackboard = new Blackboard();

    /**
     * How deep the adaptive super-sampling recursion goes.
     * <ul>
     *   <li>0 — adaptive super-sampling is off (use regular MP1 sampling)</li>
     *   <li>1 — one level: checks 4 corners of each pixel</li>
     *   <li>2 — two levels: subdivides into 4 quadrants once</li>
     *   <li>3 or more — deeper subdivision for higher quality</li>
     * </ul>
     * Depth 3 gives results similar to a 5×5 grid but with far fewer rays
     * in areas where the color is uniform.
     */
    private int _adaptiveDepth = 0;

    /**
     * The maximum difference (per channel) two colors can have and still be
     * considered "similar enough" to stop the ASS recursion early.
     * <p>
     * Colors in the scene can exceed 255, but on screen they are clamped to
     * 0–255. A threshold of 10 means: if all four corners look nearly the
     * same to the human eye, don't subdivide this area. Raising this value
     * makes rendering faster but reduces anti-aliasing quality near edges.
     * </p>
     */
    private static final double ASS_COLOR_THRESHOLD = 10.0;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    /**
     * Private no-argument constructor.
     * Only the Builder is allowed to create a Camera object.
     */
    private Camera() {
    }

    /**
     * Creates and returns a copy of this camera.
     * <p>
     * This override is required because the class implements {@link Cloneable}.
     * The Builder calls this method in {@code build()} to hand back a clean copy.
     * </p>
     *
     * @return a shallow copy of this camera
     * @throws CloneNotSupportedException never thrown in practice
     */
    @Override
    protected Camera clone() throws CloneNotSupportedException {
        return (Camera) super.clone();
    }

    // -----------------------------------------------------------------------
    // Factory method
    // -----------------------------------------------------------------------

    /**
     * Returns a new Builder for creating a Camera.
     *
     * @return a fresh Builder object
     */
    public static Builder getBuilder() {
        return new Builder();
    }

    // -----------------------------------------------------------------------
    // Public ray-construction method (unchanged — used by integration tests)
    // -----------------------------------------------------------------------

    /**
     * Returns the ray that goes from the camera through the center of pixel
     * at column {@code xIndex} and row {@code yIndex}.
     * <p>
     * The first parameter is the column number (left to right).
     * The second parameter is the row number (top to bottom).
     * </p>
     *
     * @param xIndex the column of the pixel (0 = leftmost)
     * @param yIndex the row of the pixel (0 = topmost)
     * @return the ray from the camera through the pixel center
     */
    public Ray constructRay(int xIndex, int yIndex) {
        double xJ = (xIndex - (_nX - 1) / 2.0) * _pixelWidth;
        double yI = -(yIndex - (_nY - 1) / 2.0) * _pixelHeight;
        Point pIJ = _vpCenter;
        if (!isZero(xJ)) pIJ = pIJ.add(_vRight.scale(xJ));
        if (!isZero(yI)) pIJ = pIJ.add(_vUp.scale(yI));
        return new Ray(_p0, pIJ.subtract(_p0));
    }

    // -----------------------------------------------------------------------
    // Public rendering methods
    // -----------------------------------------------------------------------

    /**
     * Renders the full image by casting rays through every pixel.
     * <p>
     * Creates the pixel manager and then delegates to one of three private
     * helpers depending on the thread count setting.
     * </p>
     *
     * @return this camera (for chaining)
     */
    public Camera renderImage() {
        _pixelManager = new PixelManager(_nY, _nX, _printInterval);
        return switch (_threadsCount) {
            case 0  -> renderImageNoThreads();
            case -1 -> renderImageStream();
            default -> renderImageRawThreads();
        };
    }

    /**
     * Draws a grid over the image.
     * <p>
     * Every pixel whose column or row index is a multiple of {@code interval}
     * is painted with the given colour. All other pixels are left unchanged.
     * </p>
     *
     * @param interval how many pixels between grid lines
     * @param color    the colour of the grid lines
     * @return this camera (for chaining)
     */
    public Camera printGrid(int interval, Color color) {
        for (int i = 0; i < _nY; i++)
            for (int j = 0; j < _nX; j++)
                if (i % interval == 0 || j % interval == 0)
                    _imageWriter.writePixel(j, i, color);
        return this;
    }

    /**
     * Saves the current image to a file.
     *
     * @param fileName the name of the file to save (without extension)
     * @return this camera (for chaining)
     */
    @SuppressWarnings("UnusedReturnValue")
    public Camera writeToImage(String fileName) {
        _imageWriter.writeToImage(fileName);
        return this;
    }

    // -----------------------------------------------------------------------
    // Private rendering helpers
    // -----------------------------------------------------------------------

    /**
     * Renders the image in a single thread (the original behavior).
     * Used when {@code threadsCount} is 0.
     *
     * @return this camera (for chaining)
     */
    private Camera renderImageNoThreads() {
        for (int i = 0; i < _nY; ++i)
            for (int j = 0; j < _nX; ++j)
                castRay(j, i);
        return this;
    }

    /**
     * Renders the image using Java parallel streams.
     * <p>
     * The JVM manages the thread pool size automatically based on the
     * number of available processor cores. This is the fastest method
     * in most cases. Used when {@code threadsCount} is -1.
     * </p>
     *
     * @return this camera (for chaining)
     */
    private Camera renderImageStream() {
        IntStream.range(0, _nY).parallel()
                .forEach(i -> IntStream.range(0, _nX)
                        .forEach(j -> castRay(j, i)));
        return this;
    }

    /**
     * Renders the image using raw Java threads managed by the pixel manager.
     * <p>
     * Each thread asks the {@link PixelManager} for the next pixel to render
     * and keeps going until there are no pixels left. Used when
     * {@code threadsCount} is 2 or more (or a positive value set explicitly).
     * </p>
     *
     * @return this camera (for chaining)
     */
    private Camera renderImageRawThreads() {
        var threads = new LinkedList<Thread>();
        // Use a local copy so the field is not destroyed by the countdown
        int count = _threadsCount;
        while (count-- > 0)
            threads.add(new Thread(() -> {
                PixelManager.Pixel pixel;
                while ((pixel = _pixelManager.nextPixel()) != null)
                    // pixel.col() = row index, pixel.row() = column index
                    // (PixelManager constructs Pixel(cRow, cCol) despite the field names)
                    castRay(pixel.row(), pixel.col());
            }));
        for (var thread : threads) thread.start();
        try {
            for (var thread : threads) thread.join();
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        return this;
    }

    // -----------------------------------------------------------------------
    // Private pixel-rendering helper
    // -----------------------------------------------------------------------

    /**
     * Shoots one or more rays through a single pixel, traces them, writes the
     * resulting colour to the image, and tells the pixel manager it is done.
     * <p>
     * When anti-aliasing is off (1 sample), this behaves exactly like the
     * original single-ray cast.  When anti-aliasing is on, multiple sample
     * points are spread across the pixel area using the configured
     * {@link Blackboard}, one ray is traced per sample, and the colours are
     * averaged.
     * </p>
     *
     * @param xIndex the column of the pixel
     * @param yIndex the row of the pixel
     */
    private void castRay(int xIndex, int yIndex) {
        Color result;
        if (_blackboard.getNumSamples() == 1) {
            // Original path — single ray through the pixel center
            result = _rayTracer.traceRay(constructRay(xIndex, yIndex));
        } else if (_adaptiveDepth > 0) {
            // Adaptive super-sampling path: only shoot extra rays where colors differ
            Point center = computePixelCenter(xIndex, yIndex);
            double halfW = _pixelWidth  / 2.0;
            double halfH = _pixelHeight / 2.0;
            // Compute the 4 corner points of this pixel
            Point topLeft     = cornerPoint(center, -halfW,  halfH);
            Point topRight    = cornerPoint(center,  halfW,  halfH);
            Point bottomLeft  = cornerPoint(center, -halfW, -halfH);
            Point bottomRight = cornerPoint(center,  halfW, -halfH);
            // Trace the 4 corners once — they are reused throughout the recursion
            Color cTL = tracePoint(topLeft);
            Color cTR = tracePoint(topRight);
            Color cBL = tracePoint(bottomLeft);
            Color cBR = tracePoint(bottomRight);
            result = adaptiveSample(topLeft, topRight, bottomLeft, bottomRight,
                                    cTL, cTR, cBL, cBR, _adaptiveDepth);
        } else {
            // Regular MP1 super-sampling path: all sample points traced every time
            Point pixelCenter = computePixelCenter(xIndex, yIndex);
            List<Point> samplePoints = _blackboard.generatePoints(
                    pixelCenter, _pixelWidth, _pixelHeight, _vRight, _vUp);
            Color total = Color.BLACK;
            for (Point samplePoint : samplePoints)
                total = total.add(tracePoint(samplePoint));
            result = total.reduce(samplePoints.size());
        }
        _imageWriter.writePixel(xIndex, yIndex, result);
        // Tell the pixel manager that this pixel is finished
        _pixelManager.pixelDone();
    }

    /**
     * Returns the 3D point offset from the given center by the given
     * horizontal and vertical distances along the view-plane axes.
     *
     * @param center the starting point
     * @param dx     horizontal offset (positive = right)
     * @param dy     vertical offset (positive = up)
     * @return the offset point on the view plane
     */
    private Point cornerPoint(Point center, double dx, double dy) {
        Point p = center;
        if (!isZero(dx)) p = p.add(_vRight.scale(dx));
        if (!isZero(dy)) p = p.add(_vUp.scale(dy));
        return p;
    }

    /**
     * Shoots a single ray from the camera through the given 3D point and
     * returns the color seen along that ray.
     *
     * @param samplePoint a point on the view plane
     * @return the color the camera sees through that point
     */
    private Color tracePoint(Point samplePoint) {
        return _rayTracer.traceRay(new Ray(_p0, samplePoint.subtract(_p0)));
    }

    /**
     * Recursively samples a rectangular area of the view plane using
     * adaptive super-sampling.
     * <p>
     * The four corners of the area are passed in so they are never traced
     * more than once. If all four corner colors are close to each other the
     * method stops early and returns their average. Otherwise it splits the
     * area into four quadrants and recurses.
     * </p>
     *
     * @param tl    top-left corner point
     * @param tr    top-right corner point
     * @param bl    bottom-left corner point
     * @param br    bottom-right corner point
     * @param cTL   color already traced at the top-left corner
     * @param cTR   color already traced at the top-right corner
     * @param cBL   color already traced at the bottom-left corner
     * @param cBR   color already traced at the bottom-right corner
     * @param depth how many more levels of subdivision are allowed
     * @return the estimated average color for this rectangular area
     */
    private Color adaptiveSample(Point tl, Point tr, Point bl, Point br,
                                  Color cTL, Color cTR, Color cBL, Color cBR,
                                  int depth) {
        // Base case: no more levels allowed — return average of the 4 corners
        if (depth == 0)
            return cTL.add(cTR, cBL, cBR).reduce(4);

        // If all four corners have nearly the same color, no need to go deeper
        if (colorsAreSimilar(cTL, cTR, cBL, cBR))
            return cTL.add(cTR, cBL, cBR).reduce(4);

        // Compute the 5 midpoints that divide this area into 4 quadrants
        Point midTop    = midPoint(tl, tr);   // top edge center
        Point midLeft   = midPoint(tl, bl);   // left edge center
        Point midRight  = midPoint(tr, br);   // right edge center
        Point midBottom = midPoint(bl, br);   // bottom edge center
        Point center    = midPoint(tl, br);   // area center

        // Trace the 5 new midpoints (each traced exactly once)
        Color cMidTop    = tracePoint(midTop);
        Color cMidLeft   = tracePoint(midLeft);
        Color cMidRight  = tracePoint(midRight);
        Color cMidBottom = tracePoint(midBottom);
        Color cCenter    = tracePoint(center);

        // Recurse into each of the 4 sub-quadrants, reusing already-traced corners
        int nextDepth = depth - 1;
        Color q1 = adaptiveSample(tl,     midTop,    midLeft,  center,
                                   cTL,    cMidTop,   cMidLeft, cCenter,    nextDepth);
        Color q2 = adaptiveSample(midTop, tr,        center,   midRight,
                                   cMidTop, cTR,      cCenter,  cMidRight,  nextDepth);
        Color q3 = adaptiveSample(midLeft,  center,   bl,       midBottom,
                                   cMidLeft, cCenter,  cBL,     cMidBottom, nextDepth);
        Color q4 = adaptiveSample(center,  midRight,  midBottom, br,
                                   cCenter, cMidRight, cMidBottom, cBR,     nextDepth);

        return q1.add(q2, q3, q4).reduce(4);
    }

    /**
     * Returns the midpoint of two 3D points.
     *
     * @param a the first point
     * @param b the second point
     * @return the point exactly halfway between {@code a} and {@code b}
     */
    private Point midPoint(Point a, Point b) {
        // average = a + (b - a) / 2
        return a.add(b.subtract(a).scale(0.5));
    }

    /**
     * Returns true if all given colors look similar enough to this color
     * that we do not need to subdivide the pixel area any further.
     * <p>
     * Uses a per-channel absolute difference, compared against
     * {@link #ASS_COLOR_THRESHOLD}. This is intentionally looser than
     * {@link primitives.Color#equalColors} (which uses a 0.5 tolerance
     * designed for test assertions), because here we only care about
     * whether the region looks uniform to the human eye.
     * </p>
     *
     * @param colors the colors to compare against the first color
     * @return true if all colors are close enough to stop subdividing
     */
    private boolean colorsAreSimilar(Color... colors) {
        for (int i = 1; i < colors.length; i++)
            if (!colors[0].similarTo(colors[i], ASS_COLOR_THRESHOLD))
                return false;
        return true;
    }

    /**
     * Returns the 3D center point of the pixel at column {@code xIndex}
     * and row {@code yIndex} on the view plane.
     *
     * @param xIndex the column of the pixel
     * @param yIndex the row of the pixel
     * @return the center point of that pixel on the view plane
     */
    private Point computePixelCenter(int xIndex, int yIndex) {
        double xJ = (xIndex - (_nX - 1) / 2.0) * _pixelWidth;
        double yI = -(yIndex - (_nY - 1) / 2.0) * _pixelHeight;
        Point center = _vpCenter;
        if (!isZero(xJ)) center = center.add(_vRight.scale(xJ));
        if (!isZero(yI)) center = center.add(_vUp.scale(yI));
        return center;
    }

    // -----------------------------------------------------------------------
    // Builder — inner class
    // -----------------------------------------------------------------------

    /**
     * Builder for creating a {@link Camera} object step by step.
     * <p>
     * Call {@code Camera.getBuilder()} to get a Builder, use the set methods
     * to fill in the camera settings, then call {@code build()} to get a
     * finished Camera.
     * </p>
     * <p>
     * All set methods return {@code this} so calls can be chained together.
     * </p>
     */
    public static class Builder {

        /** The camera object being built. */
        private final Camera _camera = new Camera();

        /** A helper up-direction hint. Set to the Y axis by default. */
        private Vector _vUpHint = new Vector(0, 1, 0);
        /** A helper forward vector (can be null if target point was given). */
        private Vector _vToHelper = null;
        /** A helper target point (can be null if forward vector was given). */
        private Point _targetHelper = null;
        /** The clockwise rotation angle in degrees. 0 means no rotation. */
        private double _rotationAngle = 0;

        /**
         * Sets the camera position.
         *
         * @param location the position of the camera in 3D space
         * @return this Builder (for chaining)
         */
        public Builder setLocation(Point location) {
            _camera._p0 = location;
            return this;
        }

        /**
         * Sets the camera direction using a forward vector and an up-hint vector.
         *
         * @param to the direction the camera is looking
         * @param up a hint for the upward direction
         * @return this Builder (for chaining)
         */
        public Builder setDirection(Vector to, Vector up) {
            _vToHelper = to;
            _vUpHint = up;
            _targetHelper = null;
            return this;
        }

        /**
         * Sets the camera direction using a target point and an up-hint vector.
         *
         * @param target the point the camera is looking at
         * @param up     a hint for the upward direction
         * @return this Builder (for chaining)
         */
        public Builder setDirection(Point target, Vector up) {
            _targetHelper = target;
            _vUpHint = up;
            _vToHelper = null;
            return this;
        }

        /**
         * Sets the camera direction using only a target point.
         * Uses the Y axis as the up-direction hint.
         *
         * @param target the point the camera is looking at
         * @return this Builder (for chaining)
         */
        public Builder setDirection(Point target) {
            _targetHelper = target;
            _vToHelper = null;
            _vUpHint = new Vector(0, 1, 0);
            return this;
        }

        /**
         * Rotates the camera around its forward axis by the given angle.
         *
         * @param angleDegrees the clockwise rotation angle in degrees
         * @return this Builder (for chaining)
         */
        public Builder setRotation(double angleDegrees) {
            _rotationAngle = angleDegrees;
            return this;
        }

        /**
         * Sets the physical size of the view plane.
         *
         * @param width  the width of the view plane
         * @param height the height of the view plane
         * @return this Builder (for chaining)
         */
        public Builder setVpSize(double width, double height) {
            _camera._width = width;
            _camera._height = height;
            return this;
        }

        /**
         * Sets the distance from the camera to the view plane.
         *
         * @param distance the distance to the view plane
         * @return this Builder (for chaining)
         */
        public Builder setVpDistance(double distance) {
            _camera._distance = distance;
            return this;
        }

        /**
         * Sets the pixel resolution of the view plane.
         *
         * @param nX number of pixel columns
         * @param nY number of pixel rows
         * @return this Builder (for chaining)
         */
        public Builder setResolution(int nX, int nY) {
            _camera._nX = nX;
            _camera._nY = nY;
            return this;
        }

        /**
         * Sets the ray tracer and scene to use when rendering.
         *
         * @param scene the scene to render
         * @param type  the ray tracer type to use
         * @return this Builder (for chaining)
         */
        public Builder setRayTracer(Scene scene, RayTracerType type) {
            if (type == RayTracerType.SIMPLE)
                _camera._rayTracer = new SimpleRayTracer(scene);
            else
                throw new IllegalArgumentException("Unknown ray tracer type: " + type);
            return this;
        }

        /**
         * Sets the number of threads to use when rendering.
         * <p>
         * Values and their meaning:
         * <ul>
         *   <li>0 — no multi-threading (default)</li>
         *   <li>-1 — parallel stream (Java Fork-Join pool, usually fastest)</li>
         *   <li>-2 — raw threads, auto-count: logical cores minus spare threads</li>
         *   <li>1 or more — raw threads, exactly this many</li>
         * </ul>
         * </p>
         *
         * @param threads the thread-count setting
         * @return this Builder (for chaining)
         * @throws IllegalArgumentException if threads is less than -2
         */
        public Builder setMultithreading(int threads) {
            if (threads < -2)
                throw new IllegalArgumentException("Multithreading parameter must be -2 or higher");
            if (threads == -2) {
                int cores = Runtime.getRuntime().availableProcessors() - SPARE_THREADS;
                _camera._threadsCount = cores <= 2 ? 1 : cores;
            } else {
                _camera._threadsCount = threads;
            }
            return this;
        }

        /**
         * Enables progress printing to the console while rendering.
         * <p>
         * Pass 0 (or simply do not call this method) to disable printing.
         * A value of 1 prints every 1% of progress.
         * </p>
         *
         * @param interval how often to print the percentage (in percent units)
         * @return this Builder (for chaining)
         * @throws IllegalArgumentException if interval is negative
         */
        public Builder setDebugPrint(double interval) {
            if (interval < 0)
                throw new IllegalArgumentException("interval parameter must be non-negative");
            _camera._printInterval = interval;
            return this;
        }

        /**
         * Turns on anti-aliasing by setting the number of sample rays per pixel.
         * <p>
         * Pass 1 (the default) to keep the original single-ray behavior.
         * For demo images, 81 (a 9×9 grid) gives a good balance between
         * quality and render time. For the final image use 289 (17×17) or higher.
         * </p>
         *
         * @param raysPerPixel the total number of rays to shoot through each pixel
         * @return this Builder (for chaining)
         */
        public Builder setAntiAliasing(int raysPerPixel) {
            _camera._blackboard.setNumSamples(raysPerPixel);
            return this;
        }

        /**
         * Turns on adaptive super-sampling and sets how deep the recursion goes.
         * <p>
         * Adaptive super-sampling shoots only the rays that are needed. It
         * starts with the 4 corners of each pixel. If all 4 colors are similar,
         * it stops. If not, it splits into 4 sub-areas and checks each one.
         * This repeats up to {@code depth} times.
         * </p>
         * <p>
         * Pass 0 (the default) to turn adaptive super-sampling off and use
         * the regular anti-aliasing grid instead.
         * A depth of 3 gives quality similar to a 5×5 grid with far fewer
         * rays in uniform areas. Depth 4 matches a 9×9 grid.
         * </p>
         * <p>
         * Note: anti-aliasing ({@link #setAntiAliasing(int)}) must also be
         * set to more than 1 ray for this to activate. The number of rays
         * given to {@code setAntiAliasing} is not used when adaptive mode is
         * on — the depth controls the maximum quality instead.
         * </p>
         *
         * @param depth the recursion depth (0 = off, 1–6 = on)
         * @return this Builder (for chaining)
         * @throws IllegalArgumentException if depth is negative
         */
        public Builder setAdaptiveSuperSampling(int depth) {
            if (depth < 0)
                throw new IllegalArgumentException("Adaptive depth must be 0 or more");
            _camera._adaptiveDepth = depth;
            return this;
        }

        /**
         * Sets the pattern used to spread sample points inside the pixel.
         * The default is {@link SamplingPattern#GRID}.
         *
         * @param pattern the sampling pattern
         * @return this Builder (for chaining)
         */
        public Builder setSamplingPattern(SamplingPattern pattern) {
            _camera._blackboard.setPattern(pattern);
            return this;
        }

        /**
         * Sets the shape of the sampling area inside the pixel.
         * The default is {@link SamplingShape#SQUARE}.
         *
         * @param shape the target area shape
         * @return this Builder (for chaining)
         */
        public Builder setSamplingShape(SamplingShape shape) {
            _camera._blackboard.setShape(shape);
            return this;
        }

        /**
         * Finishes building the camera.
         *
         * @return the finished Camera object
         * @throws MissingResourceException if a required value was not set
         * @throws IllegalArgumentException if a value is invalid
         */
        public Camera build() {
            checkResolution();
            checkLocationAndDirection();
            checkViewPlane();
            checkRayTracer();
            try {
                return _camera.clone();
            } catch (CloneNotSupportedException e) {
                return null;
            }
        }

        // -----------------------------------------------------------------------
        // Private validation helpers
        // -----------------------------------------------------------------------

        /** Checks that the pixel resolution is positive. */
        private void checkResolution() {
            if (_camera._nX <= 0 || _camera._nY <= 0)
                throw new IllegalArgumentException(
                        "Resolution must be positive (got " + _camera._nX + " x " + _camera._nY + ")");
        }

        /**
         * Checks that the position and direction are set, then computes
         * vTo, vRight, and vUp.
         */
        private void checkLocationAndDirection() {
            if (_camera._p0 == null)
                throw new MissingResourceException(
                        "Camera position was not set", "Camera", "_p0");

            if (_vToHelper != null) {
                _camera._vTo = _vToHelper.normalize();
            } else if (_targetHelper != null) {
                _camera._vTo = _targetHelper.subtract(_camera._p0).normalize();
            } else {
                throw new MissingResourceException(
                        "Camera direction was not set", "Camera", "_vTo");
            }

            _camera._vRight = _camera._vTo.crossProduct(_vUpHint).normalize();
            _camera._vUp    = _camera._vRight.crossProduct(_camera._vTo).normalize();

            if (!isZero(_rotationAngle)) {
                double rad = Math.toRadians(_rotationAngle);
                double cos = Math.cos(rad);
                double sin = Math.sin(rad);
                Vector newVUp    = _camera._vUp.scale(cos).add(_camera._vRight.scale(-sin));
                Vector newVRight = _camera._vRight.scale(cos).add(_camera._vUp.scale(sin));
                _camera._vUp    = newVUp.normalize();
                _camera._vRight = newVRight.normalize();
            }
        }

        /**
         * Checks that the view plane size and distance are positive, then
         * computes the view-plane center and the pixel dimensions.
         */
        private void checkViewPlane() {
            if (_camera._distance <= 0)
                throw new IllegalArgumentException(
                        "View-plane distance must be positive (got " + _camera._distance + ")");
            if (_camera._width <= 0 || _camera._height <= 0)
                throw new IllegalArgumentException(
                        "View-plane size must be positive (got " + _camera._width
                                + " x " + _camera._height + ")");

            _camera._vpCenter    = _camera._p0.add(_camera._vTo.scale(_camera._distance));
            _camera._pixelWidth  = _camera._width  / _camera._nX;
            _camera._pixelHeight = _camera._height / _camera._nY;
            _camera._imageWriter = new ImageWriter(_camera._nX, _camera._nY);
        }

        /** Makes sure a ray tracer was set. Uses a simple tracer with an empty scene if not. */
        private void checkRayTracer() {
            if (_camera._rayTracer == null)
                setRayTracer(new scene.Scene("test"), RayTracerType.SIMPLE);
        }
    }
}
