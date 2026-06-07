import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyDimension2D;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive unit tests for MyCircle using best practices:
 * - @CsvSource for all parametrized tests (clarity and readability)
 * - AssertJ for fluent, expressive assertions with COMPARATOR
 * - SUT (System Under Test) naming convention
 * - NO direct property access - only through comparators and methods
 *
 * Standard circle (used in most tests):
 * - center at (0, 0), radius = 5
 * - area = 25π ≈ 78.54
 * - bounding box: [-5, 5] × [-5, 5] (width = height = 10)
 *
 * ✅ Standard Displacement Vector:
 * - magnitude = 8 units (represents "average" movement)
 * - direction = Northeast (45°)
 * - Expressed as MyVector2D with components: dx = dy = 8.0 / √2 ≈ 5.657
 */
class MyCircleTest extends MyAreaPrimitive2DTest {

    private static final double RADIUS_STANDARD = 5.0;
    private static final MyPoint2D CENTER_STANDARD = new MyPoint2D(0, 0);
    private static final double AREA_STANDARD = Math.PI * RADIUS_STANDARD * RADIUS_STANDARD;

    // ============ Standard Displacement Vector ============
    // ✅ Encapsulate standard displacement as a vector (Northeast direction, magnitude 8)
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    // Direction: Northeast (45°) => dx = dy = magnitude / √2
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR = 
        new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));


    /**
     * Tests primitives of different sizes.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "Very small primitive,              0.0,    0.0,    0.001",
        "Medium primitive at origin,        0.0,    0.0,    5.0",
        "Very big primitive,                0.0,    0.0,    10000.0"
    })
    void primitivesOfDifferentSizes(String description, double centerX, double centerY, double radius) {
        // Setup
        MyCircle sut = new MyCircle(new MyPoint2D(centerX, centerY), radius);
        MyPoint2D expectedCenter = new MyPoint2D(centerX, centerY);

        // Verify center is set correctly (using MyPoint2D.COMPARATOR)
        assertThat(sut.getCenter())
            .as(description)
            .usingComparator(MyPoint2D.COMPARATOR)
            .isEqualTo(expectedCenter);

        // Verify radius (use ToleranceDoubleComparator via isCloseTo for single doubles)
        assertThat(sut.getRadius()).as(description).isCloseTo(radius, within(0.0001));

        // Verify area = π * r²
        double expectedArea = Math.PI * radius * radius;
        assertThat(sut.getArea()).isCloseTo(expectedArea, within(0.01));

        // Verify bounding box (using MyBoundingBox2D.COMPARATOR)
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
            new MyPoint2D(centerX - radius, centerY + radius),
            new MyPoint2D(centerX + radius, centerY - radius)
        );
        assertThat(sut.getBoundingBox())
            .as(description)
            .usingComparator(MyBoundingBox2D.COMPARATOR)
            .isEqualTo(expectedBbox);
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
    void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY) {
        // Setup
        MyCircle sut = new MyCircle(new MyPoint2D(centerX, centerY), RADIUS_STANDARD);

        // Verify radius is invariant
        assertThat(sut.getRadius()).isCloseTo(RADIUS_STANDARD, within(0.0001));

        // Verify center (using MyPoint2D.COMPARATOR)
        assertThat(sut.getCenter())
            .usingComparator(MyPoint2D.COMPARATOR)
            .isEqualTo(new MyPoint2D(centerX, centerY));

        // Verify area is invariant
        assertThat(sut.getArea()).isCloseTo(AREA_STANDARD, within(0.0001));
    }

    @Override
    @Test
    void mediumSizedPrimitive_and_inscribedInSquare() {
        // Setup
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);

        // Verify radius
        assertThat(sut.getRadius()).isCloseTo(RADIUS_STANDARD, within(0.0001));

        // Verify area = π * r²
        assertThat(sut.getArea()).isCloseTo(AREA_STANDARD, within(0.0001));

        // Verify bounding box (using MyBoundingBox2D.COMPARATOR)
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
            new MyPoint2D(-RADIUS_STANDARD, RADIUS_STANDARD),
            new MyPoint2D(RADIUS_STANDARD, -RADIUS_STANDARD)
        );
        assertThat(sut.getBoundingBox())
            .usingComparator(MyBoundingBox2D.COMPARATOR)
            .isEqualTo(expectedBbox);
    }


    @Override
    @Test
    void degeneratedIntoAPoint() {
        // Verify zero radius throws exception
        assertThatThrownBy(() -> new MyCircle(CENTER_STANDARD, 0))
            .isInstanceOf(IllegalArgumentException.class);

        // Verify negative radius throws exception
        assertThatThrownBy(() -> new MyCircle(CENTER_STANDARD, -1))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Override
    @Test
    void fixedBoundingRectangle() {
        // Setup
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();

        // Apply translation using standard displacement vector
        sut.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());
        MyBoundingBox2D bboxAfter = sut.getBoundingBox();

        // Verify dimensions remain constant (using MyDimension2D.COMPARATOR)
        assertThat(bboxAfter.getSize())
            .usingComparator(MyDimension2D.COMPARATOR)
            .isEqualTo(bboxBefore.getSize());

        // Verify position shifted correctly by standard displacement vector
        assertThat(bboxAfter.getLeft())
            .isCloseTo(bboxBefore.getLeft() + DISPLACEMENT_STANDARD_VECTOR.getDx(), within(0.0001));
        assertThat(bboxAfter.getRight())
            .isCloseTo(bboxBefore.getRight() + DISPLACEMENT_STANDARD_VECTOR.getDx(), within(0.0001));
    }



    // ============ Translation Tests with Vector-Based Displacement ============

    /**
     * Translations in different directions covering full circle [0°, 360°).
     * Standard vector (Northeast, 45°) is rotated by cumulative angles in arithmetic progression.
     * Progression with double step: +25, +20, +25, +20, ... (repeating cycle)
     * Separate test cases for distinct angle ranges to ensure thorough coverage.
     * Verifies radius and area remain invariant after each vector-based rotation and translation.
     */
    //@Override
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "First quadrant (0°-90°),           0",
            "Second quadrant (90°-180°),        90",
            "Third quadrant (180°-270°),        180",
            "Fourth quadrant (270°-360°),       270"
    })
    void standardDisplacementDifferentDirections(String description, double angle)  {
        // Setup
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
        double radiusBefore = sut.getRadius();
        double areaBefore = sut.getArea();
        double[] angles = {angle, angle+25, angle+45, angle+70, angle+90};

        // Apply rotations and translations in sequence
        for (double cumulativeAngle : angles) {
            // ✅ Rotate the displacement vector to cumulativeAngle using MyVector2D.rotateCounterClockwise()
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            // Apply translation using rotated vector
            sut.translate(rotatedVector.getDx(), rotatedVector.getDy());

            // After each translation, verify radius and area remain invariant
            assertThat(sut.getRadius())
                    .as("Radius should remain constant after angle " + cumulativeAngle + "°")
                    .isCloseTo(radiusBefore, within(0.0001));

            assertThat(sut.getArea())
                    .as("Area should remain constant after angle " + cumulativeAngle + "°")
                    .isCloseTo(areaBefore, within(0.0001));
        }
    }

    /**
     * Translations with scaled displacement.
     * Uses standard Northeast direction vector, scaled by different factors using MyVector2D.scale().
     * Same direction maintained (Northeast, 45°), magnitude = 8 × scale.
     * Verifies radius and area remain invariant, position shifted correctly.
     */
    @Override
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "Zero displacement (0× standard),        0",
        "Minimal displacement (0.25× standard),  0.25",
        "Half displacement (0.5× standard),      0.5",
        "Standard displacement (1.0× standard),  1.0",
        "Double displacement (2.0× standard),    2.0",
        "Large displacement (10.0× standard),    10.0"
    })
    void variousDisplacementScalesInStandardDirection(String description, double scale) {
        // Setup
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
        double radiusBefore = sut.getRadius();
        double areaBefore = sut.getArea();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();

        // ✅ Create scaled displacement vector using MyVector2D.scale()
        MyVector2D scaledDisplacementVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        // Apply translation using scaled standard displacement vector
        sut.translate(scaledDisplacementVector.getDx(), scaledDisplacementVector.getDy());

        // Verify radius invariant
        assertThat(sut.getRadius())
            .as("Radius should remain constant: " + description)
            .isCloseTo(radiusBefore, within(0.0001));

        // Verify area invariant
        assertThat(sut.getArea())
            .as("Area should remain constant: " + description)
            .isCloseTo(areaBefore, within(0.0001));

        // Verify bounding box size invariant (using MyDimension2D.COMPARATOR)
        MyBoundingBox2D bboxAfter = sut.getBoundingBox();
        assertThat(bboxAfter.getSize())
            .usingComparator(MyDimension2D.COMPARATOR)
            .as("Bounding box size should remain constant: " + description)
            .isEqualTo(bboxBefore.getSize());

        // Verify center moved correctly by scaled displacement
        MyPoint2D expectedCenter = new MyPoint2D(
            scaledDisplacementVector.getDx(),
            scaledDisplacementVector.getDy()
        );
        assertThat(sut.getCenter())
            .usingComparator(MyPoint2D.COMPARATOR)
            .as("Center should be displaced by " + description)
            .isEqualTo(expectedCenter);
    }

    // ============ Point Containment Tests ============

    /**
     * Point containment tests for points INSIDE or ON the primitive boundary.
     * Tests various relationships to bounding box (sides and corners at ±5).
     * All expected results are TRUE (point is contained).
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Near center,                                       0.0,     0.0",
            "Inside primitive - far from bbox - North,          0.0,     3.5",
            "Inside primitive - far from bbox - East,           3.5,     0.0",
            "Inside primitive - far from bbox - Northeast,      2.5,     2.5",
            "Inside primitive - close to North side,            0.0,     4.8",
            "Inside primitive - close to North side - center,   0.0,     4.9",
            "Inside primitive - close to NE corner - first,     3.4,     3.4",
            "Inside primitive - close to NE corner - second,    3.5,     3.5",
            "On primitive boundary - East,                      5.0,     0.0",
            "On primitive boundary - North,                     0.0,     5.0",
            "On primitive boundary - Northeast diagonal,        3.5355339059327378,   3.5355339059327378",
            "On primitive - near North bbox side,               0.0,     4.95",
            "On primitive - near NE bbox corner,                3.5355339059327378,   3.5355339059327378",
            "Outside primitive - inside bbox - near North,      0.0,     4.99",
            "Outside primitive - inside bbox - near East,       4.99,    0.0",
            "On bbox side - North,                              0.0,     5.0",
            "On bbox side - South,                              0.0,    -5.0",
            "On bbox side - East,                               5.0,     0.0",
            "On bbox side - West,                              -5.0,     0.0",
            "At primitive-bbox intersection - North,            0.0,     5.0",
            "At primitive-bbox intersection - East,             5.0,     0.0",
            "At primitive-bbox intersection - Northeast diagonal, 3.5355339059327378, 3.5355339059327378"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
        MyPoint2D point = new MyPoint2D(x, y);

        assertThat(sut.contains(point))
                .as(description)
                .isTrue();
    }

    /**
     * Point containment tests for points OUTSIDE the primitive boundary.
     * Tests various relationships to bounding box (sides and corners at ±5).
     * All expected results are FALSE (point is not contained).
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Outside primitive - far from bbox - East,          5.5,     0.0",
            "Outside primitive - far from bbox - North,         0.0,     5.5",
            "Outside primitive - close to North side,           0.0,     5.1",
            "Outside primitive - close to NE corner,            3.6,     3.6",
            "On bbox corner - Northeast,                        5.0,     5.0",
            "On bbox corner - Northwest,                       -5.0,     5.0",
            "On bbox corner - Southeast,                        5.0,    -5.0",
            "On bbox corner - Southwest,                       -5.0,    -5.0",
            "Outside bbox - close to North side,                0.0,     5.2",
            "Outside bbox - close to South side,                0.0,    -5.2",
            "Outside bbox - close to East side,                 5.2,     0.0",
            "Outside bbox - close to West side,                -5.2,     0.0",
            "Outside bbox - close to Northeast corner,          5.2,     5.2",
            "Outside bbox - close to Northwest corner,         -5.2,     5.2",
            "Outside bbox - close to Southeast corner,          5.2,    -5.2",
            "Outside bbox - close to Southwest corner,         -5.2,    -5.2"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
        MyPoint2D point = new MyPoint2D(x, y);

        assertThat(sut.contains(point))
                .as(description)
                .isFalse();
    }
}
