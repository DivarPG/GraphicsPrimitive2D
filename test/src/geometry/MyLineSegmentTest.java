package geometry;

import geometry.contracts.GraphicPrimitiveContract;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import primitives.MyLineSegment;

import static geometry.assertions.LineSegmentAssert.assertThatLineSegment;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MyLineSegmentTest implements GraphicPrimitiveContract<MyLineSegment> {

    private static final MyPoint2D START_STANDARD = new MyPoint2D(0, 0);
    private static final MyPoint2D END_STANDARD = new MyPoint2D(10, 1);
    private static final double LENGTH_STANDARD = Math.hypot(10, 1);
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
            new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));

    // ------ Фабрики для GraphicPrimitiveContract ------
    @Override
    public MyLineSegment createPrimitive() {
        return new MyLineSegment(START_STANDARD, END_STANDARD);
    }

    @Override
    public MyLineSegment createPrimitiveForMoveScenario() {
        return createPrimitive();
    }

    @Override
    public MyLineSegment createPrimitiveForRotationScenario() {
        return createPrimitive();
    }

    // ------ Тесты разных размеров ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Very small segment,   0.0, 0.0, 0.001, 0.0",
            "Medium segment,       0.0, 0.0, 10.0, 0.0",
            "Very big segment,     0.0, 0.0, 10000.0, 0.0"
    })
    void primitivesOfDifferentSizes(String description, double startX, double startY,
                                    double endX, double endY) {
        MyLineSegment sut = new MyLineSegment(new MyPoint2D(startX, startY), new MyPoint2D(endX, endY));
        double length = Math.hypot(endX - startX, endY - startY);

        assertThatLineSegment(sut)
                .hasLength(length)
                .hasStartVertex(startX, startY)
                .hasEndVertex(endX, endY);
    }

    // ------ Стандартный отрезок с разным положением центра bbox ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Bbox center at (5.5 5.5),      5.5,    5.5",
            "Bbox center at (10.7 10.7),    10.7,   10.7",
            "Bbox center at (-5.3 -5.3),    -5.3,   -5.3"
    })
    void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY) {
        MyLineSegment sut = new MyLineSegment(
                new MyPoint2D(centerX, centerY - 5),
                new MyPoint2D(centerX + 10, centerY - 4));

        assertThatLineSegment(sut)
                .hasLength(LENGTH_STANDARD)
                .hasStartVertex(centerX, centerY - 5)
                .hasEndVertex(centerX + 10, centerY - 4);
    }

    // ------ Средний отрезок ------
    @Test
    void mediumSizedPrimitive_and_inscribedInSquare() {
        MyLineSegment sut = createPrimitive();

        assertThatLineSegment(sut)
                .hasLength(LENGTH_STANDARD)
                .hasStartVertex(0, 0)
                .hasEndVertex(10, 1);
    }

    // ------ Вырождение в точку ------
    @Test
    void degeneratedIntoAPoint() {
        assertThatThrownBy(() -> new MyLineSegment(new MyPoint2D(5, 5), new MyPoint2D(5, 5)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ------ Фиксированный bounding box при перемещении ------
    @Test
    void fixedBoundingRectangle() {
        MyLineSegment sut = createPrimitive();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();

        sut.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());

        assertThatLineSegment(sut)
                .boundingBoxSizeUnchanged(bboxBefore)
                .lengthIsInvariantAfterTranslation(0, 0);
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
        MyLineSegment sut = createPrimitive();
        double[] angles = {angle, angle + 25, angle + 45, angle + 70, angle + 90};
        for (double cumulativeAngle : angles) {
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            sut.translate(rotatedVector.getDx(), rotatedVector.getDy());

            assertThatLineSegment(sut).hasLength(LENGTH_STANDARD);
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
        MyLineSegment sut = createPrimitive();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();
        MyVector2D scaledVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        sut.translate(scaledVector.getDx(), scaledVector.getDy());

        assertThatLineSegment(sut)
                .hasLength(LENGTH_STANDARD)
                .boundingBoxSizeUnchanged(bboxBefore);
    }

    // ------ Вхождение точки (внутри и на границе) ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Start point,              0.0, 0.0",
            "End point,               10.0, 1.0",
            "Middle point,             5.0, 0.5",
            "Close to start,           0.001, 0.0001"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MyLineSegment sut = createPrimitive();

        assertThatLineSegment(sut).containsPoint(x, y);
    }

    // ------ Вхождение точки (снаружи) ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Outside left,            -1.0, 0.0",
            "Outside right,           11.0, 1.0",
            "Above segment,           5.0, 1.0",
            "Below segment,           5.0, 0.0"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MyLineSegment sut = createPrimitive();

        assertThatLineSegment(sut).doesNotContainPoint(x, y);
    }
}