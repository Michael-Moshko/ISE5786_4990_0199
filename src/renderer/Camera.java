package renderer;

import java.util.MissingResourceException;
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
 * This class implements {@link Cloneable} so the Builder can safely copy the
 * camera object when {@code build()} is called.
 * </p>
 */
public class Camera implements Cloneable {

    // -----------------------------------------------------------------------
    // Position and direction fields
    // -----------------------------------------------------------------------

    /**
     * The position of the camera in 3D space.
     */
    private Point _p0;

    /**
     * The direction the camera is looking (unit vector).
     */
    private Vector _vTo;

    /**
     * The upward direction of the camera (unit vector, perpendicular to _vTo).
     */
    private Vector _vUp;

    /**
     * The rightward direction (unit vector, computed from _vTo and _vUp).
     */
    private Vector _vRight;

    // -----------------------------------------------------------------------
    // View-plane settings
    // -----------------------------------------------------------------------

    /**
     * Distance from the camera to the view plane. Must be positive.
     */
    private double _distance;

    /**
     * Physical width of the view plane. Must be positive.
     */
    private double _width;

    /**
     * Physical height of the view plane. Must be positive.
     */
    private double _height;

    /**
     * Number of pixel columns (X resolution). Default is 1.
     */
    private int _nX = 1;

    /**
     * Number of pixel rows (Y resolution). Default is 1.
     */
    private int _nY = 1;

    // -----------------------------------------------------------------------
    // Computed helper fields (filled in by build())
    // -----------------------------------------------------------------------

    /**
     * The center point of the view plane in 3D space.
     */
    private Point _vpCenter;

    /**
     * The width of one pixel on the view plane.
     */
    private double _pixelWidth;

    /**
     * The height of one pixel on the view plane.
     */
    private double _pixelHeight;

    // -----------------------------------------------------------------------
    // Rendering fields (set by Builder)
    // -----------------------------------------------------------------------

    /**
     * Writes pixel colours to the image file.
     */
    private ImageWriter _imageWriter;

    /**
     * Traces each ray and returns a colour.
     */
    private RayTracerBase _rayTracer;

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
    // Main method — shoot a ray through a pixel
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
        // How far this pixel's center is from the view-plane center
        double xJ = (xIndex - (_nX - 1) / 2.0) * _pixelWidth;
        double yI = -(yIndex - (_nY - 1) / 2.0) * _pixelHeight;

        // Start from the view-plane center, then shift by xJ and yI.
        // We guard against zero to avoid creating a zero vector (which throws).
        Point pIJ = _vpCenter;
        if (!isZero(xJ)) pIJ = pIJ.add(_vRight.scale(xJ));
        if (!isZero(yI)) pIJ = pIJ.add(_vUp.scale(yI));

