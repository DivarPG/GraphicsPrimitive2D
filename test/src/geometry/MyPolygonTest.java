package geometry;

import geometry.contracts.MutableVertexPolygonContract;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import primitives.MyPolygon;

import static geometry.assertions.PolygonAssert.assertThatPolygon;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MyPolygonTest implements MutableVertexPolygonContract<MyPolygon> {

    private static final MyPoint2D STANDARD_LEFT_BOTTOM = new MyPoint2D(0.0, 0.0);
    private static final MyPoint2D STANDARD_LEFT_TOP = new MyPoint2D(0.0, 10.0);
    private static final MyPoint2D STANDARD_RIGHT_TOP = new MyPoint2D(10.0, 10.0);
    private static final MyPoint2D STANDARD_RIGHT_BOTTOM = new MyPoint2D(10.0, 0.0);

    private static final double STANDARD_AREA = 100.0;
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
            new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));

    // ------ Фабрики для MutableVertexPolygonContract ------
    @Override
    public MyPolygon createPrimitive() {
        return new MyPolygon(asList(
                STANDARD_LEFT_BOTTOM,
                STANDARD_LEFT_TOP,
                STANDARD_RIGHT_TOP,
                STANDARD_RIGHT_BOTTOM
        ));
    }

    @Override
    public MyPolygon createPrimitiveForMoveScenario() {
        return createPrimitive();
    }

    @Override
    public MyPolygon createPolygonForRotationScenario() {
        return createPrimitive();
    }

    @Override
    public MyPolygon createPrimitiveForRotationScenario() {
        return createPrimitive();
    }

    // ------ Тесты разных размеров ------
    @Test
    void verySmallPrimitive() {
        MyPolygon sut = new MyPolygon(asList(
                new MyPoint2D(0, 0),
                new MyPoint2D(0, 0.0001),
                new MyPoint2D(0.001, 0.0001),
                new MyPoint2D(0.001, 0)
        ));

        assertThatPolygon(sut)
                .hasArea(0.001 * 0.0001)
                .hasVerticesCount(4)
                .hasBoundingBoxDimensions(0.001, 0.0001)
                .hasCenter(0.001 / 2, 0.0001 / 2);
    }

    @Test
    void mediumSizedPolygon() {
        MyPolygon sut = createPrimitive();

        assertThatPolygon(sut)
                .hasArea(STANDARD_AREA)
                .hasVerticesCount(4)
                .hasBoundingBoxDimensions(10.0, 10.0)
                .hasCenter(5.0, 5.0);
    }

    @Test
    void veryBigPolygon() {
        MyPolygon sut = new MyPolygon(asList(
                new MyPoint2D(0, 0),
                new MyPoint2D(0, 100000.0),
                new MyPoint2D(10000.0, 100000.0),
                new MyPoint2D(10000.0, 0)
        ));

        assertThatPolygon(sut)
                .hasArea(10000.0 * 100000.0)
                .hasVerticesCount(4)
                .hasBoundingBoxDimensions(10000.0, 100000.0)
                .hasCenter(10000.0 / 2, 100000.0 / 2);
    }

    // ------ Центр bounding box в разных позициях ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Bbox center at (5.5 5.5),      5.5,    5.5",
            "Bbox center at (10.7 10.7),    10.7,   10.7",
            "Bbox center at (-5.3 -5.3),    -5.3,   -5.3"
    })
    void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY) {
        MyPolygon sut = new MyPolygon(asList(
                new MyPoint2D(centerX - 5.0, centerY - 5.0),
                new MyPoint2D(centerX - 5.0, centerY + 5.0),
                new MyPoint2D(centerX + 5.0, centerY + 5.0),
                new MyPoint2D(centerX + 5.0, centerY - 5.0)
        ));

        assertThatPolygon(sut)
                .hasArea(STANDARD_AREA)
                .hasVerticesCount(4)
                .hasCenter(centerX, centerY);
    }

    // ------ Вырождение в точку ------
    @Test
    void degeneratedIntoAPoint() {
        assertThatThrownBy(() -> new MyPolygon(null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new MyPolygon(asList(new MyPoint2D(0, 0))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ------ Вырождение в отрезок ------
    @Test
    void degeneratedIntoALine() {
        assertThatThrownBy(() -> new MyPolygon(asList(new MyPoint2D(0, 0), new MyPoint2D(0, 0))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ------ Фиксированный bounding box при перемещении ------
    @Test
    void fixedBoundingRectangle() {
        MyPolygon sut = createPrimitive();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();

        sut.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());

        assertThatPolygon(sut)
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
        MyPolygon sut = createPrimitive();
        double[] angles = {angle, angle + 25, angle + 45, angle + 70, angle + 90};
        for (double cumulativeAngle : angles) {
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            sut.translate(rotatedVector.getDx(), rotatedVector.getDy());

            assertThatPolygon(sut)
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
        MyPolygon sut = createPrimitive();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();
        MyVector2D scaledVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        sut.translate(scaledVector.getDx(), scaledVector.getDy());

        assertThatPolygon(sut)
                .hasArea(STANDARD_AREA)
                .boundingBoxSizeUnchanged(bboxBefore)
                .hasVerticesCount(4);
    }

    // ------ Вхождение точки (внутри и на границе) ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Near center,                                       5.0,     5.0",
            "On bbox side - North,                              5.0,     10.0",
            "On bbox side - South,                              5.0,     0.0",
            "On bbox side - East,                               10.0,    5.0",
            "On bbox side - West,                               0.0,     5.0"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MyPolygon sut = createPrimitive();

        assertThatPolygon(sut).containsPoint(x, y);
    }

    // ------ Вхождение точки (снаружи) ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Outside bbox - close to North side,                5.0,     10.2",
            "Outside bbox - close to South side,                5.0,    -0.2",
            "Outside bbox - close to East side,                 10.2,    5.0",
            "Outside bbox - close to West side,                -0.2,     5.0"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MyPolygon sut = createPrimitive();

        assertThatPolygon(sut).doesNotContainPoint(x, y);
    }
}