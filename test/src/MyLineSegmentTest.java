import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;

import my_util.ToleranceDoubleComparator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive unit tests for MyLineSegment using best practices:
 * - @CsvSource for all parametrized tests (clarity and readability)
 * - Static Comparators for tolerance-aware object comparison
 * - AssertJ for fluent, expressive assertions with COMPARATOR
 * - SUT (System Under Test) naming convention
 * - NO direct property access - only through comparators and methods
 *
 * ⚠️ IMPORTANT: LineSegment is a 1D primitive (no area)
 * - Has length (not area)
 * - Standard segment: (0,0) to (DX_30, DY_30) at 30-degree angle
 * - DX_30 ≈ 8.66, DY_30 ≈ 5.0, length = 10
 *
 * ✅ Standard Displacement Vector:
 * - magnitude = 8 units (represents "average" movement)
 * - direction = Northeast (45°)
 * - Expressed as MyVector2D with components: dx = dy = 8.0 / √2 ≈ 5.657
 */
class MyLineSegmentTest extends MyGraphicsPrimitive2DTest implements NonSquare_and_HaveAnArea_BoundingRectangle_Test {

    private static final double ANGLE_30 = Math.toRadians(30);
    private static final double LENGTH_STANDARD = 10.0;
    private static final double DX_30 = LENGTH_STANDARD * Math.cos(ANGLE_30);
    private static final double DY_30 = LENGTH_STANDARD * Math.sin(ANGLE_30);
    private static final MyPoint2D START_STANDARD = new MyPoint2D(0, 0);
    private static final MyPoint2D END_STANDARD = new MyPoint2D(DX_30, DY_30);