        return new Ray(_p0, pIJ.subtract(_p0));
    }

    // -----------------------------------------------------------------------
    // Rendering methods
    // -----------------------------------------------------------------------

    /**
     * Renders the full image by shooting a ray through every pixel.
     * <p>
     * Goes through all rows and columns and calls {@code castRay} for each pixel.
     * </p>
     *
     * @return this camera (for chaining)
     */
    public Camera renderImage() {
        for (int i = 0; i < _nY; i++)
            for (int j = 0; j < _nX; j++)
                castRay(j, i);
        return this;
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
     * <p>
     * Returns {@code this} so calls can be chained, but it is fine to discard
     * the return value when this is the last step in a chain.
     * </p>
     *
     * @param fileName the name of the file to save (without extension)
     * @return this camera (for chaining)
     */
    @SuppressWarnings("UnusedReturnValue")
    public Camera writeToImage(String fileName) {
        _imageWriter.writeToImage(fileName);
        return this;
    }

    /**
     * Shoots a ray through one pixel, traces it, and paints the pixel.
     *
     * @param xIndex the column of the pixel
     * @param yIndex the row of the pixel
     */
    private void castRay(int xIndex, int yIndex) {
        Ray ray = constructRay(xIndex, yIndex);
        Color color = _rayTracer.traceRay(ray);
        _imageWriter.writePixel(xIndex, yIndex, color);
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

        /**
         * The camera object being built.
         */
        private final Camera _camera = new Camera();

        // Helper fields used while building — these are temporary
        /**
         * A helper up-direction hint. Set to the Y axis by default.
         */
        private Vector _vUpHint = new Vector(0, 1, 0);
        /**
         * A helper forward vector (can be null if target point was given).
         */
        private Vector _vToHelper = null;
        /**
         * A helper target point (can be null if forward vector was given).
         */
        private Point _targetHelper = null;

        /**
         * The clockwise rotation angle (in degrees) applied around the forward ({@code vTo})
         * axis. A value of {@code 0} (the default) means no rotation.
         * <p>
         * Think of this as the artistic "camera roll" — the camera keeps its position
         * and the direction it points, but rotates around that axis.
         * </p>
         */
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
         * <p>
         * The up-hint does not need to be exactly perpendicular to the forward
         * direction — the real up vector is computed in {@code build()}.
         * </p>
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
         * <p>
         * The forward direction is computed from the camera position to the target.
         * The up-hint does not need to be exactly perpendicular.
         * </p>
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
         * <p>
         * The forward direction is computed from the camera position to the target.
         * The Y axis is used as the up-direction hint.
         * </p>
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
         * Rotates the camera around its forward ({@code vTo}) axis by the given angle.
         * <p>
         * A positive angle rotates clockwise when looking in the direction the camera
         * is pointing. The angle is specified in degrees and converted to radians
         * internally using {@link Math#toRadians(double)}.
         * </p>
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
         * <p>
         * If this method is never called, the resolution defaults to 1×1
         * (one pixel).
         * </p>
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
         * <p>
         * This also determines which scene the camera renders.
         * </p>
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
         * Finishes building the camera.
         * <p>
         * Checks that all required values are set and valid, computes the
         * derived fields (right vector, view-plane center, pixel size), then
         * returns a ready-to-use Camera.
         * </p>
         *
         * @return the finished Camera object
         * @throws MissingResourceException if a required value was not set
         * @throws IllegalArgumentException if a value is invalid (e.g. negative)
         */
        public Camera build() {
            checkResolution();
            checkLocationAndDirection();
            checkViewPlane();
            checkRayTracer();
            try {
                return _camera.clone();
            } catch (CloneNotSupportedException e) {
                return null; // Cannot happen — Camera implements Cloneable
            }
        }

        // -----------------------------------------------------------------------
        // Private helper methods
        // -----------------------------------------------------------------------

        /**
         * Checks that the pixel resolution is positive.
         * Throws if nX or nY is zero or negative.
         */
        private void checkResolution() {
            if (_camera._nX <= 0 || _camera._nY <= 0)
                throw new IllegalArgumentException(
                        "Resolution must be positive (got " + _camera._nX + " x " + _camera._nY + ")");
        }

        /**
         * Checks that the position and direction are set, then computes
         * and stores vTo, vRight, and vUp in the camera.
         */
        private void checkLocationAndDirection() {
            if (_camera._p0 == null)
                throw new MissingResourceException(
                        "Camera position was not set", "Camera", "_p0");

            // Figure out the forward vector
            if (_vToHelper != null) {
                _camera._vTo = _vToHelper.normalize();
            } else if (_targetHelper != null) {
                _camera._vTo = _targetHelper.subtract(_camera._p0).normalize();
            } else {
                throw new MissingResourceException(
                        "Camera direction was not set (no forward vector or target point)",
                        "Camera", "_vTo");
            }

            // Compute right and true-up from the forward vector and the up hint
            _camera._vRight = _camera._vTo.crossProduct(_vUpHint).normalize();
            _camera._vUp = _camera._vRight.crossProduct(_camera._vTo).normalize();

            // Apply optional clockwise roll rotation around vTo
            if (!isZero(_rotationAngle)) {
                double rad = Math.toRadians(_rotationAngle);
                double cos = Math.cos(rad);
                double sin = Math.sin(rad);
                // Rotate vUp and vRight around vTo by the given angle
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

            // Compute the point at the center of the view plane
            _camera._vpCenter = _camera._p0.add(_camera._vTo.scale(_camera._distance));

            // Compute the size of one pixel
            _camera._pixelWidth = _camera._width / _camera._nX;
            _camera._pixelHeight = _camera._height / _camera._nY;

            // Create the image writer now that we know the resolution
            _camera._imageWriter = new ImageWriter(_camera._nX, _camera._nY);
        }

        /**
         * Makes sure a ray tracer was set. If not, uses a simple tracer with an empty scene.
         */
        private void checkRayTracer() {
            if (_camera._rayTracer == null)
                setRayTracer(new scene.Scene("test"), RayTracerType.SIMPLE);
        }
    }
}
