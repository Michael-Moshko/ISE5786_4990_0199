package primitives;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for class {@link Point}.
 * The tests verify:
 * <ul>
 * <li>{@link Point#add(Vector)}</li>
 * <li>{@link Point#subtract(Point)}</li>
 * <li>{@link Point#distanceSquared(Point)}</li>
 * <li>{@link Point#distance(Point)}</li>
 * </ul>
 * Tests follow the methodology of
 * Equivalence Partitions (EP) and Boundary Values (BVA).
 */
class PointTests {
   /** Default constructor to satisfy JavaDoc generator */
   PointTests() { /* to satisfy JavaDoc generator */ }

   /** Delta value for accuracy when comparing double values. */
   private static final double DELTA         = 1e-6;

   /** A base point used across several tests. */
   private static final Point  P_1_2_3       = new Point(1, 2, 3);
   /** A second point used across several tests. */
   private static final Point  P_4_6_5       = new Point(4, 6, 5);
   /** The origin point. */
   private static final Point  P_ORIGIN      = new Point(0, 0, 0);
   /** Point at (3,4,0) — distance 5 from origin (Pythagorean triple). */
   private static final Point  P_3_4         = new Point(3, 4, 0);
   /** A displacement vector. */
   private static final Vector V_1_1_1       = new Vector(1, 1, 1);

   /** Error message for wrong add result. */
   private static final String ERROR_ADD     = "ERROR: Point.add() returned wrong result";
   /** Error message for wrong subtract result. */
   private static final String ERROR_SUBTRACT = "ERROR: Point.subtract() returned wrong result";
   /** Error message for wrong distanceSquared result. */
   private static final String ERROR_DIST_SQ = "ERROR: Point.distanceSquared() returned wrong result";
   /** Error message for wrong distance result. */
   private static final String ERROR_DIST    = "ERROR: Point.distance() returned wrong result";

   /**
    * Test method for {@link Point#add(Vector)}.
    * Verifies that adding a vector to a point yields the correct translated point.
    */
   @Test
   void testAdd() {
      // ============ Equivalence Partitions Tests ==============

      // TC01: Adding a vector to a point yields the expected translated point
      assertEquals(new Point(2, 3, 4), P_1_2_3.add(V_1_1_1), ERROR_ADD);
   }

   /**
    * Test method for {@link Point#subtract(Point)}.
    * Verifies correct vector result and that subtracting a point from itself throws.
    */
   @Test
   void testSubtract() {
      // ============ Equivalence Partitions Tests ==============

      // TC01: Subtracting two distinct points yields the expected vector
      assertEquals(new Vector(3, 4, 2), P_4_6_5.subtract(P_1_2_3), ERROR_SUBTRACT);

      // =============== Boundary Values Tests ==================

      // TC11: Subtracting a point from itself must throw (zero vector)
      assertThrows(IllegalArgumentException.class,
                   () -> P_1_2_3.subtract(P_1_2_3),
                   ERROR_SUBTRACT + ": identical points must throw");
   }

   /**
    * Test method for {@link Point#distanceSquared(Point)}.
    * Verifies the squared distance between two points and the self-distance edge case.
    */
   @Test
   void testDistanceSquared() {
      // ============ Equivalence Partitions Tests ==============

      // TC01: Squared distance between two distinct points (3-4-5 Pythagorean triple)
      assertEquals(25d, P_ORIGIN.distanceSquared(P_3_4), DELTA, ERROR_DIST_SQ);

      // =============== Boundary Values Tests ==================

      // TC11: Squared distance from a point to itself is zero
      assertEquals(0d, P_1_2_3.distanceSquared(P_1_2_3), DELTA,
                   ERROR_DIST_SQ + ": distance to self must be 0");
   }

   /**
    * Test method for {@link Point#distance(Point)}.
    * Verifies the Euclidean distance between two points and the self-distance edge case.
    */
   @Test
   void testDistance() {
      // ============ Equivalence Partitions Tests ==============

      // TC01: Distance between two distinct points (3-4-5 triple)
      assertEquals(5d, P_ORIGIN.distance(P_3_4), DELTA, ERROR_DIST);

      // =============== Boundary Values Tests ==================

      // TC11: Distance from a point to itself is zero
      assertEquals(0d, P_1_2_3.distance(P_1_2_3), DELTA,
                   ERROR_DIST + ": distance to self must be 0");
   }
}
