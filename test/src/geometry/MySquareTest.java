package geometry;

import geometry.contracts.AxisAlignedQuadrilateralContract;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import primitives.MySquare;

import static geometry.assertions.SquareAssert.assertThatSquare;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MySquareTest implements AxisAlignedQuadrilateralContract<MySquare> {

    private static final MyPoint2D STANDARD_LEFTTOP = new MyPoint2D(0.0, 10.0);
    private static final MyPoint2D STANDARD_RIGHTBOTTOM = new MyPoint2D(10.0, 0.0);
    private static final double STANDARD_SIDE = 10.0;
    private static final double STANDARD_AREA = 100.0;
    private static final double STANDARD_DISTANCE_TO_BBOX_CENTER = 5.0;
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
            new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));

    // ------ Фабрики для AxisAlignedQuadrilateralContract ------
    @Override
    public MySquare createPrimitive() {
        return new MySquare(STANDARD_LEFTTOP, STANDARD_RIGHTBOTTOM);
    }

    @Override
    public MySquare createPrimitiveForMoveScenario() {
        return createPrimitive();
    }

    @Override
    public MySquare createPrimitiveForRotationScenario() {
        return createPrimitive();
    }

    @Override
    public MySquare createPolygonForRotationScenario() {
        return createPrimitive();
    }

    @Override
    public MySquare createQuadrilateralForDimensionScenario() {
        return new MySquare(new MyPoint2D(10, 30), new MyPoint2D(30, 10));
    }

    // ------ Тесты разных размеров ------
    @Test
    void verySmallPrimitive() {
        MySquare sut = new MySquare(0.0001, new MyPoint2D(0, 0.0001));

        assertThatSquare(sut)
                .hasSide(0.0001)
                .hasArea(0.0001 * 0.0001)
                .hasBoundingBoxDimensions(0.0001, 0.0001)
                .hasCenter(0.0001 / 2, 0.0001 / 2);
    }

    @Test
    void mediumSizedPrimitive() {
        MySquare sut = createPrimitive();

        assertThatSquare(sut)
                .hasSide(STANDARD_SIDE)
                .hasArea(STANDARD_AREA)
                .hasBoundingBoxDimensions(STANDARD_SIDE, STANDARD_SIDE)
                .hasCenter(5.0, 5.0)
                .hasVerticesCount(4);
    }

    @Test
    void veryBigPrimitive() {
        MySquare sut = new MySquare(10000.0, new MyPoint2D(0, 10000.0));

        assertThatSquare(sut)
                .hasSide(10000.0)
                .hasArea(10000.0 * 10000.0)
                .hasBoundingBoxDimensions(10000.0, 10000.0)
                .hasCenter(10000.0 / 2, 10000.0 / 2);
    }

    // ------ Центр bounding box в разных позициях ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Bbox center at (5.5 5.5),      5.5,    5.5",
            "Bbox center at (10.7 10.7),    10.7,   10.7",
            "Bbox center at (-5.3 -5.3),    -5.3,   -5.3"
    })
    void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY) {
        MySquare sut = new MySquare(STANDARD_SIDE,
                new MyPoint2D(centerX - 5.0, centerY + 5.0));

        assertThatSquare(sut)
                .hasSide(STANDARD_SIDE)
                .hasArea(STANDARD_AREA)
                .hasCenter(centerX, centerY);
    }

    // ------ Средний примитив, вписанный в квадрат ------
    @Test
    void mediumSizedPrimitive_and_inscribedInSquare() {
        MySquare sut = createPrimitive();

        assertThatSquare(sut)
                .hasSide(STANDARD_SIDE)
                .hasArea(STANDARD_AREA)
                .hasBoundingBoxDimensions(STANDARD_SIDE, STANDARD_SIDE)
                .hasCenter(STANDARD_DISTANCE_TO_BBOX_CENTER, STANDARD_DISTANCE_TO_BBOX_CENTER)
                .hasVerticesCount(4);
    }

    // ------ Вырождение в точку ------
    @Test
    void degeneratedIntoAPoint() {
        assertThatThrownBy(() -> new MySquare(STANDARD_LEFTTOP, STANDARD_LEFTTOP))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new MySquare(null, null))
                .isInstanceOf(NullPointerException.class);
    }

    // ------ Вырождение в отрезок ------
    @Test
    void degeneratedIntoALine() {
        assertThatThrownBy(() -> new MySquare(new MyPoint2D(0, 1), new MyPoint2D(0, 3)))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new MySquare(new MyPoint2D(3, 0), new MyPoint2D(5, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ------ Фиксированный bounding box при перемещении ------
    @Test
    void fixedBoundingRectangle() {
        MySquare sut = createPrimitive();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();

        sut.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());

        assertThatSquare(sut)
                .boundingBoxSizeUnchanged(bboxBefore)
                .hasVerticesCount(4);
    }

    // ------ Перемещения в разных направлениях ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "First quadrant (0°-90°),           0",
            "Second quadrant (90°-180°),        90",
            "Third quadrant (180°-270°),        180",
            "Fourth quadrant (270°-360°),       270"
    })
    void standardDisplacementDifferentDirections(String description, double angle) {
        MySquare sut = createPrimitive();
        double[] angles = {angle, angle + 25, angle + 45, angle + 70, angle + 90};
        for (double cumulativeAngle : angles) {
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            sut.translate(rotatedVector.getDx(), rotatedVector.getDy());

            assertThatSquare(sut)
                    .hasArea(STANDARD_AREA)
                    .hasVerticesCount(4);
        }
    }

    // ------ Перемещения с разным масштабом ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Zero displacement (0× standard),        0",
            "Minimal displacement (0.25× standard),  0.25",
            "Half displacement (0.5× standard),      0.5",
            "Standard displacement (1.0× standard),  1.0",
            "Double displacement (2.0× standard),    2.0"
    })
    void variousDisplacementScalesInStandardDirection(String description, double scale) {
        MySquare sut = createPrimitive();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();
        MyVector2D scaledVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        sut.translate(scaledVector.getDx(), scaledVector.getDy());

        assertThatSquare(sut)
                .hasArea(STANDARD_AREA)
                .boundingBoxSizeUnchanged(bboxBefore)
                .hasVerticesCount(4);
    }

    // ------ Попытка создать неквадратный квадрат ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Vertically extended rectangle (5.0 × 10.0),           5.0,    10.0",
            "Horizontally extended rectangle (10.0 × 5.0),         10.0,   5.0",
            "Very vertically extended rectangle (5.0 × 557.0),     5.0,    557.0",
            "Very horizontally extended rectangle (557.0 × 5.0),   557.0,  5.0"
    })
    void nonSquareAndHaveAnAreaBoundingRectangle(String description, double width, double height) {
        assertThatThrownBy(() -> new MySquare(new MyPoint2D(0, height), new MyPoint2D(width, 0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ------ Вхождение точки (внутри и на границе) ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Near center,                                       5.0,     5.0",
            "Inside primitive - far from bbox - North,          5.0,     3.5",
            "Inside primitive - far from bbox - East,           3.5,     5.0",
            "Inside primitive - far from bbox - Northeast,      7.5,     7.5",
            "Inside primitive - close to North side,            7.0,     9.8",
            "Inside primitive - close to North side - center,   5.0,     9.9",
            "Inside primitive - close to NE corner - first,     9.4,     9.4",
            "Inside primitive - close to NE corner - second,    9.5,     9.5",
            "On primitive boundary - East,                      10.0,    5.0",
            "On primitive boundary - North,                     5.0,     10.0",
            "On primitive boundary - Northeast diagonal,        10.0,    10.0",
            "On primitive - near North bbox side,               5.0,     9.95",
            "On primitive - near NE bbox corner,                9.9,     9.9",
            "On bbox side - North,                              5.0,     10.0",
            "On bbox side - South,                              5.0,     0.0",
            "On bbox side - East,                               10.0,    5.0",
            "On bbox side - West,                               0.0,     5.0",
            "At primitive-bbox intersection - North,            5.0,     10.0",
            "At primitive-bbox intersection - East,             10.0,    5.0",
            "At primitive-bbox intersection - Northeast diagonal, 10.0,  10.0"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MySquare sut = createPrimitive();

        assertThatSquare(sut).containsPoint(x, y);
    }

    // ------ Вхождение точки (снаружи) ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Outside primitive - far from bbox - East,          15.0,    5.0",
            "Outside primitive - far from bbox - North,         5.0,     15.0",
            "Outside primitive - close to North side,           5.0,     10.1",
            "Outside primitive - close to NE corner,            10.1,    10.1",
            "Outside bbox - close to North side,                5.0,     10.2",
            "Outside bbox - close to South side,                5.0,    -0.2",
            "Outside bbox - close to East side,                 10.2,    5.0",
            "Outside bbox - close to West side,                -0.2,     5.0",
            "Outside bbox - close to Northeast corner,          10.2,    10.2",
            "Outside bbox - close to Northwest corner,         -0.2,     10.2",
            "Outside bbox - close to Southeast corner,          10.2,   -0.2",
            "Outside bbox - close to Southwest corner,         -0.2,    -0.2"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MySquare sut = createPrimitive();

        assertThatSquare(sut).doesNotContainPoint(x, y);
    }
}