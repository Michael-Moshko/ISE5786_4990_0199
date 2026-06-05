package scene;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import geometries.api.Geometry;
import lighting.SpotLight;
import primitives.Material;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the crown-format JSON scene file.
 * <p>
 * This format is different from the standard one:
 * <ul>
 *   <li>Everything is wrapped inside a {@code "scene"} object.</li>
 *   <li>Geometry types are identified by their key name (e.g. {@code "sphere"},
 *       {@code "triangle"}) instead of a {@code "type"} field.</li>
 *   <li>Triangles store their three vertices in a JSON array.</li>
 *   <li>Materials are listed in a separate {@code "materials"} array and
 *       linked to geometries by index.</li>
 *   <li>Lights use {@code "spot"} as a key instead of {@code "type": "spot-light"}.</li>
 * </ul>
 */
public class CrownJsonParser extends SceneParser {

    /** Folder where JSON scene files are stored, relative to the project root. */
    private static final String JSON_FOLDER = System.getProperty("user.dir") + "/json/";

    @Override
    public Scene parse(String fileName) {
        try (FileReader reader = new FileReader(JSON_FOLDER + fileName + ".json")) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            // Unwrap the "scene" wrapper if present
            JsonObject sceneObj = root.has("scene") ? root.getAsJsonObject("scene") : root;

            Scene scene = new Scene(fileName);

            // Read the materials array first so we can look them up by index
            List<Material> materials = new ArrayList<>();
            if (sceneObj.has("materials")) {
                for (JsonElement matEl : sceneObj.getAsJsonArray("materials")) {
                    materials.add(parseMaterial(matEl.getAsJsonObject()));
                }
            }

            // Read geometries
            if (sceneObj.has("geometries")) {
                for (JsonElement entry : sceneObj.getAsJsonArray("geometries")) {
                    JsonObject obj = entry.getAsJsonObject();
                    Geometry geom;

                    if (obj.has("sphere")) {
                        JsonObject s = obj.getAsJsonObject("sphere");
                        geom = parseSphere(
                                s.get("center").getAsString(),
                                String.valueOf(s.get("radius").getAsDouble()));
                    } else if (obj.has("triangle")) {
                        JsonArray verts = obj.getAsJsonArray("triangle");
                        geom = parseTriangle(
                                verts.get(0).getAsString(),
                                verts.get(1).getAsString(),
                                verts.get(2).getAsString());
                    } else {
                        continue; // skip unknown types
                    }

                    // Emission
                    if (obj.has("emission")) {
                        geom.setEmission(parseColor(obj.get("emission").getAsString()));
                    }

                    // Material by index
                    if (obj.has("material")) {
                        int matIndex = Integer.parseInt(obj.get("material").getAsString());
                        if (matIndex >= 0 && matIndex < materials.size()) {
                            geom.setMaterial(materials.get(matIndex));
                        }
                    }

                    scene.geometries.add(geom);
                }
            }

            // Read lights
            if (sceneObj.has("lights")) {
                for (JsonElement entry : sceneObj.getAsJsonArray("lights")) {
                    JsonObject obj = entry.getAsJsonObject();
                    if (obj.has("spot")) {
                        JsonObject spot = obj.getAsJsonObject("spot");
                        SpotLight sl = new SpotLight(
                                parseColor(spot.get("color").getAsString()),
                                parsePoint(spot.get("position").getAsString()),
                                parseVector(spot.get("direction").getAsString()));
                        if (spot.has("kC")) sl.setKc(spot.get("kC").getAsDouble());
                        if (spot.has("kL")) sl.setKl(spot.get("kL").getAsDouble());
                        if (spot.has("kQ")) sl.setKq(spot.get("kQ").getAsDouble());
                        scene.lights.add(sl);
                    }
                }
            }

            return scene;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read crown JSON scene file: " + fileName, e);
        }
    }

    /**
     * Reads a material from a JSON object in the crown format.
     * <p>
     * Field names are lowercase: {@code kd}, {@code ks}, {@code ns}, {@code kr}.
     *
     * @param obj the JSON object describing the material
     * @return the parsed material
     */
    private Material parseMaterial(JsonObject obj) {
        Material mat = new Material();
        if (obj.has("kd")) mat.setKD(obj.get("kd").getAsDouble());
        if (obj.has("ks")) mat.setKS(obj.get("ks").getAsDouble());
        if (obj.has("ns")) mat.setShininess((int) obj.get("ns").getAsDouble());
        if (obj.has("kr")) mat.setKR(obj.get("kr").getAsDouble());
        if (obj.has("kt")) mat.setKT(obj.get("kt").getAsDouble());
        return mat;
    }
}
