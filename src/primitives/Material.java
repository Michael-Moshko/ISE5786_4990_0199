package primitives;

/**
 * Holds the surface properties of a geometric shape.
 * <p>
 * This is a plain data structure (PDS): all fields are public, there are no
 * getters, and the setters return {@code this} so they can be chained.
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
     * How much of the incoming light this material scatters in all directions (diffuse).
     * <p>
     * A value of {@code (0,0,0)} (the default) means no diffuse reflection.
     * </p>
     */
    public Double3 kD = Double3.ZERO;

    /**
     * How much of the incoming light this material reflects as a sharp highlight (specular).
     * <p>
     * A value of {@code (0,0,0)} (the default) means no specular reflection.
     * </p>
     */
    public Double3 kS = Double3.ZERO;

    /**
     * How sharp and focused the specular highlight is.
     * <p>
     * Higher values create a smaller, sharper highlight.
     * A value of {@code 0} means no shininess.
     * </p>
     */
    public int nShininess = 0;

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

    /**
     * Sets the diffuse reflection factor using separate RGB components.
     *
     * @param kD the new diffuse factor as a {@link Double3}
     * @return this material, to allow chained calls
     */
    public Material setKD(Double3 kD) {
        this.kD = kD;
        return this;
    }

    /**
     * Sets the diffuse reflection factor to the same value for all channels.
     *
     * @param kD the new diffuse factor applied equally to R, G, and B
     * @return this material, to allow chained calls
     */
    public Material setKD(double kD) {
        this.kD = new Double3(kD);
        return this;
    }

    /**
     * Sets the specular reflection factor using separate RGB components.
     *
     * @param kS the new specular factor as a {@link Double3}
     * @return this material, to allow chained calls
     */
    public Material setKS(Double3 kS) {
        this.kS = kS;
        return this;
    }

    /**
     * Sets the specular reflection factor to the same value for all channels.
     *
     * @param kS the new specular factor applied equally to R, G, and B
     * @return this material, to allow chained calls
     */
    public Material setKS(double kS) {
        this.kS = new Double3(kS);
        return this;
    }

    /**
     * Sets how sharp and focused the specular highlight is.
     * <p>
     * Higher values create a smaller, sharper highlight.
     * </p>
     *
     * @param shininess the shininess exponent (should be a positive integer)
     * @return this material, to allow chained calls
     */
    public Material setShininess(int shininess) {
        this.nShininess = shininess;
        return this;
    }

    /**
     * How much light passes through this material (transparency).
     * <p>
     * A value of {@code (0,0,0)} (the default) means fully opaque.
     * A value of {@code (1,1,1)} means fully transparent.
     * </p>
     */
    public Double3 kT = Double3.ZERO;

    /**
     * How much light bounces off this material as a mirror reflection.
     * <p>
     * A value of {@code (0,0,0)} (the default) means no reflection.
     * A value of {@code (1,1,1)} means a perfect mirror.
     * </p>
     */
    public Double3 kR = Double3.ZERO;

    /**
     * Sets the transparency factor using separate RGB components.
     *
     * @param kT the new transparency factor as a {@link Double3}
     * @return this material, to allow chained calls
     */
    public Material setKT(Double3 kT) {
        this.kT = kT;
        return this;
    }

    /**
     * Sets the transparency factor to the same value for all channels.
     *
     * @param kT the new transparency factor applied equally to R, G, and B
     * @return this material, to allow chained calls
     */
    public Material setKT(double kT) {
        this.kT = new Double3(kT);
        return this;
    }

    /**
     * Sets the reflection factor using separate RGB components.
     *
     * @param kR the new reflection factor as a {@link Double3}
     * @return this material, to allow chained calls
     */
    public Material setKR(Double3 kR) {
        this.kR = kR;
        return this;
    }

    /**
     * Sets the reflection factor to the same value for all channels.
     *
     * @param kR the new reflection factor applied equally to R, G, and B
     * @return this material, to allow chained calls
     */
    public Material setKR(double kR) {
        this.kR = new Double3(kR);
        return this;
    }
}
