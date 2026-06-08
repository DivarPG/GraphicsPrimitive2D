package geometry;

import geometry.contracts.ArealPrimitiveContract;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import primitives.MyCircle;

import static geometry.assertions.CircleAssert.assertThatCircle;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MyCircleTest implements ArealPrimitiveContract<MyCircle> {

    private static final double RADIUS_STANDARD = 5.0;
    private static final MyPoint2D CENTER_STANDARD = new MyPoint2D(0, 0);
    private static final double AREA_STANDARD = Math.PI * RADIUS_STANDARD * RADIUS_STANDARD;
    private static final double DISPLACEMENT_MAGNITUDE = 8.0;
    private static final MyVector2D DISPLACEMENT_STANDARD_VECTOR =
            new MyVector2D(DISPLACEMENT_MAGNITUDE / Math.sqrt(2), DISPLACEMENT_MAGNITUDE / Math.sqrt(2));

    // ------ Фабрики для ArealPrimitiveContract ------
    @Override
    public MyCircle createPrimitive() {
        return new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
    }

    @Override
    public MyCircle createPrimitiveForMoveScenario() {
        return new MyCircle(new MyPoint2D(0, 0), 5.0);
    }

    @Override
    public MyCircle createPrimitiveForRotationScenario() {
        return createPrimitive();
    }

    // ------ Тесты примитивов разных размеров ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Very small primitive,              0.0,    0.0,    0.001",
            "Medium primitive at origin,        0.0,    0.0,    5.0",
            "Very big primitive,                0.0,    0.0,    10000.0"
    })
    void primitivesOfDifferentSizes(String description, double centerX, double centerY, double radius) {
        MyCircle sut = new MyCircle(new MyPoint2D(centerX, centerY), radius);

        assertThatCircle(sut)
                .hasCenter(centerX, centerY)
                .hasRadius(radius)
                .hasArea(Math.PI * radius * radius)
                .hasBoundingBoxDimensions(2 * radius, 2 * radius);
    }

    // ------ Центр ограничивающего прямоугольника в разных позициях ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Bbox center at (5.5 5.5),      5.5,    5.5",
            "Bbox center at (10.7 10.7),    10.7,   10.7",
            "Bbox center at (-5.3 -5.3),    -5.3,   -5.3"
    })
    void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY) {
        MyCircle sut = new MyCircle(new MyPoint2D(centerX, centerY), RADIUS_STANDARD);

        assertThatCircle(sut)
                .hasCenter(centerX, centerY)
                .hasRadius(RADIUS_STANDARD)
                .hasArea(AREA_STANDARD);
    }

    // ------ Средний примитив, вписанный в квадрат ------
    @Test
    void mediumSizedPrimitive_and_inscribedInSquare() {
        MyCircle sut = createPrimitive();

        assertThatCircle(sut)
                .hasRadius(RADIUS_STANDARD)
                .hasArea(AREA_STANDARD)
                .hasBoundingBoxDimensions(2 * RADIUS_STANDARD, 2 * RADIUS_STANDARD);
    }

    // ------ Вырождение в точку ------
    @Test
    void degeneratedIntoAPoint() {
        assertThatThrownBy(() -> new MyCircle(CENTER_STANDARD, 0))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> new MyCircle(CENTER_STANDARD, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ------ Фиксированный bounding box при перемещении ------
    @Test
    void fixedBoundingRectangle() {
        MyCircle sut = createPrimitiveForMoveScenario();
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();

        sut.translate(DISPLACEMENT_STANDARD_VECTOR.getDx(), DISPLACEMENT_STANDARD_VECTOR.getDy());

        assertThatCircle(sut).boundingBoxSizeUnchanged(bboxBefore);
    }

    // ------ Перемещения в разных направлениях с поворотом вектора ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "First quadrant (0°-90°),           0",
            "Second quadrant (90°-180°),        90",
            "Third quadrant (180°-270°),        180",
            "Fourth quadrant (270°-360°),       270"
    })
    void standardDisplacementDifferentDirections(String description, double angle) {
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
        double[] angles = {angle, angle + 25, angle + 45, angle + 70, angle + 90};
        for (double cumulativeAngle : angles) {
            MyVector2D rotatedVector = DISPLACEMENT_STANDARD_VECTOR.rotateCounterClockwise(cumulativeAngle);

            sut.translate(rotatedVector.getDx(), rotatedVector.getDy());

            assertThatCircle(sut)
                    .hasRadius(RADIUS_STANDARD)
                    .hasArea(AREA_STANDARD);
        }
    }

    // ------ Перемещения с разным масштабом ------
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
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);
        MyBoundingBox2D bboxBefore = sut.getBoundingBox();
        MyVector2D scaledVector = DISPLACEMENT_STANDARD_VECTOR.scale(scale);

        sut.translate(scaledVector.getDx(), scaledVector.getDy());

        assertThatCircle(sut)
                .hasRadius(RADIUS_STANDARD)
                .hasArea(AREA_STANDARD)
                .boundingBoxSizeUnchanged(bboxBefore)
                .hasCenter(scaledVector.getDx(), scaledVector.getDy());
    }

    // ------ Вхождение точки (внутри и на границе) ------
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
            "On primitive boundary - Northeast diagonal,        3.5355339059327378, 3.5355339059327378"
    })
    void pointContainmentInsideAndOnBoundary(String description, double x, double y) {
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);

        assertThatCircle(sut).containsPoint(x, y);
    }

    // ------ Вхождение точки (снаружи) ------
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Outside primitive - far from bbox - East,          5.5,     0.0",
            "Outside primitive - far from bbox - North,         0.0,     5.5",
            "Outside primitive - close to North side,           0.0,     5.1",
            "Outside primitive - close to NE corner,            3.6,     3.6"
    })
    void pointContainmentOutsidePrimitive(String description, double x, double y) {
        MyCircle sut = new MyCircle(CENTER_STANDARD, RADIUS_STANDARD);

        assertThatCircle(sut).doesNotContainPoint(x, y);
    }
}