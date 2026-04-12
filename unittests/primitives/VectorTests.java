package primitives;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for class {@link Vector}.
 * The tests verify:
 * <ul>
 * <li>{@link Vector#Vector(double, double, double)} constructor</li>
 * <li>{@link Vector#Vector(Double3)} constructor</li>
 * <li>{@link Vector#add(Vector)}</li>
 * <li>{@link Vector#subtract(Point)}</li>
 * <li>{@link Vector#scale(double)}</li>
 * <li>{@link Vector#dotProduct(Vector)}</li>
 * <li>{@link Vector#crossProduct(Vector)}</li>
 * <li>{@link Vector#lengthSquared()}</li>
 * <li>{@link Vector#length()}</li>
 * <li>{@link Vector#normalize()}</li>
 * </ul>
 * Tests follow the methodology of
 * Equivalence Partitions (EP) and Boundary Values (BVA).
 */
class VectorTests {
    /**
     * Default constructor to satisfy JavaDoc generator
     */
    VectorTests() { /* to satisfy JavaDoc generator */ }

    /**
     * Delta value for accuracy when comparing double values.
     */
    private static final double DELTA = 1e-6;

    /**
     * Vector (1,2,3) used in many tests.
     */
    private static final Vector V_1_2_3 = new Vector(1, 2, 3);
    /**
     * Vector (2,3,4) used in dotProduct test.
     */
    private static final Vector V_2_3_4 = new Vector(2, 3, 4);
    /**
     * Vector (0,3,4) — length 5 (Pythagorean triple).
     */
    private static final Vector V_0_3_4 = new Vector(0, 3, 4);
    /**
     * Vector (0,-3,-4) — opposite of V_0_3_4.
     */
    private static final Vector V_0_N3_N4 = new Vector(0, -3, -4);
    /**
     * Unit vector along X axis.
     */
    private static final Vector V_X = new Vector(1, 0, 0);
    /**
     * Unit vector along Y axis.
     */
    private static final Vector V_Y = new Vector(0, 1, 0);
    /**
     * Unit vector along Z axis.
     */
    private static final Vector V_Z = new Vector(0, 0, 1);

    /**
     * Error message for wrong Vector construction.
     */
    private static final String ERROR_CTOR = "ERROR: Vector constructor wrong";
    /**
     * Error message for wrong add result.
     */
    private static final String ERROR_ADD = "ERROR: Vector.add() wrong result";
    /**
     * Error message for wrong subtract result.
     */
    private static final String ERROR_SUB = "ERROR: Vector.subtract() wrong result";
    /**
     * Error message for wrong scale result.
     */
    private static final String ERROR_SCALE = "ERROR: Vector.scale() wrong result";
    /**
     * Error message for wrong dotProduct result.
     */
    private static final String ERROR_DOT = "ERROR: Vector.dotProduct() wrong result";
    /**
     * Error message for wrong crossProduct result.
     */
    private static final String ERROR_CROSS = "ERROR: Vector.crossProduct() wrong result";
    /**
     * Error message for wrong lengthSquared result.
     */
    private static final String ERROR_LEN_SQ = "ERROR: Vector.lengthSquared() wrong result";
    /**
     * Error message for wrong length result.
     */
    private static final String ERROR_LEN = "ERROR: Vector.length() wrong result";
    /**
     * Error message for wrong normalize result.
     */
    private static final String ERROR_NORM = "ERROR: Vector.normalize() wrong result";

    /**
     * Test method for {@link Vector#Vector(double, double, double)}.
     * Verifies that a non-zero vector constructs successfully and a zero vector throws.
     */
    @Test
    void testVector() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Non-zero coordinates create a valid vector without throwing
        assertDoesNotThrow(() -> new Vector(1, 2, 3), ERROR_CTOR);

        // =============== Boundary Values Tests ==================

        // TC11: All-zero coordinates must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Vector(0, 0, 0),
                ERROR_CTOR + ": zero vector must throw");
    }

    /**
     * Test method for {@link Vector#Vector(Double3)}.
     * Verifies that a non-zero Double3 constructs successfully and Double3.ZERO throws.
     */
    @Test
    void testVectorDouble3() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Non-zero Double3 creates a valid vector without throwing
        assertDoesNotThrow(() -> new Vector(new Double3(1, 2, 3)), ERROR_CTOR);

        // =============== Boundary Values Tests ==================

        // TC11: Double3.ZERO must throw
        assertThrows(IllegalArgumentException.class,
                () -> new Vector(Double3.ZERO),
                ERROR_CTOR + ": zero Double3 must throw");
    }

    /**
     * Test method for {@link Vector#add(Vector)}.
     * Verifies correct vector addition and that adding opposite vectors throws.
     */
    @Test
    void testAdd() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Sum of two non-opposite vectors yields the expected vector
        assertEquals(new Vector(1, 5, 7), V_1_2_3.add(V_0_3_4), ERROR_ADD);

        // =============== Boundary Values Tests ==================

        // TC11: Adding a vector to its opposite must throw (zero result)
        assertThrows(IllegalArgumentException.class,
                () -> V_0_3_4.add(V_0_N3_N4),
                ERROR_ADD + ": opposite vectors must throw");
    }

    /**
     * Test method for {@link Vector#subtract(Point)}.
     * Verifies correct vector subtraction and that subtracting a vector from itself throws.
     */
    @Test
    void testSubtract() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Subtracting two different vectors yields the expected vector
        assertEquals(new Vector(1, -1, -1), V_1_2_3.subtract(V_0_3_4), ERROR_SUB);

        // =============== Boundary Values Tests ==================

        // TC11: Subtracting a vector from itself must throw (zero result)
        assertThrows(IllegalArgumentException.class,
                () -> V_1_2_3.subtract(V_1_2_3),
                ERROR_SUB + ": self-subtract must throw");
    }

    /**
     * Test method for {@link Vector#scale(double)}.
     * Verifies correct scalar multiplication and that scaling by zero throws.
     */
    @Test
    void testScale() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Scaling by a non-zero scalar yields the expected vector
        assertEquals(new Vector(0, 6, 8), V_0_3_4.scale(2), ERROR_SCALE);
        assertEquals(new Vector(0, -6, -8), V_0_3_4.scale(-2), ERROR_SCALE);

        // =============== Boundary Values Tests ==================

        // TC11: Scaling by zero must throw (zero vector)
        assertThrows(IllegalArgumentException.class,
                () -> V_1_2_3.scale(0),
                ERROR_SCALE + ": scale by zero must throw");
    }

    /**
     * Test method for {@link Vector#dotProduct(Vector)}.
     * Verifies the dot product of general and orthogonal vectors.
     */
    @Test
    void testDotProduct() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Dot product of two non-orthogonal vectors: (1,2,3)·(2,3,4) = 2+6+12 = 20
        assertEquals(20d, V_1_2_3.dotProduct(V_2_3_4), DELTA, ERROR_DOT);

        // =============== Boundary Values Tests ==================

        // TC11: Dot product of orthogonal vectors is zero
        assertEquals(0d, V_X.dotProduct(V_Y), DELTA,
                ERROR_DOT + ": orthogonal vectors must give 0");
    }

    /**
     * Test method for {@link Vector#crossProduct(Vector)}.
     * Verifies that the result is orthogonal to both operands and that parallel vectors throw.
     */
    @Test
    void testCrossProduct() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Cross product of two non-parallel vectors yields a vector perpendicular to both
        Vector cross = V_X.crossProduct(V_Y);
        assertEquals(V_Z, cross, ERROR_CROSS);
        assertEquals(0d, cross.dotProduct(V_X), DELTA,
                ERROR_CROSS + ": must be orthogonal to first operand");
        assertEquals(0d, cross.dotProduct(V_Y), DELTA,
                ERROR_CROSS + ": must be orthogonal to second operand");

        // =============== Boundary Values Tests ==================

        // TC11: Cross product of parallel vectors must throw (zero result)
        assertThrows(IllegalArgumentException.class,
                () -> V_0_3_4.crossProduct(V_0_N3_N4),
                ERROR_CROSS + ": parallel vectors must throw");
    }

    /**
     * Test method for {@link Vector#lengthSquared()}.
     * Verifies the squared length of a known vector.
     */
    @Test
    void testLengthSquared() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Squared length of a known vector (Pythagorean triple 3-4-5)
        assertEquals(25d, V_0_3_4.lengthSquared(), DELTA, ERROR_LEN_SQ);
    }

    /**
     * Test method for {@link Vector#length()}.
     * Verifies the Euclidean length of a known vector.
     */
    @Test
    void testLength() {
        // ============ Equivalence Partitions Tests ==============

        // TC01: Length of a known vector (Pythagorean triple 3-4-5)
        assertEquals(5d, V_0_3_4.length(), DELTA, ERROR_LEN);
    }

    /**
     * Test method for {@link Vector#normalize()}.
     * Verifies that the result is a unit vector parallel to and in the same direction as the original.
     */
    @Test
    void testNormalize() {
        Vector normalized = V_0_3_4.normalize();

        // ============ Equivalence Partitions Tests ==============

        // TC01: Normalized vector has unit length
        assertEquals(1d, normalized.length(), DELTA,
                ERROR_NORM + ": must have unit length");

        // TC02: Normalized vector is parallel to original (cross product is zero → throws)
        assertThrows(IllegalArgumentException.class,
                () -> V_0_3_4.crossProduct(normalized),
                ERROR_NORM + ": must be parallel to original");

        // TC03: Normalized vector points in the same direction (positive dot product)
        assertTrue(V_0_3_4.dotProduct(normalized) > 0,
                ERROR_NORM + ": must point in same direction");
    }
}
