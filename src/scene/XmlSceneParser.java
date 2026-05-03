package scene;

import java.io.File;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import lighting.AmbientLight;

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
            scene.geometries.add(parseSphere(
                    el.getAttribute("center"),
                    el.getAttribute("radius")));
        }

        NodeList triangles = parent.getElementsByTagName("triangle");
        for (int i = 0; i < triangles.getLength(); i++) {
            Element el = (Element) triangles.item(i);
            scene.geometries.add(parseTriangle(
                    el.getAttribute("p0"),
                    el.getAttribute("p1"),
                    el.getAttribute("p2")));
        }
    }
}
