package primitives;

/**
 * Holds the surface properties of a geometric shape.
 * <p>
 * This is a plain data structure (PDS): all fields are public, there are no
 * getters, and the setters return {@code this} so they can be chained.
 * </p>
 * <p>
 * At the moment, only the ambient attenuation factor {@link #kA} is stored
 * here. More coefficients (diffuse, specular, …) will be added in later stages.
 * </p>
 */
public class Material {

    /**
     * Default constructor — creates a material with all default values.
     * <p>
     * This constructor exists only to satisfy the JavaDoc generator.
     * </p>
     */
    public Material() { /* default values are set inline on the fields */ }

    /**
     * How much of the scene's ambient light this material reflects.
     * <p>
     * A value of {@code (1,1,1)} (the default) means the full ambient light
     * is reflected. Lower values darken the surface.
     * </p>
     */
    public Double3 kA = Double3.ONE;

    /**
     * Sets the ambient attenuation factor using separate RGB components.
     *
     * @param kA the new ambient factor as a {@link Double3}
     * @return this material, to allow chained calls
     */
    public Material setKA(Double3 kA) {
        this.kA = kA;
        return this;
    }

    /**
     * Sets the ambient attenuation factor to the same value for all channels.
     *
     * @param kA the new ambient factor applied equally to R, G, and B
     * @return this material, to allow chained calls
     */
    public Material setKA(double kA) {
        this.kA = new Double3(kA);
        return this;
    }
}
