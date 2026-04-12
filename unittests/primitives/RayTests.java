package primitives;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for class {@link Ray}.
 * The tests verify:
 * <ul>
 * <li>{@link Ray#Ray(Point, Vector)} constructor normalization</li>
 * <li>{@link Ray#getPoint(double)}</li>
 * </ul>
 * Tests follow the methodology of
 * Equivalence Partitions (EP) and Boundary Values (BVA).
 */
class RayTests {
   /** Default constructor to satisfy JavaDoc generator */
   RayTests() { /* to satisfy JavaDoc generator */ }

   /** Delta value for accuracy when comparing double values. */
   private static final double DELTA     = 1e-6;

   /** Origin point used in ray construction. */
   private static final Point  ORIGIN    = new Point(1, 0, 0);

   /** Error message for wrong ray direction storage. */
   private static final String ERROR_RAY = "ERROR: Ray constructor stored wrong direction";

   /**
    * Test method for {@link Ray#Ray(Point, Vector)}.
    * Verifies that the stored direction is always a unit vector,
    * regardless of the magnitude of the supplied direction vector.
    */
   @Test
   void testRay() {
      // ============ Equivalence Partitions Tests ==============

      // TC01: Direction vector is not already normalized — must be stored as unit vector
      Ray ray = new Ray(ORIGIN, new Vector(0, 3, 4));
      assertEquals(1d, ray.direction().length(), DELTA,
                   ERROR_RAY + ": direction must have unit length");

      // =============== Boundary Values Tests ==================

      // TC11: Direction vector is already a unit vector — must remain a unit vector
      Ray rayUnit = new Ray(ORIGIN, new Vector(0, 1, 0));
      assertEquals(1d, rayUnit.direction().length(), DELTA,
                   ERROR_RAY + ": unit direction must have length 1");
   }

   /**
    * Test method for {@link Ray#getPoint(double)}.
    * Verifies that the correct point along the ray is returned for various t values.
    */
   @Test
   void testGetPoint() {
      Ray ray = new Ray(new Point(1, 0, 0), new Vector(0, 0, 1));

      // ============ Equivalence Partitions Tests ==============

      // TC01: Positive t — point in front of the ray origin
      assertEquals(new Point(1, 0, 3), ray.getPoint(3),
                   "getPoint() wrong result for positive t");

      // TC02: Negative t — point behind the ray origin
      assertEquals(new Point(1, 0, -2), ray.getPoint(-2),
                   "getPoint() wrong result for negative t");

      // =============== Boundary Values Tests ==================

      // TC11: t = 0 — must return the ray origin itself (zero vector guard)
      assertEquals(new Point(1, 0, 0), ray.getPoint(0),
                   "getPoint() must return ray origin when t = 0");
   }
}
