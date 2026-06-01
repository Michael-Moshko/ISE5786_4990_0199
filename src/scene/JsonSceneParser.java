package scene;

import java.io.FileReader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import primitives.Material;
import primitives.Vector;
import geometries.api.Geometry;

/**
 * Reads a scene from a JSON file.
 * <p>
 * The file must be in the {@code json/} folder at the project root and use
 * the {@code .json} extension. The file name passed to {@link #parse} should
 * not include the folder or extension.
 * </p>
 * <p>
 * Uses the Gson library for JSON parsing.
 * </p>
 * <p>
 * Expected JSON structure:
 * </p>
 * <pre>{@code
 * {
 *   "background-color": "75 127 90",
 *   "ambient-light": { "color": "255 191 191" },
 *   "geometries": [
 *     { "type": "sphere",   "center": "0 0 -100", "radius": "50" },
 *     { "type": "triangle", "p0": "...", "p1": "...", "p2": "..." }
 *   ]
 * }
 * }</pre>
 */
public class JsonSceneParser extends SceneParser {

    /** Folder where JSON scene files are stored, relative to the project root. */
    private static final String JSON_FOLDER = System.getProperty("user.dir") + "/json/";

    @Override
    public Scene parse(String fileName) {
        try (FileReader reader = new FileReader(JSON_FOLDER + fileName + ".json")) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            Scene scene = new Scene(fileName);

            // Background color
            if (root.has("background-color"))
                scene.setBackground(parseColor(root.get("background-color").getAsString()));

            // Ambient light
            if (root.has("ambient-light")) {
                String color = root.getAsJsonObject("ambient-light").get("color").getAsString();
                scene.setAmbientLight(new AmbientLight(parseColor(color)));
            }

            // Lights
            if (root.has("lights"))
                readLights(scene, root.getAsJsonArray("lights"));

            // Geometry shapes
            if (root.has("geometries"))
                readGeometries(scene, root.getAsJsonArray("geometries"));

            return scene;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read JSON scene file: " + fileName, e);
        }
    }

    /**
     * Reads every entry in the geometry array and adds the matching shape to
     * the scene. Each entry must have a {@code "type"} field.
     * <p>
     * Override this method in a subclass to support more shape types.
     * </p>
     * <p>
     * Currently supported types: {@code "sphere"}, {@code "triangle"}.
     * </p>
     *
     * @param scene      the scene to add shapes to
     * @param geometries the JSON array of geometry objects
     * @throws IllegalArgumentException if an entry has an unknown type
     */
    protected void readGeometries(Scene scene, JsonArray geometries) {
        for (JsonElement entry : geometries) {
            JsonObject obj = entry.getAsJsonObject();
            String type = obj.get("type").getAsString();
            Geometry geom = switch (type) {
                case "sphere" -> parseSphere(
                        obj.get("center").getAsString(),
                        obj.get("radius").getAsString());
                case "triangle" -> parseTriangle(
                        obj.get("p0").getAsString(),
                        obj.get("p1").getAsString(),
                        obj.get("p2").getAsString());
                default -> throw new IllegalArgumentException("Unknown geometry type: " + type);
            };
            applyMaterialAndEmission(geom, obj);
            scene.geometries.add(geom);
        }
    }

    /**
     * Applies material and emission properties from the JSON object to the geometry.
     *
     * @param geom the geometry to modify
     * @param obj  the JSON object containing the attributes
     */
    private void applyMaterialAndEmission(Geometry geom, JsonObject obj) {
        if (obj.has("emission")) {
            geom.setEmission(parseColor(obj.get("emission").getAsString()));
        }
        Material mat = new Material();
        boolean hasMat = false;
        if (obj.has("kD")) {
            mat.setKD(parseDouble3(obj.get("kD").getAsString()));
            hasMat = true;
        }
        if (obj.has("kS")) {
            mat.setKS(parseDouble3(obj.get("kS").getAsString()));
            hasMat = true;
        }
        if (obj.has("shininess")) {
            mat.setShininess(obj.get("shininess").getAsInt());
            hasMat = true;
        }
        if (obj.has("kT")) {
            mat.setKT(parseDouble3(obj.get("kT").getAsString()));
            hasMat = true;
        }
        if (obj.has("kR")) {
            mat.setKR(parseDouble3(obj.get("kR").getAsString()));
            hasMat = true;
        }
        if (hasMat) {
            geom.setMaterial(mat);
        }
    }

    /**
     * Reads every entry in the light array and adds the matching light to
     * the scene. Each entry must have a {@code "type"} field.
     *
     * @param scene  the scene to add lights to
     * @param lights the JSON array of light objects
     * @throws IllegalArgumentException if an entry has an unknown type
     */
    protected void readLights(Scene scene, JsonArray lights) {
        for (JsonElement entry : lights) {
            JsonObject obj = entry.getAsJsonObject();
            String type = obj.get("type").getAsString();
            switch (type) {
                case "directional-light" -> {
                    scene.lights.add(new DirectionalLight(
                            parseColor(obj.get("intensity").getAsString()),
                            parseVector(obj.get("direction").getAsString())
                    ));
                }
                case "point-light" -> {
                    PointLight pl = new PointLight(
                            parseColor(obj.get("intensity").getAsString()),
                            parsePoint(obj.get("position").getAsString())
                    );
                    if (obj.has("kC")) pl.setKc(obj.get("kC").getAsDouble());
                    if (obj.has("kL")) pl.setKl(obj.get("kL").getAsDouble());
                    if (obj.has("kQ")) pl.setKq(obj.get("kQ").getAsDouble());
                    scene.lights.add(pl);
                }
                case "spot-light" -> {
                    SpotLight sl = new SpotLight(
                            parseColor(obj.get("intensity").getAsString()),
                            parsePoint(obj.get("position").getAsString()),
                            parseVector(obj.get("direction").getAsString())
                    );
                    if (obj.has("kC")) sl.setKc(obj.get("kC").getAsDouble());
                    if (obj.has("kL")) sl.setKl(obj.get("kL").getAsDouble());
                    if (obj.has("kQ")) sl.setKq(obj.get("kQ").getAsDouble());
                    if (obj.has("narrow-beam")) sl.setNarrowBeam(obj.get("narrow-beam").getAsInt());
                    scene.lights.add(sl);
                }
                default -> throw new IllegalArgumentException("Unknown light type: " + type);
            }
        }
    }
}
