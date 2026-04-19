package geometries.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import geometries.impl.Plane;
import geometries.impl.Polygon;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Unit tests for class {@link Polygon}.
 * The tests verify:
 * <ul>
 * <li>Polygon constructor validity</li>
 * <li>{@link Polygon#getNormal(Point)}</li>
 * <li>{@link Polygon#findIntersections(Ray)}</li>
 * </ul>
 * Tests follow the methodology of
 * Equivalence Partitions (EP) and Boundary Values (BVA).
 */
class PolygonTests {
   /** Default constructor to satisfy JavaDoc generator */
   PolygonTests() { /* to satisfy JavaDoc generator */ }

   /** Vertex (1,0,0) used in polygon tests */
   private static final Point  POINT_X       = new Point(1, 0, 0);
   /** Vertex (0,1,0) used in polygon tests */
   private static final Point  POINT_Y       = new Point(0, 1, 0);
   /** Vertex (0,0,1) used in polygon tests */
   private static final Point  POINT_Z       = new Point(0, 0, 1);

   /** Additional vertex used for valid polygon construction */
   private static final Point  POINT1        = new Point(-1, 1, 1);
   /** Point not in the polygon plane */
   private static final Point  POINT2        = new Point(0, 2, 2);
   /** Point that creates a concave polygon */
   private static final Point  POINT3        = new Point(0.5, 0.25, 0.5);
   /** Point located on one of the polygon edges */
   private static final Point  POINT4        = new Point(0, 0.5, 0.5);

   /**
    * Delta value for accuracy when comparing double values.
    */
   private static final double DELTA         = 1e-6;

   /** Error message for wrong plane intersection */
   private static final String ERROR_PLANE   = "ERROR: wrong intersection with plane";
   /** Error message for wrong polygon intersection */
   private static final String ERROR_POLYGON = "ERROR: wrong polygon intersection";

   /**
    * Test method for {@link Polygon#Polygon(Point...)}.
    * Verifies correct and incorrect polygon constructions.
    */
   @Test
   void testConstructor() {

      // ============ Equivalence Partitions Tests ==============

      // TC01: Correct convex quadrilateral with vertices in correct order
      assertDoesNotThrow(() -> new Polygon(POINT_Z, POINT_X, POINT_Y, POINT1),
                         "Failed constructing a correct polygon");

      // TC02: Wrong vertices order
      assertThrows(IllegalArgumentException.class, () -> new Polygon(POINT_Z, POINT_Y, POINT_X, POINT1),
                   "Constructed a polygon with wrong order of vertices");

      // TC03: Vertices not in the same plane
      assertThrows(IllegalArgumentException.class, () -> new Polygon(POINT_Z, POINT_X, POINT_Y, POINT2),
                   "Constructed a polygon with vertices that are not in the same plane");

      // TC04: Concave quadrilateral
      assertThrows(IllegalArgumentException.class, () -> new Polygon(POINT_Z, POINT_X, POINT_Y, POINT3),
                   "Constructed a concave polygon");

      // =============== Boundary Values Tests ==================

      // TC11: Vertex on a side
      assertThrows(IllegalArgumentException.class, () -> new Polygon(POINT_Z, POINT_X, POINT_Y, POINT4),
                   "Constructed a polygon with a vertex on a side");

      // TC12: Last point equals first point
      assertThrows(IllegalArgumentException.class, () -> new Polygon(POINT_Z, POINT_X, POINT_Y, POINT_Z),
                   "Constructed a polygon with duplicate first/last vertex");

      // TC13: Co-located points
      assertThrows(IllegalArgumentException.class, () -> new Polygon(POINT_Z, POINT_X, POINT_Y, POINT_Y),
                   "Constructed a polygon with co-located vertices");
   }

   /**
    * Test method for {@link Polygon#getNormal(Point)}.
    * Verifies that the returned normal vector is unit length and orthogonal
    * to all polygon edges.
    */
   @Test
   void testGetNormal() {
      // ============ Equivalence Partitions Tests ==============
      Point[] pts     =
         { POINT_Z, POINT_X, POINT_Y, POINT1 };
      Polygon polygon = new Polygon(pts);
      // Ensure method does not throw exception
      assertDoesNotThrow(() -> polygon.getNormal(POINT_Z), "getNormal() threw unexpected exception");
      Vector result = polygon.getNormal(POINT_Z);
      // Ensure |n| = 1
      assertEquals(1, result.length(), DELTA, "Polygon normal is not a unit vector");
      // Ensure normal is orthogonal to all edges
      for (int i = 0; i < pts.length; ++i) {
         Vector edge = pts[i].subtract(pts[i == 0 ? pts.length - 1 : i - 1]);
         assertEquals(0d, result.dotProduct(edge), DELTA, "Polygon normal is not orthogonal to an edge");
      }
   }

   /**
    * Test method for {@link Polygon#findIntersections(Ray)}.
    * <p>
    * Uses a convex quadrilateral (axis-aligned square) in the z = 0 plane:
    * vertices A(0,0,0), B(4,0,0), C(4,4,0), D(0,4,0).
    * All test rays approach from below (z = -1) pointing straight up (+Z),
    * so the plane intersection is guaranteed for polygon-specific cases.
    * </p>
    * Plane cases from §24.2 are also repeated with this polygon's plane.
    */
   @Test
   void testFindIntersections() {
      // Convex square in z = 0: A(0,0,0), B(4,0,0), C(4,4,0), D(0,4,0)
      Polygon quad = new Polygon(
              new Point(0, 0, 0),
              new Point(4, 0, 0),
              new Point(4, 4, 0),
              new Point(0, 4, 0));

      // Ray direction from below pointing straight up (along +Z)
      Vector up = new Vector(0, 0, 1);

      // ============ Equivalence Partitions Tests ==============

      // EP01: Intersection point is strictly inside the polygon
      List<Point> result = quad.findIntersections(new Ray(new Point(2, 2, -1), up));
      assertEquals(1, result.size(),
              "EP01: Ray hitting interior of polygon must return 1 point");

      // EP02: Intersection point is outside the polygon, against an edge (right of it)
      assertNull(
              quad.findIntersections(new Ray(new Point(5, 2, -1), up)),
              "EP02: Ray hitting outside against edge must return null");

      // EP03: Intersection point is outside the polygon, against a vertex (corner area)
      assertNull(
              quad.findIntersections(new Ray(new Point(-1, -1, -1), up)),
              "EP03: Ray hitting outside against vertex must return null");

      // =============== Boundary Values Tests ==================

      // BVA01: Intersection point is exactly on an edge (midpoint of bottom edge AB)
      assertNull(
              quad.findIntersections(new Ray(new Point(2, 0, -1), up)),
              "BVA01: Ray hitting exactly on an edge must return null");

      // BVA02: Intersection point is exactly at a vertex (vertex A)
      assertNull(
              quad.findIntersections(new Ray(new Point(0, 0, -1), up)),
              "BVA02: Ray hitting exactly at a vertex must return null");

      // BVA03: Intersection point is on the extension of an edge (past vertex B on X-axis)
      assertNull(
              quad.findIntersections(new Ray(new Point(5, 0, -1), up)),
              "BVA03: Ray hitting edge continuation outside polygon must return null");

      // --- Plane cases applied to this polygon's plane (z = 0) ---

      // BVA04: Ray parallel to the polygon plane and NOT in it — no intersection
      assertNull(
              quad.findIntersections(new Ray(new Point(2, 2, 1), new Vector(1, 0, 0))),
              "BVA04: Ray parallel but above plane must return null");

      // BVA05: Ray contained in the polygon plane — no intersection
      assertNull(
              quad.findIntersections(new Ray(new Point(2, 2, 0), new Vector(1, 0, 0))),
              "BVA05: Ray in the plane must return null");

      // BVA06: Ray orthogonal to plane, starting below it — hits plane (and interior)
      result = quad.findIntersections(new Ray(new Point(2, 2, -1), up));
      assertEquals(1, result.size(),
              "BVA06: Orthogonal ray from below must return 1 point");

      // BVA07: Ray orthogonal, starting exactly on the plane — t=0, discarded
      assertNull(
              quad.findIntersections(new Ray(new Point(2, 2, 0), up)),
              "BVA07: Orthogonal ray starting on the plane must return null (t=0)");

      // BVA08: Ray orthogonal, starting above the plane — no forward intersection
      assertNull(
              quad.findIntersections(new Ray(new Point(2, 2, 1), up)),
              "BVA08: Orthogonal ray from above must return null");

      // BVA09: Non-parallel non-orthogonal ray that starts on the polygon plane — t=0
      assertNull(
              quad.findIntersections(new Ray(new Point(2, 2, 0), new Vector(1, 1, 1))),
              "BVA09: Ray starting on plane (non-parallel/orthogonal) must return null");
   }
}

