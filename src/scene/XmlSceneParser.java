package scene;

import java.io.File;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import primitives.Material;
import primitives.Vector;
import geometries.api.Geometry;

/**
 * Reads a scene from an XML file.
 * <p>
 * The file must be in the {@code xml/} folder at the project root and use
 * the {@code .xml} extension. The file name passed to {@link #parse} should
 * not include the folder or extension.
 * </p>
 * <p>
 * Uses the built-in Java DOM parser — no extra library is needed.
 * </p>
 * <p>
 * Expected XML structure:
 * </p>
 * <pre>{@code
 * <scene background-color="75 127 90">
 *     <ambient-light color="255 191 191"/>
 *     <geometries>
 *         <sphere center="0 0 -100" radius="50"/>
 *         <triangle p0="..." p1="..." p2="..."/>
 *     </geometries>
 * </scene>
 * }</pre>
 */
public class XmlSceneParser extends SceneParser {

    /** Folder where XML scene files are stored, relative to the project root. */
    private static final String XML_FOLDER = System.getProperty("user.dir") + "/xml/";

    @Override
    public Scene parse(String fileName) {
        try {
            File file = new File(XML_FOLDER + fileName + ".xml");
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(file);
            doc.getDocumentElement().normalize();

            Element root = doc.getDocumentElement();
            Scene scene = new Scene(fileName);

            // Background color
            String bgColor = root.getAttribute("background-color");
            if (!bgColor.isEmpty())
                scene.setBackground(parseColor(bgColor));

            // Ambient light
            NodeList ambientNodes = root.getElementsByTagName("ambient-light");
            if (ambientNodes.getLength() > 0) {
                String color = ((Element) ambientNodes.item(0)).getAttribute("color");
                scene.setAmbientLight(new AmbientLight(parseColor(color)));
            }

            // Lights
            NodeList lightContainers = root.getElementsByTagName("lights");
            if (lightContainers.getLength() > 0)
                readLights(scene, (Element) lightContainers.item(0));

            // Geometry shapes
            NodeList geomContainers = root.getElementsByTagName("geometries");
            if (geomContainers.getLength() > 0)
                readGeometries(scene, (Element) geomContainers.item(0));

            return scene;
        } catch (Exception e) {
            throw new IllegalStateException("Could not read XML scene file: " + fileName, e);
        }
    }

    /**
     * Reads all geometry child elements inside the given parent element and
     * adds the corresponding shapes to the scene.
     * <p>
     * Override this method in a subclass to support more shape types.
     * </p>
     *
     * @param scene  the scene to add shapes to
     * @param parent the XML element that contains the geometry child elements
     */
    protected void readGeometries(Scene scene, Element parent) {
        NodeList spheres = parent.getElementsByTagName("sphere");
        for (int i = 0; i < spheres.getLength(); i++) {
            Element el = (Element) spheres.item(i);
            Geometry geom = parseSphere(
                    el.getAttribute("center"),
                    el.getAttribute("radius"));
            applyMaterialAndEmission(geom, el);
            scene.geometries.add(geom);
        }

        NodeList triangles = parent.getElementsByTagName("triangle");
        for (int i = 0; i < triangles.getLength(); i++) {
            Element el = (Element) triangles.item(i);
            Geometry geom = parseTriangle(
                    el.getAttribute("p0"),
                    el.getAttribute("p1"),
                    el.getAttribute("p2"));
            applyMaterialAndEmission(geom, el);
            scene.geometries.add(geom);
        }
    }

    /**
     * Applies material and emission properties from the XML element to the geometry.
     *
     * @param geom the geometry to modify
     * @param el   the XML element containing the attributes
     */
    private void applyMaterialAndEmission(Geometry geom, Element el) {
        if (el.hasAttribute("emission")) {
            geom.setEmission(parseColor(el.getAttribute("emission")));
        }
        Material mat = new Material();
        boolean hasMat = false;
        if (el.hasAttribute("kD")) {
            mat.setKD(parseDouble3(el.getAttribute("kD")));
            hasMat = true;
        }
        if (el.hasAttribute("kS")) {
            mat.setKS(parseDouble3(el.getAttribute("kS")));
            hasMat = true;
        }
        if (el.hasAttribute("shininess")) {
            mat.setShininess(Integer.parseInt(el.getAttribute("shininess")));
            hasMat = true;
        }
        if (el.hasAttribute("kT")) {
            mat.setKT(parseDouble3(el.getAttribute("kT")));
            hasMat = true;
        }
        if (el.hasAttribute("kR")) {
            mat.setKR(parseDouble3(el.getAttribute("kR")));
            hasMat = true;
        }
        if (hasMat) {
            geom.setMaterial(mat);
        }
    }

    /**
     * Reads all light child elements inside the given parent element and
     * adds them to the scene.
     *
     * @param scene  the scene to add lights to
     * @param parent the XML element that contains the light child elements
     */
    protected void readLights(Scene scene, Element parent) {
        NodeList directionals = parent.getElementsByTagName("directional-light");
        for (int i = 0; i < directionals.getLength(); i++) {
            Element el = (Element) directionals.item(i);
            scene.lights.add(new DirectionalLight(
                    parseColor(el.getAttribute("intensity")),
                    parseVector(el.getAttribute("direction"))
            ));
        }

        NodeList points = parent.getElementsByTagName("point-light");
        for (int i = 0; i < points.getLength(); i++) {
            Element el = (Element) points.item(i);
            PointLight pl = new PointLight(
                    parseColor(el.getAttribute("intensity")),
                    parsePoint(el.getAttribute("position"))
            );
            if (el.hasAttribute("kC")) pl.setKc(Double.parseDouble(el.getAttribute("kC")));
            if (el.hasAttribute("kL")) pl.setKl(Double.parseDouble(el.getAttribute("kL")));
            if (el.hasAttribute("kQ")) pl.setKq(Double.parseDouble(el.getAttribute("kQ")));
            scene.lights.add(pl);
        }

        NodeList spots = parent.getElementsByTagName("spot-light");
        for (int i = 0; i < spots.getLength(); i++) {
            Element el = (Element) spots.item(i);
            SpotLight sl = new SpotLight(
                    parseColor(el.getAttribute("intensity")),
                    parsePoint(el.getAttribute("position")),
                    parseVector(el.getAttribute("direction"))
            );
            if (el.hasAttribute("kC")) sl.setKc(Double.parseDouble(el.getAttribute("kC")));
            if (el.hasAttribute("kL")) sl.setKl(Double.parseDouble(el.getAttribute("kL")));
            if (el.hasAttribute("kQ")) sl.setKq(Double.parseDouble(el.getAttribute("kQ")));
            if (el.hasAttribute("narrow-beam")) sl.setNarrowBeam(Integer.parseInt(el.getAttribute("narrow-beam")));
            scene.lights.add(sl);
        }
    }
}
