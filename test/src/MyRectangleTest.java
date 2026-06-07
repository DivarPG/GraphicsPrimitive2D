import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyDimension2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class MyRectangleTest extends MyAbstractRectangleTest {

    // -----------------------------------------------------------------
    // Аспекты:
    // !!! Дополнительно >> Форма описывающего прямоугольника: ... +
    // вытянутая по горизонтали; вытянутая по вертикали
    // !!! Дополнительно >> Некорректное создание прямоугольника: TO-DO: добавить аспекты!!!

    // !!! TO-DO: добавить/обновить тесты с учетом добавленных аспектов

    private final MyPoint2D STANDARD_LEFTTOP = new MyPoint2D(0.0, 5.0);
    private final MyPoint2D STANDARD_RIGHTBOTTOM = new MyPoint2D(10.0, 0.0);

    private final double STANDARD_WIDTH = 10.0;
    private final double STANDARD_HIGHT = 5.0;
    private final double STANDARD_AREA = 50.0;
    private final MyBoundingBox2D STANDARD_BBOX = new MyBoundingBox2D(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);
    private final double STANDARD_DISTANCE_TO_BBOX_CENTER_X = 5.0;
    private final double STANDARD_DISTANCE_TO_BBOX_CENTER_Y = 2.5;
    // ============ Standard Displacement Vector ============
    //  standard displacement as a vector (Northeast direction, magnitude 8)
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    // Direction: Northeast (45°) => dx = dy = magnitude / √2
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
            new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));
    //-----------------------------------------------------------------------------------------

    @Test
    void verySmallPrimitive(){
        MyRectangle actual = new MyRectangle(new MyPoint2D(0, 0.0005), new MyPoint2D(0.001, 0));

        MyPoint2D expectedCenter = new MyPoint2D(0.001/2, 0.0005/2);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = 0.001 * 0.0005;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.000001));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 0.0005),
                new MyPoint2D(0.001, 0)
        );

        hasParallelSide(actual.getVertices());

        assertThat(actual.getBoundingBox())
                .as("very small rectangle")
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    void mediumSizedPrimitive(){
        MyRectangle actual = new MyRectangle(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);
        MyPoint2D expectedCenter = new MyPoint2D(STANDARD_DISTANCE_TO_BBOX_CENTER_X, STANDARD_DISTANCE_TO_BBOX_CENTER_Y);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = STANDARD_AREA;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 5.0),
                new MyPoint2D(10.0, 0)
        );

        hasParallelSide(actual.getVertices());

        assertThat(actual.getBoundingBox())
                .as("medium sized rectngle")
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    void veryBigPrimitive(){
        MyRectangle actual = new MyRectangle(new MyPoint2D(0, 5000.0), new MyPoint2D(10000.0, 0));

        MyPoint2D expectedCenter = new MyPoint2D(10000.0/2, 5000.0/2);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = 10000.0 * 5000.0;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.000001));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 5000.0),
                new MyPoint2D(10000.0, 0)
        );

        hasParallelSide(actual.getVertices());

        assertThat(actual.getBoundingBox())
                .as("very big rectangle")
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Bbox center at (5.5 5.5),      5.5,    5.5",
            "Bbox center at (10.7 10.7),    10.7,   10.7",
            "Bbox center at (-5.3 -5.3),    -5.3,   -5.3"
    })
    @Override
    void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY) {
        MyRectangle actual = new MyRectangle(new MyPoint2D(centerX-STANDARD_DISTANCE_TO_BBOX_CENTER_X, centerY+STANDARD_DISTANCE_TO_BBOX_CENTER_Y),
                new MyPoint2D(centerX+STANDARD_DISTANCE_TO_BBOX_CENTER_X, centerY-STANDARD_DISTANCE_TO_BBOX_CENTER_Y));

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(new MyPoint2D(centerX, centerY)));

        hasParallelSide(actual.getVertices());

        assertThat(actual.getArea()).isCloseTo(STANDARD_AREA, within(0.0001));
    }

    @Test
    @Override
    void mediumSizedPrimitive_and_inscribedInSquare() {
        MyRectangle actual = new MyRectangle(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);

        assertThat(actual.getBoundingBox().getCenter()
                .equalsWithTolerance(new MyPoint2D(STANDARD_DISTANCE_TO_BBOX_CENTER_X, STANDARD_DISTANCE_TO_BBOX_CENTER_Y)));

        double expectedArea = STANDARD_AREA;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.0001));

        MyBoundingBox2D expectedBbox = STANDARD_BBOX;

        hasParallelSide(actual.getVertices());

        assertThat(actual.getBoundingBox())
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    @Override
    void degeneratedIntoAPoint() {
        Assertions.assertThrows(NullPointerException.class, ()->new MyRectangle(null,  null));
        Assertions.assertThrows(IllegalArgumentException.class,
                ()->new MySquare(STANDARD_LEFTTOP, STANDARD_LEFTTOP));
    }

    @Test
    @Override
    void fixedBoundingRectangle() {
        MyRectangle actual = new MyRectangle(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);

        MyBoundingBox2D bboxBefore = actual.getBoundingBox();

        // Apply translation using standard displacement vector
        actual.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());
        MyBoundingBox2D bboxAfter = actual.getBoundingBox();

        // Verify dimensions remain constant (using MyDimension2D.COMPARATOR)
        assertThat(bboxAfter.getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(bboxBefore.getSize());

        hasParallelSide(actual.getVertices());

        Assertions.assertEquals(4, actual.getVerticesCount());

        // Verify position shifted correctly by standard displacement vector
        assertThat(bboxAfter.getLeft())
                .isCloseTo(bboxBefore.getLeft() + DISPLACEMENT_STANDARD_VECTOR.getDx(), within(0.0001));
        assertThat(bboxAfter.getRight())
                .isCloseTo(bboxBefore.getRight() + DISPLACEMENT_STANDARD_VECTOR.getDx(), within(0.0001));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "First quadrant (0°-90°),           0",
            "Second quadrant (90°-180°),        90",
            "Third quadrant (180°-270°),        180",
            "Fourth quadrant (270°-360°),       270"
    })
    void standardDisplacementDifferentDirections(String description, double angle)  {
        // Setup
        MyRectangle actual = new MyRectangle(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);
        double areaBefore = actual.getArea();
        double[] angles = {angle, angle+25, angle+45, angle+70, angle+90};

        // Apply rotations and translations in sequence
        for (double cumulativeAngle : angles) {
            //  Rotate the displacement vector to cumulativeAngle using MyVector2D.rotateCounterClockwise()
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            // Apply translation using rotated vector
            actual.translate(rotatedVector.getDx(), rotatedVector.getDy());

            hasParallelSide(actual.getVertices());

            Assertions.assertEquals(4, actual.getVerticesCount());

            assertThat(actual.getArea())
                    .as("Area should remain constant after angle " + cumulativeAngle + "°")
                    .isCloseTo(areaBefore, within(0.0001));
        }
    }

    @Override
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Zero displacement (0× standard),        0",
            "Minimal displacement (0.25× standard),  0.25",
            "Half displacement (0.5× standard),      0.5",
            "Standard displacement (1.0× standard),  1.0",
            "Double displacement (2.0× standard),    2.0"
    })
    void variousDisplacementScalesInStandardDirection(String description, double scale) {

        //Setup
        MyRectangle actual = new MyRectangle(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);
        double areaBefore = actual.getArea();
        MyBoundingBox2D bboxBefore = actual.getBoundingBox();

        //  Create scaled displacement vector using MyVector2D.scale()
        MyVector2D scaledDisplacementVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        // Apply translation using scaled standard displacement vector
        actual.translate(scaledDisplacementVector.getDx(), scaledDisplacementVector.getDy());

        Assertions.assertEquals(4, actual.getVerticesCount());

        hasParallelSide(actual.getVertices());

        // Verify area invariant
        assertThat(actual.getArea())
                .as("Area should remain constant: " + description)
                .isCloseTo(areaBefore, within(0.0001));

        // Verify bounding box size invariant (using MyDimension2D.COMPARATOR)
        MyBoundingBox2D bboxAfter = actual.getBoundingBox();
        assertThat(bboxAfter.getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .as("Bounding box size should remain constant: " + description)
                .isEqualTo(bboxBefore.getSize());

    }

    @Test
    @Override
    void degeneratedIntoALine() {
        Assertions.assertThrows(NullPointerException.class, ()->new MyRectangle(null, null));
        Assertions.assertThrows(IllegalArgumentException.class,
                ()->new MyRectangle(new MyPoint2D(0,1), new MyPoint2D(0,3)));
        Assertions.assertThrows(IllegalArgumentException.class,
                ()->new MyRectangle(new MyPoint2D(3,0), new MyPoint2D(5,0)));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Vertically extended rectangle (5.0 × 10.0),           5.0,    10.0",
            "Horizontally extended rectangle (10.0 × 5.0),         10.0,   5.0",
            "Very vertically extended rectangle (5.0 × 557.0),     5.0,    557.0",
            "Very horizontally extended rectangle (557.0 × 5.0),   557.0,  5.0"
    })
    @Override
    public void nonSquareAndHaveAnAreaBoundingRectangle(String description, double width, double height) {
        Assertions.assertThrows(IllegalArgumentException.class,
                ()->new MySquare(new MyPoint2D(0, height), new MyPoint2D(width, 0)));

    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Near center,                                       5.0,     2.5",
            "Inside primitive - far from bbox - North,          5.0,     3.5",
            "Inside primitive - far from bbox - East,           3.5,     5.0",
            "Inside primitive - far from bbox - Northeast,      2.5,     2.5",
            "Inside primitive - close to North side,            7.0,     4.8",
            "Inside primitive - close to North side - center,   5.0,     4.9",
            "Inside primitive - close to NE corner - first,     9.4,     4.4",
            "Inside primitive - close to NE corner - second,    9.5,     4.5",
            "On primitive boundary - East,                      10.0,    2.5",
            "On primitive boundary - North,                     5.0,     5.0",
            "On primitive boundary - Northeast diagonal,        10.0,    5.0",
            "On primitive - near North bbox side,               5.0,     4.95",
            "On primitive - near NE bbox corner,                9.9,     4.9",
            "On bbox side - North,                              5.0,     5.0",
            "On bbox side - South,                              5.0,     0.0",
            "On bbox side - East,                               10.0,    2.5",
            "On bbox side - West,                               0.0,     2.5",
            "At primitive-bbox intersection - North,            5.0,     5.0",
            "At primitive-bbox intersection - East,             10.0,    2.5",
            "At primitive-bbox intersection - Northeast diagonal, 10.0,  5.0"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MyRectangle actual = new MyRectangle(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);
        MyPoint2D point = new MyPoint2D(x, y);

        assertThat(actual.contains(point))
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
            "Outside primitive - far from bbox - East,          15.0,    5.0",
            "Outside primitive - far from bbox - North,         5.0,     15.0",
            "Outside primitive - close to North side,           5.0,     10.1",
            "Outside primitive - close to NE corner,            10.1,    5.1",
            "Outside bbox - close to North side,                5.0,     5.2",
            "Outside bbox - close to South side,                5.0,    -0.2",
            "Outside bbox - close to East side,                 10.2,    2.5",
            "Outside bbox - close to West side,                -0.2,     2.5",
            "Outside bbox - close to Northeast corner,          10.2,    5.2",
            "Outside bbox - close to Northwest corner,         -0.2,     5.2",
            "Outside bbox - close to Southeast corner,          10.2,   -0.2",
            "Outside bbox - close to Southwest corner,         -0.2,    -0.2"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MyRectangle actual = new MyRectangle(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);
        MyPoint2D point = new MyPoint2D(x, y);

        assertThat(actual.contains(point))
                .as(description)
                .isFalse();
    }
}