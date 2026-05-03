package scene;

import java.io.FileReader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lighting.AmbientLight;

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
            switch (type) {
                case "sphere" -> scene.geometries.add(
                        parseSphere(
                                obj.get("center").getAsString(),
                                obj.get("radius").getAsString()));
                case "triangle" -> scene.geometries.add(
                        parseTriangle(
                                obj.get("p0").getAsString(),
                                obj.get("p1").getAsString(),
                                obj.get("p2").getAsString()));
                default -> throw new IllegalArgumentException("Unknown geometry type: " + type);
            }
        }
    }
}
