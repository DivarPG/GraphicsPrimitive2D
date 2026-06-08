package geometry;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import my_2D_space.MyDimension2D;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static geometry.assertions.BoundingBoxAssert.assertThatBbox;
import static geometry.assertions.PointAssert.assertThatPoint;
import static geometry.assertions.DimensionAssert.assertThatDimension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

public class MyBoundingBox2DTest {

    // ------ Конструкторы по координатам ------
    @ParameterizedTest(name = "Constructor(left,top,right,bottom): ({0},{1},{2},{3})")
    @CsvSource({
            "0, 10, 10, 0",
            "5, 15, 15, 5",
            "-10, 10, 10, -10",
            "0.5, 10.5, 10.5, 0.5"
    })
    void constructorWithValidCoordinates(double left, double top, double right, double bottom) {

        assertThatBbox(new MyBoundingBox2D(left, top, right, bottom))
                .hasLeft(left)
                .hasTop(top)
                .hasRight(right)
                .hasBottom(bottom);
    }

    @ParameterizedTest(name = "Constructor invalid: left={0} >= right={1}")
    @CsvSource({
            "10, 10, 10, 0",
            "15, 5, 5, 0",
            "5, 5, 5, 5"
    })
    void constructorThrowsExceptionInvalidLeftRight(double left, double top, double right, double bottom) {

        assertThatThrownBy(() -> new MyBoundingBox2D(left, top, right, bottom))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid bounding box");
    }

    @ParameterizedTest(name = "Constructor invalid: bottom={0} >= top={1}")
    @CsvSource({
            "0, 5, 10, 5",
            "0, 0, 10, 0",
            "5, 5, 15, 10"
    })
    void constructorThrowsExceptionInvalidBottomTop(double left, double top, double right, double bottom) {

        assertThatThrownBy(() -> new MyBoundingBox2D(left, top, right, bottom))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid bounding box");
    }

    // ------ Конструктор по точкам ------
    @ParameterizedTest(name = "Constructor(topLeft,rightBottom): ({0},{1}) -> ({2},{3})")
    @CsvSource({
            "0, 10, 10, 0",
            "-5, 15, 15, -5",
            "5.5, 10.5, 15.5, 0.5"
    })
    void constructorWithPoints(double leftX, double topY, double rightX, double bottomY) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(new MyPoint2D(leftX, topY), new MyPoint2D(rightX, bottomY));

