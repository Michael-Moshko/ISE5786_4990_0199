package scene;

import geometries.impl.Sphere;
import geometries.impl.Triangle;
import primitives.Color;
import primitives.Double3;
import primitives.Point;

/**
 * Base class for all scene file parsers.
 * <p>
 * Each concrete subclass reads one file format (XML, JSON, etc.) and
 * returns a fully built {@link Scene} object. Shared helpers for turning
 * plain text into colors, points, and shapes live here so they do not
 * need to be repeated in every subclass.
 * </p>
 * <p>
 * This class is designed to grow: when future stages add lights, materials,
 * or other scene elements, add the matching helper methods here and call them
 * from each subclass.
 * </p>
 */
public abstract class SceneParser {

    /**
     * Reads a scene from the named file and returns it as a {@link Scene}.
     * <p>
     * The file name should not include the folder path or the file extension.
     * Each subclass knows which folder and extension to use.
     * </p>
     *
     * @param fileName the name of the scene file, without extension
     * @return the scene described in the file
     * @throws IllegalStateException if the file cannot be read or is not valid
     */
    public abstract Scene parse(String fileName);

    /**
     * Reads three integers from a space-separated string and returns a {@link Color}.
     * <p>
     * Example input: {@code "255 128 0"} → red=255, green=128, blue=0.
     * </p>
     *
     * @param text the color text in "r g b" format
     * @return the matching color
     */
    protected Color parseColor(String text) {
        String[] parts = text.trim().split("\\s+");
        return new Color(
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2])
        );
    }

    /**
     * Reads three numbers from a space-separated string and returns a {@link Point}.
     * <p>
     * Example input: {@code "1.0 -2.5 3"} → Point(1.0, -2.5, 3.0).
     * </p>
     *
     * @param text the point text in "x y z" format
     * @return the matching point
     */
    protected Point parsePoint(String text) {
        String[] parts = text.trim().split("\\s+");
        return new Point(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    /**
     * Reads three numbers from a space-separated string and returns a {@link Vector}.
     * <p>
     * Example input: {@code "1.0 -2.5 3"} → Vector(1.0, -2.5, 3.0).
     * </p>
     *
     * @param text the vector text in "x y z" format
     * @return the matching vector
     */
    protected primitives.Vector parseVector(String text) {
        String[] parts = text.trim().split("\\s+");
        return new primitives.Vector(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    /**
     * Reads one or three numbers from a string and returns a {@link Double3}.
     * <p>
     * Example input: {@code "0.5"} → Double3(0.5).
     * Example input: {@code "0.5 0 0.1"} → Double3(0.5, 0.0, 0.1).
     * </p>
     *
     * @param text the Double3 text
     * @return the matching Double3
     */
    protected Double3 parseDouble3(String text) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length == 1) {
            return new Double3(Double.parseDouble(parts[0]));
        }
        return new Double3(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2])
        );
    }

    /**
     * Creates a {@link Sphere} from a center point text and a radius text.
     *
     * @param centerText the center in "x y z" format
     * @param radiusText the radius as a number (e.g. {@code "50"})
     * @return the sphere
     */
    protected Sphere parseSphere(String centerText, String radiusText) {
        return new Sphere(parsePoint(centerText), Double.parseDouble(radiusText.trim()));
    }

    /**
     * Creates a {@link Triangle} from three vertex texts.
     *
     * @param p0Text the first vertex in "x y z" format
     * @param p1Text the second vertex in "x y z" format
     * @param p2Text the third vertex in "x y z" format
     * @return the triangle
     */
    protected Triangle parseTriangle(String p0Text, String p1Text, String p2Text) {
        return new Triangle(parsePoint(p0Text), parsePoint(p1Text), parsePoint(p2Text));
    }
}
