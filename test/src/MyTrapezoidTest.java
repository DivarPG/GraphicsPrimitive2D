import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyDimension2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.*;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class MyTrapezoidTest extends MyAbstractPolygonTest implements NonSquare_and_HaveAnArea_BoundingRectangle_Test {

    private final MyPoint2D STANDARD_LEFT_BOTTOM = new MyPoint2D(0.0, 0.0);
    private final MyPoint2D STANDARD_LEFT_TOP = new MyPoint2D(1.0, 4.0);
    private final MyPoint2D STANDARD_RIGHT_TOP = new MyPoint2D(3.0, 4.0);
    private final MyPoint2D STANDARD_RIGHT_BOTTOM = new MyPoint2D(4.0, 0.0);

    private final double STANDARD_AREA = 12.0;
    private final MyBoundingBox2D STANDARD_BBOX = new MyBoundingBox2D(
            new MyPoint2D(0.0, 4.0), new MyPoint2D(4.0, 0.0));
    private final double STANDARD_DISTANCE_TO_BBOX_CENTER = 2.0;
    // ============ Standard Displacement Vector ============
    //  standard displacement as a vector (Northeast direction, magnitude 8)
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    // Direction: Northeast (45°) => dx = dy = magnitude / √2
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
            new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));
    //-----------------------------------------------------------------------------------------

    @Test
    void verySmallPrimitive(){
        MyPoint2D leftBottom = new MyPoint2D(0.0, 0.0);
        MyPoint2D leftTop = new MyPoint2D(0.0001, 0.0004);
        MyPoint2D rightTop = new MyPoint2D(0.0003, 0.0004);
        MyPoint2D rightBottom = new MyPoint2D(0.0004, 0.0);

        MyTrapezoid actual = new MyTrapezoid(leftBottom, leftTop, rightTop, rightBottom);
        MyPoint2D expectedCenter = new MyPoint2D(0.0004/2, 0.0004/2);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = 0.0004*(0.0002+0.0004)/2;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.000000001));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 0.0004),
                new MyPoint2D(0.0004, 0)
        );
        assertThat(actual.getBoundingBox())
                .as("very small polygon")
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    void mediumSizedPolygon(){
        MyTrapezoid actual = new MyTrapezoid(STANDARD_LEFT_BOTTOM, STANDARD_LEFT_TOP,
                                                STANDARD_RIGHT_TOP, STANDARD_RIGHT_BOTTOM);
        MyPoint2D expectedCenter = new MyPoint2D(STANDARD_DISTANCE_TO_BBOX_CENTER, STANDARD_DISTANCE_TO_BBOX_CENTER);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = STANDARD_AREA;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        MyBoundingBox2D expectedBbox = STANDARD_BBOX;
        assertThat(actual.getBoundingBox())
                .as("medium sized polygon")
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    void veryBigPolygon(){
        MyPoint2D leftBottom = new MyPoint2D(0.0, 0.0);
        MyPoint2D leftTop = new MyPoint2D(10000.0, 40000.0);
        MyPoint2D rightTop = new MyPoint2D(30000.0, 40000.0);
        MyPoint2D rightBottom = new MyPoint2D(40000.0, 0.0);

        MyTrapezoid actual = new MyTrapezoid(leftBottom, leftTop, rightTop, rightBottom);
        MyPoint2D expectedCenter = new MyPoint2D(40000.0/2, 40000.0/2);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = 40000.0*(20000.0+40000.0)/2;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.000001));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 40000.0),
                new MyPoint2D(40000.0, 0)
        );
        assertThat(actual.getBoundingBox())
                .as("very small polygon")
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
        MyPoint2D leftBottom = new MyPoint2D(centerX-STANDARD_DISTANCE_TO_BBOX_CENTER, centerY-STANDARD_DISTANCE_TO_BBOX_CENTER);
        MyPoint2D leftTop = new MyPoint2D(centerX-STANDARD_DISTANCE_TO_BBOX_CENTER+1, centerY+STANDARD_DISTANCE_TO_BBOX_CENTER);
        MyPoint2D rightTop = new MyPoint2D(centerX+STANDARD_DISTANCE_TO_BBOX_CENTER-1, centerY+STANDARD_DISTANCE_TO_BBOX_CENTER);
        MyPoint2D rightBottom = new MyPoint2D(centerX+STANDARD_DISTANCE_TO_BBOX_CENTER, centerY-STANDARD_DISTANCE_TO_BBOX_CENTER);

        MyTrapezoid actual = new MyTrapezoid(leftBottom, leftTop, rightTop, rightBottom);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(new MyPoint2D(centerX, centerY)));

        assertThat(actual.getArea()).isCloseTo(STANDARD_AREA, within(0.0001));
    }

    @Test
    @Override
    void mediumSizedPrimitive_and_inscribedInSquare() {
        MyTrapezoid actual = new MyTrapezoid(STANDARD_LEFT_BOTTOM, STANDARD_LEFT_TOP,
                STANDARD_RIGHT_TOP, STANDARD_RIGHT_BOTTOM);
        MyPoint2D expectedCenter = new MyPoint2D(STANDARD_DISTANCE_TO_BBOX_CENTER, STANDARD_DISTANCE_TO_BBOX_CENTER);

        assertThat(actual.getBoundingBox().getCenter()
                .equalsWithTolerance(expectedCenter));

        double expectedArea = STANDARD_AREA;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.0001));

        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 4),
                new MyPoint2D(4, 0)
        );

        assertThat(actual.getBoundingBox())
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    @Override
    void degeneratedIntoAPoint() {
        Assertions.assertThrows(NullPointerException.class, ()->new MyTrapezoid(null, null, null, null));
        Assertions.assertThrows(RuntimeException.class,
                ()->new MyTrapezoid(
                        new MyPoint2D(0,0), new MyPoint2D(0,0),
                        new MyPoint2D(0,0), new MyPoint2D(0,0)
                ));
        Assertions.assertThrows(RuntimeException.class,
                ()->new MyTrapezoid(
                        new MyPoint2D(0,0), new MyPoint2D(1,2),
                        new MyPoint2D(-4,-7), new MyPoint2D(2,8)
                ));
        Assertions.assertThrows(RuntimeException.class,
                ()->new MyTrapezoid(
                        new MyPoint2D(0,0), new MyPoint2D(0,2),
                        new MyPoint2D(2,2), new MyPoint2D(2,0)
                ));
    }

    @Test
    @Override
    void fixedBoundingRectangle() {
        MyTrapezoid actual = new MyTrapezoid(STANDARD_LEFT_BOTTOM, STANDARD_LEFT_TOP,
                STANDARD_RIGHT_TOP, STANDARD_RIGHT_BOTTOM);
        MyBoundingBox2D bboxBefore = actual.getBoundingBox();

        // Apply translation using standard displacement vector
        actual.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());
        MyBoundingBox2D bboxAfter = actual.getBoundingBox();

        // Verify dimensions remain constant (using MyDimension2D.COMPARATOR)
        assertThat(bboxAfter.getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(bboxBefore.getSize());

        Assertions.assertEquals(actual.getVerticesCount(), 4);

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
        MyTrapezoid actual = new MyTrapezoid(STANDARD_LEFT_BOTTOM, STANDARD_LEFT_TOP,
                STANDARD_RIGHT_TOP, STANDARD_RIGHT_BOTTOM);
        double areaBefore = actual.getArea();
        double[] angles = {angle, angle+25, angle+45, angle+70, angle+90};

        // Apply rotations and translations in sequence
        for (double cumulativeAngle : angles) {
            // ✅ Rotate the displacement vector to cumulativeAngle using MyVector2D.rotateCounterClockwise()
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            // Apply translation using rotated vector
            actual.translate(rotatedVector.getDx(), rotatedVector.getDy());

            Assertions.assertEquals(actual.getVerticesCount(), 4);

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
        // Setup
        MyTrapezoid actual = new MyTrapezoid(STANDARD_LEFT_BOTTOM, STANDARD_LEFT_TOP,
                STANDARD_RIGHT_TOP, STANDARD_RIGHT_BOTTOM);
        double areaBefore = actual.getArea();
        MyBoundingBox2D bboxBefore = actual.getBoundingBox();

        // ✅ Create scaled displacement vector using MyVector2D.scale()
        MyVector2D scaledDisplacementVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        // Apply translation using scaled standard displacement vector
        actual.translate(scaledDisplacementVector.getDx(), scaledDisplacementVector.getDy());

        Assertions.assertEquals(actual.getVerticesCount(), 4);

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
        Assertions.assertThrows(RuntimeException.class,
                ()->new MyTrapezoid(
                        new MyPoint2D(0,0), new MyPoint2D(0,0),
                        new MyPoint2D(1,1), new MyPoint2D(1,1)
                ));
    }

    @Override
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Vertically extended rectangle (5.0 × 10.0),           5.0,    10.0",
            "Horizontally extended rectangle (10.0 × 5.0),         10.0,   5.0",
            "Very vertically extended rectangle (5.0 × 557.0),     5.0,    557.0",
            "Very horizontally extended rectangle (557.0 × 5.0),   557.0,  5.0"
    })
    public void nonSquareAndHaveAnAreaBoundingRectangle(String description, double width, double height) {
        MyPoint2D leftBottom = new MyPoint2D(0.0, 0.0);
        MyPoint2D leftTop = new MyPoint2D(0.0+1, height);
        MyPoint2D rightTop = new MyPoint2D(width-1, height);
        MyPoint2D rightBottom = new MyPoint2D(width, 0.0);

        MyTrapezoid actual = new MyTrapezoid(leftBottom, leftTop, rightTop, rightBottom);

        MyBoundingBox2D bBox = actual.getBoundingBox();

        MyPoint2D expBBoxCenter = new MyPoint2D(width/2, height/2);
        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expBBoxCenter));

        MyDimension2D expSize = new MyDimension2D(width, height);
        assertThat(bBox.getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .as(description)
                .isEqualTo(expSize);

    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Near center,                                       2.0,     2.0",
            "Inside primitive - far from bbox - North,          2.0,     3.5",
            "Inside primitive - far from bbox - East,           3.5,     2.0",
            "Inside primitive - far from bbox - Northeast,      3.0,     3.0",
            "Inside primitive - close to North side,            2.0,     3.8",
            "Inside primitive - close to North side - center,   2.0,     3.9",
             "Inside primitive - close to NE corner - first,     3.0,     3.0",
            "Inside primitive - close to NE corner - second,    3.0,     3.0",
            "On primitive boundary - East,                      3.5,     2.0",
            "On primitive boundary - North,                     2.0,     4.0",
            "On primitive boundary - Northeast diagonal,        3.0,     3.0",
            "On primitive - near North bbox side,               2.0,     3.95",
            "On primitive - near NE bbox corner,                3.0,     3.0",
            "On bbox side - North,                              2.0,     4.0",
            "On bbox side - South,                              2.0,     0.0",
            "On bbox side - East,                               3.5,     2.0",
            "On bbox side - West,                               1.5,     2.0",
            "At primitive-bbox intersection - North,            2.0,     4.0",
            "At primitive-bbox intersection - East,             3.5,     2.0",
            "At primitive-bbox intersection - Northeast diagonal, 3.0,   3.0"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MyTrapezoid actual = new MyTrapezoid(STANDARD_LEFT_BOTTOM, STANDARD_LEFT_TOP,
                STANDARD_RIGHT_TOP, STANDARD_RIGHT_BOTTOM);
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
            "Outside primitive - far from bbox - East,          15.0,    2.0",
            "Outside primitive - far from bbox - North,         2.0,     15.0",
            "Outside primitive - close to North side,           2.0,     4.1",
            "Outside primitive - close to NE corner,            4.2,     4.26",
            "On bbox corner - Northeast,                        4.0,     4.0",
            "On bbox corner - Northwest,                        0.0,     4.0",
            "Outside bbox - close to North side,                2.0,     4.2",
            "Outside bbox - close to South side,                2.0,    -0.2",
            "Outside bbox - close to East side,                 4.2,     2.0",
            "Outside bbox - close to West side,                -0.2,     2.0",
            "Outside bbox - close to Northeast corner,          4.2,     4.2",
            "Outside bbox - close to Northwest corner,         -0.2,     4.2",
            "Outside bbox - close to Southeast corner,          4.2,    -0.2",
            "Outside bbox - close to Southwest corner,         -0.2,    -0.2"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MyTrapezoid actual = new MyTrapezoid(STANDARD_LEFT_BOTTOM, STANDARD_LEFT_TOP,
                STANDARD_RIGHT_TOP, STANDARD_RIGHT_BOTTOM);
        MyPoint2D point = new MyPoint2D(x, y);

        assertThat(actual.contains(point))
                .as(description)
                .isFalse();
    }
}