        assertThatBbox(bbox)
                .hasLeft(leftX)
                .hasTop(topY)
                .hasRight(rightX)
                .hasBottom(bottomY);
    }

    // ------ Конструктор по leftTop + width/height ------
    @ParameterizedTest(name = "Constructor(topLeft,width,height): ({0},{1}) + ({2}x{3})")
    @CsvSource({
            "0, 10, 10, 10",
            "5, 15, 10, 10",
            "-5, 10, 20, 20",
            "0.5, 10.5, 10, 10"
    })
    void constructorWithTopLeftAndDimensions(double leftX, double topY, double width, double height) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(new MyPoint2D(leftX, topY), width, height);

        assertThatBbox(bbox)
                .hasLeft(leftX)
                .hasTop(topY)
                .hasRight(leftX + width)
                .hasBottom(topY - height);
    }

    @ParameterizedTest(name = "Constructor(topLeft,dimensions): ({0},{1}) + size({2}x{3})")
    @CsvSource({
            "0, 10, 10, 10",
            "5, 15, 10, 10",
            "-5, 10, 20, 20"
    })
    void constructorWithTopLeftAndDimensionObject(double leftX, double topY, double width, double height) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(new MyPoint2D(leftX, topY), new MyDimension2D(width, height));

        assertThatBbox(bbox)
                .hasWidth(width)
                .hasHeight(height);
    }

    // ------ Геттеры ------
    @ParameterizedTest(name = "Getters: bbox({0},{1},{2},{3})")
    @CsvSource({
            "0, 10, 10, 0",
            "-10, 20, 10, -20",
            "5.5, 15.5, 15.5, 5.5"
    })
    void gettersReturnCorrectValues(double left, double top, double right, double bottom) {

        assertThatBbox(new MyBoundingBox2D(left, top, right, bottom))
                .hasLeft(left)
                .hasTop(top)
                .hasRight(right)
                .hasBottom(bottom);
    }

    @ParameterizedTest(name = "Width/Height: ({0},{1},{2},{3}) -> w={4}, h={5}")
    @CsvSource({
            "0, 10, 10, 0, 10, 10",
            "5, 20, 15, 0, 10, 20",
            "-10, 10, 10, -10, 20, 20"
    })
    void widthAndHeightCalculations(double left, double top, double right, double bottom, double expectedW, double expectedH) {

        assertThatBbox(new MyBoundingBox2D(left, top, right, bottom))
                .hasWidth(expectedW)
                .hasHeight(expectedH);
    }

    // ------ isValid() ------
    @ParameterizedTest(name = "isValid: ({0},{1},{2},{3}) = {4}")
    @CsvSource({
            "0, 10, 10, 0, true",
            "10, 10, 10, 0, false",
            "0, 10, 0, 0, false",
            "-10, 10, 10, -10, true",
            "5.5, 15.5, 15.5, 5.5, true"
    })
    void isValidStaticMethod(double left, double top, double right, double bottom, boolean expected) {
        boolean result = MyBoundingBox2D.isValid(left, top, right, bottom);

        assertThat(result).isEqualTo(expected);
    }

    // ------ contains ------
    @ParameterizedTest(name = "Contains: point({0},{1}) in bbox(0,10,10,0) = {2}")
    @CsvSource({
            "5, 5, true",
            "0, 10, true",
            "10, 0, true",
            "0, 0, true",
            "11, 5, false",
            "-1, 5, false",
            "5, 11, false",
            "5, -1, false",
            "11, 11, false"
    })
    void pointContainmentStandardBbox(double pointX, double pointY, boolean expected) {

        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);

        if (expected) {
            assertThatBbox(bbox).containsPoint(new MyPoint2D(pointX, pointY));
        } else {
            assertThatBbox(bbox).doesNotContainPoint(new MyPoint2D(pointX, pointY));
        }
    }

    @Test
    void containsNullPoint() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);

        assertThatThrownBy(() -> bbox.contains(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest(name = "Contains various bbox: bbox({0},{1},{2},{3})")
    @CsvSource({
            "-10, 10, 10, -10, 0, 0, true",
            "-10, 10, 10, -10, 11, 0, false",
            "-10, 10, 10, -10, -11, 0, false"
    })
    void pointContainmentVariousBbox(double left, double top, double right, double bottom,
                                     double pointX, double pointY, boolean expected) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        if (expected) {
            assertThatBbox(bbox).containsPoint(new MyPoint2D(pointX, pointY));
        } else {
            assertThatBbox(bbox).doesNotContainPoint(new MyPoint2D(pointX, pointY));
        }
    }

    // ------ intersects ------
    @ParameterizedTest(name = "Intersects: bbox1(0,10,10,0) with bbox2({0},{1},{2},{3}) = {4}")
    @CsvSource({
            "0, 10, 10, 0, true",
            "5, 12, 15, 2, true",
            "12, 10, 20, 0, false",
            "-10, 5, 5, -5, true",
            "-10, 5, -5, -5, false"
    })
    void intersectsWithVariousBbox(double left2, double top2, double right2, double bottom2, boolean expected) {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(left2, top2, right2, bottom2);

        if (expected) {
            assertThatBbox(bbox1).isIntersectingWith(bbox2);
        } else {
            assertThatBbox(bbox1).isNotIntersectingWith(bbox2);
        }
    }

    @Test
    void intersectsWithNullBbox() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        assertThatThrownBy(() -> bbox.intersects(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void intersectsSymmetric() {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(5, 12, 15, 2);

        assertThat(bbox1.intersects(bbox2)).isEqualTo(bbox2.intersects(bbox1));
    }

    // ------ translate ------
    @ParameterizedTest(name = "Translate: bbox({0},{1},{2},{3}) by ({4},{5}) = ({6},{7},{8},{9})")
    @CsvSource({
            "0, 10, 10, 0, 5, 5, 5, 15, 15, 5",
            "0, 10, 10, 0, -5, -5, -5, 5, 5, -5",
            "0, 10, 10, 0, 0, 0, 0, 10, 10, 0",
            "5, 15, 15, 5, -5, -10, 0, 5, 10, -5"
    })
    void translateByCoordinates(double left, double top, double right, double bottom,
                                double dx, double dy,
                                double expL, double expT, double expR, double expB) {

        MyBoundingBox2D translated = new MyBoundingBox2D(left, top, right, bottom).translate(dx, dy);

        assertThatBbox(translated)
                .hasLeft(expL)
                .hasTop(expT)
                .hasRight(expR)
                .hasBottom(expB);
    }

    @Test
    void translateReturnsNewInstance() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D translated = bbox.translate(5, 5);

        assertThat(translated).isNotSameAs(bbox);
        assertThatBbox(bbox).hasLeft(0);
    }

    @ParameterizedTest(name = "Translate by Vector: bbox({0},{1},{2},{3}) + MyVector2D({4},{5})")
    @CsvSource({
            "0, 10, 10, 0, 5, 5",
            "0, 10, 10, 0, -5, -5",
            "5, 15, 15, 5, 0, 0"
    })
    void translateByVector(double left, double top, double right, double bottom,
                           double vx, double vy) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        MyBoundingBox2D tr1 = bbox.translate(vx, vy);

        MyBoundingBox2D tr2 = bbox.translate(new MyVector2D(vx, vy));

        assertThatBbox(tr1).hasLeft(tr2.getLeft()).hasTop(tr2.getTop());
    }

    @Test
    void translateByVectorThrowsNPEWithNull() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);

        assertThatThrownBy(() -> bbox.translate(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Vector cannot be null");
    }

    // ------ scaleFromCenter ------
    @ParameterizedTest(name = "ScaleFromCenter: bbox({0},{1},{2},{3}) scale({4},{5})")
    @CsvSource({
            "0, 10, 10, 0, 2, 2",
            "0, 10, 10, 0, 0.5, 0.5",
            "-10, 10, 10, -10, 1, 1"
    })
    void scaleFromCenter(double left, double top, double right, double bottom,
                         double scaleX, double scaleY) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        MyBoundingBox2D scaled = bbox.scaleFromCenter(scaleX, scaleY);

        assertThatPoint(bbox.getCenter()).isCloseTo(scaled.getCenter());
    }

    @Test
    void scaleFromCenterReturnsNewInstance() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D scaled = bbox.scaleFromCenter(2, 2);

        assertThat(scaled).isNotSameAs(bbox);
        assertThatBbox(bbox).hasWidth(10);
    }

    @ParameterizedTest(name = "ScaleFromCenter invalid scale: scaleX={0}, scaleY={1}")
    @CsvSource({
            "0, 1",
            "-1, 1",
            "1, 0"
    })
    void scaleFromCenterThrowsExceptionInvalidScale(double scaleX, double scaleY) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        assertThatThrownBy(() -> bbox.scaleFromCenter(scaleX, scaleY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Scale factors must be positive");
    }

    // ------ expandBy ------
    @ParameterizedTest(name = "ExpandBy: bbox({0},{1},{2},{3}) + MyVector2D({4},{5})")
    @CsvSource({
            "0, 10, 10, 0, 1, 1",
            "0, 10, 10, 0, -1, -1",
            "5, 15, 15, 5, 0, 0"
    })
    void expandByVector(double left, double top, double right, double bottom,
                        double vx, double vy) {
        MyBoundingBox2D expanded = new MyBoundingBox2D(left, top, right, bottom)
                .expandBy(new MyVector2D(vx, vy));

        assertThatBbox(expanded)
                .hasLeft(left - vx)
                .hasRight(right + vx)
                .hasTop(top + vy)
                .hasBottom(bottom - vy);
    }

    @Test
    void expandByThrowsNPEWithNull() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        assertThatThrownBy(() -> bbox.expandBy(null))

                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Vector cannot be null");
    }

    // ------ distanceToBoundary ------
    @ParameterizedTest(name = "DistanceToBoundary: point({0},{1}) in bbox(0,10,10,0)")
    @CsvSource({
            "5, 5, -5",
            "0, 5, -0",
            "10, 5, -0",
            "5, 0, -0",
            "5, 10, -0",
            "11, 5, 1",
            "-1, 5, 1",
            "5, 11, 1",
            "5, -1, 1"
    })
    void distanceToBoundary(double pointX, double pointY, double expectedSign) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);

        double distance = bbox.distanceToBoundary(new MyPoint2D(pointX, pointY));

        if (expectedSign >= 0) {
            assertThat(distance).isGreaterThanOrEqualTo(0);
        } else {
            assertThat(distance).isLessThan(0);
        }
    }

    @Test
    void distanceToBoundaryThrowsNPEWithNull() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);

        assertThatThrownBy(() -> bbox.distanceToBoundary(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Point cannot be null");
    }

    // ------ equals ------
    @ParameterizedTest(name = "Equals: bbox1({0},{1},{2},{3}) vs bbox2({4},{5},{6},{7}) = {8}")
    @CsvSource({
            "0, 10, 10, 0, 0, 10, 10, 0, true",
            "0, 10, 10, 0, 0.0, 10.0, 10.0, 0.0, true",
            "0, 10, 10, 0, 5, 10, 10, 0, false",
            "0, 10, 10, 0, 0, 15, 10, 0, false"
    })
    void equalsComparison(double l1, double t1, double r1, double b1,
                          double l2, double t2, double r2, double b2, boolean expected) {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(l1, t1, r1, b1);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(l2, t2, r2, b2);

        if (expected) {
            assertThat(bbox1).isEqualTo(bbox2);
        } else {
            assertThat(bbox1).isNotEqualTo(bbox2);
        }
    }

    @Test
    void equalsWithNull() {
        assertThat(new MyBoundingBox2D(0, 10, 10, 0)).isNotEqualTo(null);
    }

    @Test
    void equalsWithDifferentClass() {
        assertThat(new MyBoundingBox2D(0, 10, 10, 0)).isNotEqualTo("0,10,10,0");
    }

    // ------ comparator ------
    @ParameterizedTest(name = "Comparator: bbox1({0},{1},{2},{3}) vs bbox2({4},{5},{6},{7}) = {8}")
    @CsvSource({
            "0, 10, 10, 0, 0, 10, 10, 0, true",
            "0, 10, 10, 0, 5, 10, 10, 0, false",
            "5, 10, 10, 0, 0, 10, 10, 0, false"
    })
    void comparatorEquality(double l1, double t1, double r1, double b1,
                            double l2, double t2, double r2, double b2, boolean expected) {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(l1, t1, r1, b1);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(l2, t2, r2, b2);

        if (expected) {
            assertThatBbox(bbox1).isCloseTo(bbox2);
        } else {
            assertThatBbox(bbox1).isNotCloseTo(bbox2);
        }
    }

    @Test
    void comparatorNullHandling() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);

        assertThat(MyBoundingBox2D.COMPARATOR.compare(bbox, null)).isPositive();
        assertThat(MyBoundingBox2D.COMPARATOR.compare(null, bbox)).isNegative();
        assertThat(MyBoundingBox2D.COMPARATOR.compare(null, null)).isZero();
    }

    // ------ toString ------
    @Test
    void toStringFormat() {
        String str = new MyBoundingBox2D(0.5, 10.5, 10.5, 0.5).toString();
        assertThat(str).contains("MyBoundingBox2D", "0,50", "10,50");
    }

    // ------ Интеграционные тесты ------
    @Test
    void immutabilityAndIndependence() {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(0, 10, 10, 0);

        assertThat(bbox1).isNotSameAs(bbox2).isEqualTo(bbox2);
    }

    @Test
    void getSize() {
        MyDimension2D size = new MyBoundingBox2D(0, 10, 10, 0).getSize();

        assertThatDimension(size).hasWidth(10).hasHeight(10);
    }

    @Test
    void negativeCoordinates() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(-10, 10, 10, -10);

        assertThatBbox(bbox)
                .hasLeft(-10)
                .hasRight(10)
                .hasBottom(-10)
                .hasTop(10)
                .hasDimensions(20, 20);
    }

    @Test
    void getCenter() {
        assertThatPoint(new MyBoundingBox2D(0, 10, 10, 0).getCenter())
                .isCloseTo(new MyPoint2D(5, 5));
    }

    @Test
    void translateAndContains() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyPoint2D point = new MyPoint2D(4, 4);

        assertThatBbox(bbox).containsPoint(point);
        assertThatBbox(bbox.translate(5, 5)).doesNotContainPoint(point);
    }

    @Test
    void scaleAndDimensions() {
        assertThatBbox(new MyBoundingBox2D(0, 10, 10, 0).scaleFromCenter(2, 2))
                .hasDimensions(20, 20);
    }

    @Test
    void translateAndIntersects() {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(12, 10, 20, 0);

        assertThatBbox(bbox1).isNotIntersectingWith(bbox2);
        assertThatBbox(bbox1).isIntersectingWith(bbox2.translate(-3, 0));
    }
}