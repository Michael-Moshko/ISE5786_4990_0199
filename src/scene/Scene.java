package scene;

import java.util.LinkedList;
import java.util.List;

import geometries.impl.Geometries;
import lighting.AmbientLight;
import lighting.LightSource;
import primitives.Color;

/**
 * Holds all the data that makes up a scene.
 * <p>
 * A scene contains the geometry of objects, a background colour, an
 * ambient light setting, and a list of external light sources.
 * This class only stores data — it has no logic.
 * All fields are {@code public} so they can be read and written directly.
 * </p>
 * <p>
 * Use the setter methods to build up a scene using chained calls.
 * </p>
 */
public class Scene {

    /** The name of this scene. */
    public final String name;

    /** The background colour shown where no object is hit. Default is black. */
    public Color background = Color.BLACK;

    /** The ambient light for this scene. Default is no ambient light. */
    public AmbientLight ambientLight = AmbientLight.NONE;

    /** All the geometric objects in this scene. Never null. */
    public Geometries geometries = new Geometries();

    /**
     * All the external light sources in this scene.
     * <p>
     * The renderer loops over this list and adds each light's contribution
     * to every visible surface point.
     * </p>
     */
    public List<LightSource> lights = new LinkedList<>();

    /**
     * Creates a new scene with the given name.
     * <p>
     * All other fields are set to their default values.
     * </p>
     *
     * @param name the name of the scene
     */
    public Scene(String name) {
        this.name = name;
    }

    /**
     * Sets the background colour of the scene.
     *
     * @param background the colour shown where no object is hit
     * @return this scene (for chaining)
     */
    public Scene setBackground(Color background) {
        this.background = background;
        return this;
    }

    /**
     * Sets the ambient light of the scene.
     *
     * @param ambientLight the ambient light to use
     * @return this scene (for chaining)
     */
    public Scene setAmbientLight(AmbientLight ambientLight) {
        this.ambientLight = ambientLight;
        return this;
    }

    /**
     * Sets the collection of geometric objects in the scene.
     *
     * @param geometries the objects to include in the scene
     * @return this scene (for chaining)
     */
    public Scene setGeometries(Geometries geometries) {
        this.geometries = geometries;
        return this;
    }

    /**
     * Sets the list of external light sources for this scene.
     *
     * @param lights the list of light sources to use
     * @return this scene (for chaining)
     */
    public Scene setLights(List<LightSource> lights) {
        this.lights = lights;
        return this;
    }
}
