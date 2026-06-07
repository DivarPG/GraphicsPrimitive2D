import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public interface NonSquare_and_HaveAnArea_BoundingRectangle_Test {

    /**
     * Non-square bounding rectangles with area: primitives that are NOT inscribed in a square.
     * Tests rectangles with various width and height dimensions.
     * Verifies bounding box maintains correct dimensions despite non-square shape.
     *
     * Dimensions (width × height):
     * - 5.0 × 10.0: height > width (vertically extended)
     * - 10.0 × 5.0: width > height (horizontally extended)
     * - 5.0 × 557.0: height >> width (very vertically extended, extreme aspect ratio)
     * - 557.0 × 5.0: width >> height (very horizontally extended, extreme aspect ratio)
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Vertically extended rectangle (5.0 × 10.0),           5.0,    10.0",
            "Horizontally extended rectangle (10.0 × 5.0),         10.0,   5.0",
            "Very vertically extended rectangle (5.0 × 557.0),     5.0,    557.0",
            "Very horizontally extended rectangle (557.0 × 5.0),   557.0,  5.0"
    })
    void nonSquareAndHaveAnAreaBoundingRectangle(String description, double width, double height);
}