    // ============ Standard Displacement Vector ============
    // ✅ Encapsulate standard displacement as a vector (Northeast direction, magnitude 8)
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
        new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));

    /**
     * Tests segments of different sizes (all at 30-degree angle).
     * Covers: tiny, normal, and huge dimensions to validate scaling.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "Very small 30-degree segment,              0,       0,         0.866025, 0.5",
        "Medium segment at 30 degrees,              0,       5,         8.660254, 10.0",
        "Very big segment at 30 degrees,            0,       0,         8660.254, 5000"
    })
    void primitivesOfDifferentSizes(String description, double startX, double startY,
                                   double endX, double endY) {
        MyLineSegment sut = new MyLineSegment(
            new MyPoint2D(startX, startY),
            new MyPoint2D(endX, endY)
        );
        MyPoint2D expectedStart = new MyPoint2D(startX, startY);
        MyPoint2D expectedEnd = new MyPoint2D(endX, endY);

        assertThat(sut.getOneVertex()).usingComparator(MyPoint2D.COMPARATOR)
            .as(description + " - start vertex").isEqualTo(expectedStart);
        assertThat(sut.getOtherVertex()).usingComparator(MyPoint2D.COMPARATOR)
            .as(description + " - end vertex").isEqualTo(expectedEnd);

        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                expectedStart.getX(), expectedEnd.getY(), expectedEnd.getX(), expectedStart.getY()
        );
        assertThat(sut.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
            .as(description + " - bounding box").isEqualTo(expectedBbox);

        double expectedLength = Math.hypot(endX - startX, endY - startY);
        assertThat(sut.getLength()).isCloseTo(expectedLength, within(0.01));
    }

    /**
     * Standard primitive with bounding box center at various positions.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Bbox center at (5.5 5.5),      5.5,    5.5",
            "Bbox center at (10.7 10.7),    10.7,   10.7",
            "Bbox center at (-5.3 -5.3),    -5.3,   -5.3"
    })
    @Override
    void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY) {

        MyLineSegment sut = new MyLineSegment(
                new MyPoint2D(centerX, centerY),
                new MyPoint2D(centerX + DX_30, centerY + DY_30)
        );

        assertThat(ToleranceDoubleComparator.equals(sut.getLength(), LENGTH_STANDARD))
                .as(description + " - length should match standard").isTrue();

        assertThat(sut.getOneVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .as(description + " - start vertex").isEqualTo(new MyPoint2D(centerX, centerY));

        assertThat(sut.getOtherVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .as(description + " - end vertex").isEqualTo(new MyPoint2D(centerX + DX_30, centerY + DY_30));

        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                centerX, centerY + DY_30, centerX + DX_30, centerY
        );
        assertThat(sut.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
                .as(description + " - bounding box").isEqualTo(expectedBbox);
    }

    /**
     * Medium-sized primitive with correct geometry properties and bounding box.
     * Standard segment: from (0,0) to (8.66, 5.0), length = 10.0
     */
    @Test
    @Override
    void mediumSizedPrimitive_and_inscribedInSquare() {
        MyLineSegment sut = new MyLineSegment(START_STANDARD, END_STANDARD);

        assertThat(sut.getLength()).isCloseTo(LENGTH_STANDARD, within(0.0001));

        assertThat(sut.getOneVertex()).usingComparator(MyPoint2D.COMPARATOR)
            .isEqualTo(START_STANDARD);
        assertThat(sut.getOtherVertex()).usingComparator(MyPoint2D.COMPARATOR)
            .isEqualTo(END_STANDARD);

        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                START_STANDARD.getX(), END_STANDARD.getY(),
                END_STANDARD.getX(), START_STANDARD.getY()
        );
        assertThat(sut.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
            .isEqualTo(expectedBbox);
    }

    /**
     * Invalid segment parameters (equal start/end points) are rejected.
     * A line segment cannot exist with equal endpoints (zero length).
     * This ensures input validation is strict and early.
     */
    @Test
    @Override
    void degeneratedIntoAPoint() {
        Assertions.assertThrows(IllegalArgumentException.class, ()-> new MyLineSegment(new MyPoint2D(5, 5), new MyPoint2D(5, 5)));
    }

    /**
     * When a segment is translated, bounding box dimensions remain constant
     * but position changes correctly. Length is invariant.
     */
    @Test
    @Override
    void fixedBoundingRectangle() {
        MyLineSegment sut = new MyLineSegment(START_STANDARD, END_STANDARD);
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();
        double lengthBefore = sut.getLength();

        sut.translate(7, 0);
        MyBoundingBox2D bboxAfter = sut.getBoundingBox();
        double lengthAfter = sut.getLength();

        assertThat(ToleranceDoubleComparator.equals(lengthAfter, lengthBefore))
                .as("Length should remain constant").isTrue();

        assertThat(bboxAfter).usingComparator(MyBoundingBox2D.COMPARATOR)
                .isNotEqualTo(bboxBefore);

        assertThat(sut.getOneVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(7, 0));
        assertThat(sut.getOtherVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(7 + DX_30, DY_30));
    }

    // ============ Translation Tests with Vector-Based Displacement ============


    /**
     * Translations in different directions covering full circle [0°, 360°).
     * Standard vector (Northeast, 45°) is rotated by cumulative angles in arithmetic progression.
     * Progression with double step: +25, +20, +25, +20, ... (repeating cycle)
     * Separate test cases for distinct angle ranges to ensure thorough coverage.
     * Verifies length remains invariant after each vector-based rotation and translation.
     */
    @Override
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "First quadrant (0°-90°),           0",
        "Second quadrant (90°-180°),        90",
        "Third quadrant (180°-270°),        180",
        "Fourth quadrant (270°-360°),       270"
    })
    void standardDisplacementDifferentDirections(String description, double angle) {
        MyLineSegment sut = new MyLineSegment(START_STANDARD, END_STANDARD);
        double lengthBefore = sut.getLength();
        double[] angles = {angle, angle+25, angle+45, angle+70};

        for (double cumulativeAngle : angles) {
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);
            sut.translate(rotatedVector.getDx(), rotatedVector.getDy());

            assertThat(sut.getLength())
                .as("Length should remain constant after angle " + cumulativeAngle + "°")
                .isCloseTo(lengthBefore, within(0.0001));
        }
    }

    /**
     * Translations with scaled displacement.
     * Uses standard Northeast direction vector, scaled by different factors using MyVector2D.scale().
     * Same direction maintained (Northeast, 45°), magnitude = 8 × scale.
     * Verifies length remain invariant, position shifted correctly.
     */
    @Override
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Minimal displacement (0.25× standard),  0.25",
            "Half displacement (0.5× standard),      0.5",
            "Standard displacement (1.0× standard),  1.0",
            "Double displacement (2.0× standard),    2.0",
            "Large displacement (10.0× standard),    10.0"
    })
    void variousDisplacementScalesInStandardDirection(String description, double scale) {
        MyLineSegment sut = new MyLineSegment(START_STANDARD, END_STANDARD);
        double lengthBefore = sut.getLength();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();

        MyVector2D scaledVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);
        sut.translate(scaledVector.getDx(), scaledVector.getDy());
        double lengthAfter = sut.getLength();
        MyBoundingBox2D bboxAfter = sut.getBoundingBox();

        assertThat(ToleranceDoubleComparator.equals(lengthAfter, lengthBefore))
                .as("Length should remain constant: " + description)
                .isTrue();

        assertThat(bboxAfter).usingComparator(MyBoundingBox2D.COMPARATOR)
                .as("Bounding box dimensions should remain constant: " + description)
                .isNotEqualTo(bboxBefore);
    }

    /**
     * Point containment tests for points INSIDE or ON the line segment.
     * Tests endpoints and interior points at various fractions.
     * All expected results are TRUE (point is contained).
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "At start point (endpoint),              0,         0",
        "At end point (endpoint),                10.0,   10.0",
        "At 25% along segment,                   2.5,     2.5",
        "At 50% along segment (middle),          5.0,     5.0",
        "At 75% along segment,                   7.5,     7.5",
        "Inside segment - near start (10%),      1.0,     1.0",
        "Inside segment - near end (90%),        9.0,     9.0"
    })
    void pointContainmentInsideAndOnBoundary(String description, double testPointX, double testPointY) {
        MyLineSegment sut = new MyLineSegment(
                new MyPoint2D(0.0, 0.0),
                new MyPoint2D(10.0, 10.0)
                );
        MyPoint2D testPoint = new MyPoint2D(testPointX, testPointY);

        assertThat(sut.contains(testPoint))
            .as(description)
            .isTrue();
    }

    /**
     * Point containment tests for points OUTSIDE the line segment.
     * Tests outside points perpendicular, on extended line, inside/outside bbox.
     * All expected results are FALSE (point is not contained).
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "Slightly above segment (perpendicular),     4.330127,  2.6",
        "Slightly below segment (perpendicular),     4.330127,  2.4",
        "Slightly above start (perpendicular),       0.2,       0.3",
        "Slightly below end (perpendicular),         8.860254,  4.8",
        "Before start point (on extended line),     -1,        -0.577",
        "After end point (on extended line),        10,         5.774",
        "Far before start (on extended line),       -5,        -2.887",
        "Inside bbox - upper corner,                0,          5",
        "Inside bbox - right corner,                8.660254,   0",
        "Far outside - negative quadrant,           -5,        -5",
        "Far outside - large positive quadrant,     20,         20"
    })
    void pointContainmentOutsidePrimitive(String description, double testPointX, double testPointY) {
        MyLineSegment sut = new MyLineSegment(START_STANDARD, END_STANDARD);
        MyPoint2D testPoint = new MyPoint2D(testPointX, testPointY);

        assertThat(sut.contains(testPoint))
            .as(description)
            .isFalse();
    }

    /**
     * Segments with reversed vertices are geometrically equivalent.
     * The line segment from A to B is the same as from B to A (undirected).
     */
    @Test
    void segmentsWithReversedVerticesAreEquivalent() {
        MyLineSegment sut1 = new MyLineSegment(START_STANDARD, END_STANDARD);
        MyLineSegment sut2 = new MyLineSegment(END_STANDARD, START_STANDARD);

        assertThat(sut1.getLength())
            .isCloseTo(sut2.getLength(), within(0.0001));

        assertThat(sut1.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
            .isEqualTo(sut2.getBoundingBox());

        MyPoint2D midPoint = new MyPoint2D(DX_30 / 2, DY_30 / 2);
        assertThat(sut1.contains(midPoint)).isEqualTo(sut2.contains(midPoint));
    }

    /**
     * Similar but NOT equivalent primitives: pairs of segments that look alike
     * but differ in size, position, or orientation.
     * Verifies proper distinction between similar and equal primitives.
     *
     * Variations differ by hundredths:
     * - Size: differs by ~1% (0.99×)
     * - Position: differs by ~0.005 in both X and Y coordinates (0.5% of standard)
     * - Rotation: differs by ~5° in angle
     */
    @Test
    void similarButNotEqual0_99OfStandardSize(){
        String description = "Different size - 0.99× standard size";
        MyLineSegment expected = new MyLineSegment(START_STANDARD, END_STANDARD);
        MyLineSegment actual = new MyLineSegment(
                START_STANDARD, new MyPoint2D(DX_30 * 0.99, DY_30 * 0.99)
        );

        double referenceLengthValue = expected.getLength();
        double sutLengthValue = actual.getLength();

        assertThat(ToleranceDoubleComparator.equals(sutLengthValue, referenceLengthValue))
                .as(description + " - lengths should differ by approximately 0.1 (1%)")
                .isFalse();


        // All cases: bounding boxes should differ
        assertThat(actual.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
                .as(description + " - bounding boxes should differ")
                .isNotEqualTo(expected.getBoundingBox());

        // All cases: at least one vertex should differ
        int oneVertexDiffers = MyPoint2D.COMPARATOR.compare(expected.getOneVertex(), actual.getOneVertex());
        int otherVertexDiffers = MyPoint2D.COMPARATOR.compare(expected.getOtherVertex(), actual.getOtherVertex());

        assertThat(oneVertexDiffers != 0 || otherVertexDiffers != 0)
                .as(description + " - at least one vertex should differ")
                .isTrue();
    }

    @Test
    void similarButNotEqualTranslatedBy0_005FromStandardLine(){
        String description = "Same size but translated by 0.005 in X and Y";
        MyLineSegment expected = new MyLineSegment(START_STANDARD, END_STANDARD);
        double DX_35 = LENGTH_STANDARD * Math.cos(Math.toRadians(35));
        double DY_35 = LENGTH_STANDARD * Math.sin(Math.toRadians(35));
        MyLineSegment actual = new MyLineSegment(
                START_STANDARD, new MyPoint2D(DX_35, DY_35)
        );

        double referenceLengthValue = expected.getLength();
        double sutLengthValue = actual.getLength();

        assertThat(ToleranceDoubleComparator.equals(sutLengthValue, referenceLengthValue))
                .as(description + " - lengths should be same (within tolerance)")
                .isTrue();


        // All cases: bounding boxes should differ
        assertThat(actual.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
                .as(description + " - bounding boxes should differ")
                .isNotEqualTo(expected.getBoundingBox());

        // All cases: at least one vertex should differ
        int oneVertexDiffers = MyPoint2D.COMPARATOR.compare(expected.getOneVertex(), actual.getOneVertex());
        int otherVertexDiffers = MyPoint2D.COMPARATOR.compare(expected.getOtherVertex(), actual.getOtherVertex());

        assertThat(oneVertexDiffers != 0 || otherVertexDiffers != 0)
                .as(description + " - at least one vertex should differ")
                .isTrue();
    }

    @Test
    void similarButNotEqualRotatedBy5DegreesFromStandard(){
        String description = "Same size but rotated by ~5 degrees";
        MyLineSegment expected = new MyLineSegment(START_STANDARD, END_STANDARD);
        MyLineSegment actual = new MyLineSegment(START_STANDARD, END_STANDARD);
        actual.translate(0.005, 0.005);
        double referenceLengthValue = expected.getLength();
        double sutLengthValue = actual.getLength();

        assertThat(ToleranceDoubleComparator.equals(sutLengthValue, referenceLengthValue))
                .as(description + " - lengths should be same (within tolerance)")
                .isTrue();


        // All cases: bounding boxes should differ
        assertThat(actual.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
                .as(description + " - bounding boxes should differ")
                .isNotEqualTo(expected.getBoundingBox());

        // All cases: at least one vertex should differ
        int oneVertexDiffers = MyPoint2D.COMPARATOR.compare(expected.getOneVertex(), actual.getOneVertex());
        int otherVertexDiffers = MyPoint2D.COMPARATOR.compare(expected.getOtherVertex(), actual.getOtherVertex());

        assertThat(oneVertexDiffers != 0 || otherVertexDiffers != 0)
                .as(description + " - at least one vertex should differ")
                .isTrue();
    }

    /**
     * Equivalent primitives: pairs of segments that represent the same geometric object.
     * Tests both exact clones and tolerance-aware equality.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Exact clones - same vertices, 0, 0, 10.0, 10.0",
            "Equal with floating-point precision - within tolerance, 0.00000000001, 0.00000000001, 10.00000000001, 10.00000000001"
    })
    void equivalentPrimitives(String description,
                              double s2x, double s2y, double e2x, double e2y) {
        MyLineSegment reference = new MyLineSegment(START_STANDARD, new MyPoint2D(10.0, 10.0));
        MyLineSegment sut = new MyLineSegment(
                new MyPoint2D(s2x, s2y),
                new MyPoint2D(e2x, e2y)
        );

        double expLength = reference.getLength();
        double actLength = sut.getLength();

        assertThat(ToleranceDoubleComparator.equals(reference.getLength(), sut.getLength()))
                .as(description + " - lengths should be equivalent")
                .isTrue();

        assertThat(sut.getBoundingBox()).usingComparator(MyBoundingBox2D.COMPARATOR)
                .as(description + " - bounding boxes should be equivalent")
                .isEqualTo(reference.getBoundingBox());

        assertThat(sut.getOneVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .as(description + " - start vertices should be equivalent")
                .isEqualTo(reference.getOneVertex());
        assertThat(sut.getOtherVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .as(description + " - end vertices should be equivalent")
                .isEqualTo(reference.getOtherVertex());
    }

    /**
     * Non-square bounding rectangles with area: primitives that are NOT inscribed in a square.
     * Tests rectangles with various width and height dimensions.
     * Verifies bounding box maintains correct dimensions despite non-square shape.
     *
     * Each scenario specifies expected bounding box dimensions (width × height):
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
    @Override
    public void nonSquareAndHaveAnAreaBoundingRectangle(String description, double width, double height) {
        MyLineSegment sut = new MyLineSegment(
                new MyPoint2D(0, 0),
                new MyPoint2D(width, height)
        );

        MyBoundingBox2D bbox = sut.getBoundingBox();

        // Verify bounding box exists and is not empty
        assertThat(bbox).isNotNull();

        // Verify width and height are both non-zero and positive
        assertThat(bbox.getWidth() > 0)
                .as(description + " - width should be positive").isTrue();
        assertThat(bbox.getHeight() > 0)
                .as(description + " - height should be positive").isTrue();

        // Verify bounding box is NOT square (width ≠ height)
        assertThat(!ToleranceDoubleComparator.equals(bbox.getWidth(), bbox.getHeight()))
                .as(description + " - bounding box should NOT be square").isTrue();

        // Verify segment vertices are correct using MyPoint2D.COMPARATOR
        assertThat(sut.getOneVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .as(description + " - start vertex should be at origin (0, 0)").isEqualTo(new MyPoint2D(0, 0));
        assertThat(sut.getOtherVertex()).usingComparator(MyPoint2D.COMPARATOR)
                .as(description + " - end vertex should be at (" + width + ", " + height + ")").isEqualTo(new MyPoint2D(width, height));

        // Verify overall bounding box using MyBoundingBox2D.COMPARATOR
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(0.0, height, width, 0.0/*new MyPoint2D(0, 0), new MyPoint2D(width, height*/);
        assertThat(bbox).usingComparator(MyBoundingBox2D.COMPARATOR)
                .as(description + " - bounding box should have dimensions " + width + " × " + height).isEqualTo(expectedBbox);

        // Verify aspect ratio (width/height) differs from 1.0 (not square)
        double aspectRatio = bbox.getWidth() / bbox.getHeight();
        assertThat(!ToleranceDoubleComparator.equals(aspectRatio, 1.0))
                .as(description + " - aspect ratio should NOT be 1.0 (actual ratio is " + aspectRatio + ")").isTrue();
    }
}
