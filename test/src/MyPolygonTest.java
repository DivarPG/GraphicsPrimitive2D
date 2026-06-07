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

class MyPolygonTest extends MyAbstractPolygonTest implements NonSquare_and_HaveAnArea_BoundingRectangle_Test {

    private final List<MyPoint2D> STANDARD_VERTICES = Arrays.asList(
            new MyPoint2D(0.0, 0.0),
            new MyPoint2D(0.0, 10.0),
            new MyPoint2D(10.0, 10.0),
            new MyPoint2D(10.0, 0.0)
    );

    private final double STANDARD_AREA = 100.0;
    private final MyBoundingBox2D STANDARD_BBOX = new MyBoundingBox2D(STANDARD_VERTICES.get(1), STANDARD_VERTICES.get(3));
    private final double STANDARD_DISTANCE_TO_BBOX_CENTER = 5.0;
    // ============ Standard Displacement Vector ============
    //  standard displacement as a vector (Northeast direction, magnitude 8)
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    // Direction: Northeast (45°) => dx = dy = magnitude / √2
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
            new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));
    //-----------------------------------------------------------------------------------------

    @Test
    void verySmallPrimitive(){
        MyPolygon actual = new MyPolygon(Arrays.asList(
                new MyPoint2D(0, 0),
                new MyPoint2D(0, 0.0001),
                new MyPoint2D(0.001, 0.0001),
                new MyPoint2D(0.001, 0)
        ));
        MyPoint2D expectedCenter = new MyPoint2D(0.001/2, 0.0001/2);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = 0.001*0.0001;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.000001));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 0.0001),
                new MyPoint2D(0.001, 0)
        );
        assertThat(actual.getBoundingBox())
                .as("very small polygon")
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    void mediumSizedPolygon(){
        MyPolygon actual = new MyPolygon(STANDARD_VERTICES);
        MyPoint2D expectedCenter = new MyPoint2D(10.0/2, 10.0/2);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = STANDARD_AREA;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 10.0),
                new MyPoint2D(10.0, 0)
        );
        assertThat(actual.getBoundingBox())
                .as("medium sized polygon")
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    void veryBigPolygon(){
        MyPolygon actual = new MyPolygon(Arrays.asList(
                new MyPoint2D(0, 0),
                new MyPoint2D(0, 100000.0),
                new MyPoint2D(10000.0, 100000.0),
                new MyPoint2D(10000.0, 0)
        ));
        MyPoint2D expectedCenter = new MyPoint2D(10000.0/2, 100000.0/2);

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(expectedCenter));

        double expectedArea = 10000.0*100000.0;
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(0, 100000.0),
                new MyPoint2D(10000.0, 0)
        );
        assertThat(actual.getBoundingBox())
                .as("very big polygon")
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
        MyPolygon actual = new MyPolygon(Arrays.asList(
                new MyPoint2D(centerX-STANDARD_DISTANCE_TO_BBOX_CENTER, centerY-STANDARD_DISTANCE_TO_BBOX_CENTER),
                new MyPoint2D(centerX-STANDARD_DISTANCE_TO_BBOX_CENTER, centerY+STANDARD_DISTANCE_TO_BBOX_CENTER),
                new MyPoint2D(centerX+STANDARD_DISTANCE_TO_BBOX_CENTER, centerY+STANDARD_DISTANCE_TO_BBOX_CENTER),
                new MyPoint2D(centerX+STANDARD_DISTANCE_TO_BBOX_CENTER, centerY-STANDARD_DISTANCE_TO_BBOX_CENTER)
        ));

        assertThat(actual.getBoundingBox().getCenter().equalsWithTolerance(new MyPoint2D(centerX, centerY)));

        assertThat(actual.getArea()).isCloseTo(STANDARD_AREA, within(0.0001));
    }

    @Test
    @Override
    void mediumSizedPrimitive_and_inscribedInSquare() {
        MyPolygon actual = new MyPolygon(Arrays.asList(
                new MyPoint2D(1, 1),
                new MyPoint2D(3, 5),
                new MyPoint2D(5, 1)
        ));

        assertThat(actual.getBoundingBox().getCenter()
                .equalsWithTolerance(new MyPoint2D(3, 3)));

        double expectedArea = (4*4)/2; //s = a*h/2
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.0001));

        MyBoundingBox2D expectedBbox = new MyBoundingBox2D(
                new MyPoint2D(1, 5),
                new MyPoint2D(5, 1)
        );

        assertThat(actual.getBoundingBox())
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expectedBbox);
    }

    @Test
    @Override
    void degeneratedIntoAPoint() {
        Assertions.assertThrows(NullPointerException.class, ()->new MyPolygon(null));
        Assertions.assertThrows(IllegalArgumentException.class,
                ()->new MyPolygon(Arrays.asList(new MyPoint2D(0,0))));
    }

    @Test
    @Override
    void fixedBoundingRectangle() {
        MyPolygon actual = new MyPolygon(STANDARD_VERTICES);
        MyBoundingBox2D bboxBefore = actual.getBoundingBox();

        // Apply translation using standard displacement vector
        actual.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());
        MyBoundingBox2D bboxAfter = actual.getBoundingBox();

        // Verify dimensions remain constant (using MyDimension2D.COMPARATOR)
        assertThat(bboxAfter.getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(bboxBefore.getSize());

        Assertions.assertEquals(actual.getVerticesCount(), STANDARD_VERTICES.size());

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
        MyPolygon actual = new MyPolygon(STANDARD_VERTICES);
        double areaBefore = actual.getArea();
        double[] angles = {angle, angle+25, angle+45, angle+70, angle+90};

        // Apply rotations and translations in sequence
        for (double cumulativeAngle : angles) {
            // ✅ Rotate the displacement vector to cumulativeAngle using MyVector2D.rotateCounterClockwise()
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            // Apply translation using rotated vector
            actual.translate(rotatedVector.getDx(), rotatedVector.getDy());

            Assertions.assertEquals(actual.getVerticesCount(), STANDARD_VERTICES.size());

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
        MyPolygon actual = new MyPolygon(STANDARD_VERTICES);
        double areaBefore = actual.getArea();
        MyBoundingBox2D bboxBefore = actual.getBoundingBox();

        // ✅ Create scaled displacement vector using MyVector2D.scale()
        MyVector2D scaledDisplacementVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        // Apply translation using scaled standard displacement vector
        actual.translate(scaledDisplacementVector.getDx(), scaledDisplacementVector.getDy());

        Assertions.assertEquals(actual.getVerticesCount(), STANDARD_VERTICES.size());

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
        Assertions.assertThrows(NullPointerException.class, ()->new MyPolygon(null));
        Assertions.assertThrows(IllegalArgumentException.class,
                ()->new MyPolygon(Arrays.asList(new MyPoint2D(0,0), new MyPoint2D(0,0))));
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
        MyPolygon actual = new MyPolygon(Arrays.asList(
                new MyPoint2D(0, 3),
                new MyPoint2D(0, height),
                new MyPoint2D(width, height-3),
                new MyPoint2D(width, 0)
        ));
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
            "Near center,                                       5.0,     5.0",
            "Inside primitive - far from bbox - North,          5.0,     3.5",
            "Inside primitive - far from bbox - East,           3.5,     5.0",
            "Inside primitive - far from bbox - Northeast,      7.5,     7.5",
            "Inside primitive - close to North side,            5.0,     9.8",
            "Inside primitive - close to North side - center,   5.0,     9.9",
            "Inside primitive - close to NE corner - first,     9.4,     9.4",
            "Inside primitive - close to NE corner - second,    9.5,     9.5",
            "On primitive boundary - East,                      10.0,    5.0",
            "On primitive boundary - North,                     5.0,     10.0",
            "On primitive boundary - Northeast diagonal,        9.9,     9.9",
            "On primitive - near North bbox side,               5.0,     9.95",
            "On primitive - near NE bbox corner,                10.0,    10.0",
            "On bbox side - North,                              5.0,     10.0",
            "On bbox side - South,                              5.0,    -10.0",
            "On bbox side - East,                               10.0,    5.0",
            "On bbox side - West,                              -10.0,    5.0",
            "At primitive-bbox intersection - North,            5.0,     10.0",
            "At primitive-bbox intersection - East,             10.0,    5.0",
            "At primitive-bbox intersection - Northeast diagonal, 10.0,  10.0"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MyPolygon actual = new MyPolygon(STANDARD_VERTICES);
        MyPoint2D point = new MyPoint2D(x, y);

        // реализация операции не предусмотрена заданием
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
            "Outside primitive - close to NE corner,            10.6,    10.6",
            "On bbox corner - Northeast,                        10.0,    10.0",
            "On bbox corner - Northwest,                       -10.0,    10.0",
            "On bbox corner - Southeast,                        10.0,   -10.0",
            "On bbox corner - Southwest,                       -10.0,   -10.0",
            "Outside bbox - close to North side,                5.0,     10.2",
            "Outside bbox - close to South side,                5.0,    -10.2",
            "Outside bbox - close to East side,                 10.2,    5.0",
            "Outside bbox - close to West side,                -10.2,    5.0",
            "Outside bbox - close to Northeast corner,          10.2,    10.2",
            "Outside bbox - close to Northwest corner,         -10.2,    10.2",
            "Outside bbox - close to Southeast corner,          10.2,   -10.2",
            "Outside bbox - close to Southwest corner,         -10.2,   -10.2"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MyPolygon actual = new MyPolygon(STANDARD_VERTICES);
        MyPoint2D point = new MyPoint2D(x, y);

        // реализация операции не предусмотрена заданием
    }
}
