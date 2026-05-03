package renderer;

import org.junit.jupiter.api.Test;

import primitives.Color;

/**
 * Tests for the {@link ImageWriter} class.
 * <p>
 * The goal of this test is to learn how to use {@link ImageWriter}:
 * how to create it, how to paint pixels, and how to save the image file.
 * The result is checked visually — open the generated PNG and confirm
 * that the grid looks correct.
 * </p>
 */
@SuppressWarnings("java:S109")
class ImageWriterTests {
    /** Default constructor to satisfy JavaDoc generator */
    ImageWriterTests() { /* to satisfy JavaDoc generator */ }

    /** Width of the image in pixels. */
    private static final int   IMAGE_WIDTH   = 800;
    /** Height of the image in pixels. */
    private static final int   IMAGE_HEIGHT  = 500;
    /** Side length of each square in the grid, in pixels. */
    private static final int   SQUARE_SIZE   = 50;
    /** Colour used to fill the inside of each square. */
    private static final Color SQUARE_COLOR  = new Color(255, 255, 0);   // yellow
    /** Colour used to draw the grid lines. */
    private static final Color GRID_COLOR    = new Color(255, 0, 0);     // red

    /**
     * Generates an 800×500 image that shows a 16×10 grid of squares.
     * <p>
     * Each square is 50×50 pixels. Grid-line pixels get one colour;
     * interior pixels get another. The result is saved to the images folder
     * and must be verified by opening the file.
     * </p>
     */
    @Test
    void testImageWriter() {
        ImageWriter writer = new ImageWriter(IMAGE_WIDTH, IMAGE_HEIGHT);

        for (int i = 0; i < IMAGE_HEIGHT; i++)
            for (int j = 0; j < IMAGE_WIDTH; j++)
                writer.writePixel(j, i,
                        (i % SQUARE_SIZE == 0 || j % SQUARE_SIZE == 0)
                                ? GRID_COLOR
                                : SQUARE_COLOR);

        writer.writeToImage("image writer test");
    }
}
