import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import my_2D_space.MyDimension2D;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive unit tests for MyBoundingBox2D using best practices:
 * - @ParameterizedTest with @CsvSource for data-driven testing
 * - AssertJ for fluent, expressive assertions
 * - SUD (System Under Test) naming convention
 * - Tests IMMUTABLE bounding box (axis-aligned rectangle)
 * - Tests using static COMPARATOR and ToleranceDoubleComparator
 * - Constraint: left < right, bottom < top
 */
public class MyBoundingBox2DTest {

    // ============ Constructor Tests - Coordinates ============
    @ParameterizedTest(name = "Constructor(left,top,right,bottom): ({0},{1},{2},{3})")
    @CsvSource({
        "0, 10, 10, 0",
        "5, 15, 15, 5",
        "-10, 10, 10, -10",
        "0.5, 10.5, 10.5, 0.5"
    })
    void constructorWithValidCoordinates(double left, double top, double right, double bottom) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        assertThat(bbox.getLeft()).isCloseTo(left, within(0.0001));
        assertThat(bbox.getTop()).isCloseTo(top, within(0.0001));
        assertThat(bbox.getRight()).isCloseTo(right, within(0.0001));
        assertThat(bbox.getBottom()).isCloseTo(bottom, within(0.0001));
    }

    @ParameterizedTest(name = "Constructor invalid: left={0} >= right={1}")
    @CsvSource({
        "10, 10, 10, 0",
        "15, 5, 5, 0",
        "5, 5, 5, 5"
    })
    void constructorThrowsExceptionInvalidLeftRight(double left, double top,
                                                   double right, double bottom) {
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
    void constructorThrowsExceptionInvalidBottomTop(double left, double top,
                                                   double right, double bottom) {
        assertThatThrownBy(() -> new MyBoundingBox2D(left, top, right, bottom))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid bounding box");
    }

    // ============ Constructor Tests - Points ============
    @ParameterizedTest(name = "Constructor(topLeft,rightBottom): ({0},{1}) -> ({2},{3})")
    @CsvSource({
        "0, 10, 10, 0",
        "-5, 15, 15, -5",
        "5.5, 10.5, 15.5, 0.5"
    })
    void constructorWithPoints(double leftX, double topY, double rightX, double bottomY) {
        MyPoint2D topLeft = new MyPoint2D(leftX, topY);
        MyPoint2D rightBottom = new MyPoint2D(rightX, bottomY);
        MyBoundingBox2D bbox = new MyBoundingBox2D(topLeft, rightBottom);
        assertThat(bbox.getLeft()).isCloseTo(leftX, within(0.0001));
        assertThat(bbox.getTop()).isCloseTo(topY, within(0.0001));
        assertThat(bbox.getRight()).isCloseTo(rightX, within(0.0001));
        assertThat(bbox.getBottom()).isCloseTo(bottomY, within(0.0001));
    }

    // ============ Constructor Tests - TopLeft + Dimensions ============
    @ParameterizedTest(name = "Constructor(topLeft,width,height): ({0},{1}) + ({2}x{3})")
    @CsvSource({
        "0, 10, 10, 10",
        "5, 15, 10, 10",
        "-5, 10, 20, 20",
        "0.5, 10.5, 10, 10"
    })
    void constructorWithTopLeftAndDimensions(double leftX, double topY,
                                            double width, double height) {
        MyPoint2D topLeft = new MyPoint2D(leftX, topY);
        MyBoundingBox2D bbox = new MyBoundingBox2D(topLeft, width, height);
        assertThat(bbox.getLeft()).isCloseTo(leftX, within(0.0001));
        assertThat(bbox.getTop()).isCloseTo(topY, within(0.0001));
        assertThat(bbox.getRight()).isCloseTo(leftX + width, within(0.0001));
        assertThat(bbox.getBottom()).isCloseTo(topY - height, within(0.0001));
    }

    @ParameterizedTest(name = "Constructor(topLeft,dimensions): ({0},{1}) + size({2}x{3})")
    @CsvSource({
        "0, 10, 10, 10",
        "5, 15, 10, 10",
        "-5, 10, 20, 20"
    })
    void constructorWithTopLeftAndDimensionObject(double leftX, double topY,
                                                 double width, double height) {
        MyPoint2D topLeft = new MyPoint2D(leftX, topY);
        MyDimension2D dims = new MyDimension2D(width, height);
        MyBoundingBox2D bbox = new MyBoundingBox2D(topLeft, dims);
        assertThat(bbox.getWidth()).isCloseTo(width, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(height, within(0.0001));
    }

    // ============ Getter Tests ============
    @ParameterizedTest(name = "Getters: bbox({0},{1},{2},{3})")
    @CsvSource({
        "0, 10, 10, 0",
        "-10, 20, 10, -20",
        "5.5, 15.5, 15.5, 5.5"
    })
    void gettersReturnCorrectValues(double left, double top, double right, double bottom) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        assertThat(bbox.getLeft()).isCloseTo(left, within(0.0001));
        assertThat(bbox.getTop()).isCloseTo(top, within(0.0001));
        assertThat(bbox.getRight()).isCloseTo(right, within(0.0001));
        assertThat(bbox.getBottom()).isCloseTo(bottom, within(0.0001));
    }

    @ParameterizedTest(name = "Width/Height: ({0},{1},{2},{3}) -> w={4}, h={5}")
    @CsvSource({
        "0, 10, 10, 0, 10, 10",
        "5, 20, 15, 0, 10, 20",
        "-10, 10, 10, -10, 20, 20"
    })
    void widthAndHeightCalculations(double left, double top, double right, double bottom,
                                   double expectedW, double expectedH) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        assertThat(bbox.getWidth()).isCloseTo(expectedW, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(expectedH, within(0.0001));
    }

    // ============ IsValid Static Method Tests ============
    @ParameterizedTest(name = "isValid: ({0},{1},{2},{3}) = {4}")
    @CsvSource({
        "0, 10, 10, 0, true",
        "10, 10, 10, 0, false",
        "0, 10, 0, 0, false",
        "-10, 10, 10, -10, true",
        "5.5, 15.5, 15.5, 5.5, true"
    })
    void isValidStaticMethod(double left, double top, double right, double bottom,
                            boolean expected) {
        boolean result = MyBoundingBox2D.isValid(left, top, right, bottom);
        assertThat(result).isEqualTo(expected);
    }

    // ============ Contains Point Tests ============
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
        MyPoint2D point = new MyPoint2D(pointX, pointY);
        assertThat(bbox.contains(point)).isEqualTo(expected);
    }

    @Test
    void containsNullPoint() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        Assertions.assertThrows(IllegalArgumentException.class, ()-> bbox.contains(null));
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
        MyPoint2D point = new MyPoint2D(pointX, pointY);
        assertThat(bbox.contains(point)).isEqualTo(expected);
    }

    // ============ Intersects Tests ============
    @ParameterizedTest(name = "Intersects: bbox1(0,10,10,0) with bbox2({0},{1},{2},{3}) = {4}")
    @CsvSource({
        "0, 10, 10, 0, true",
        "5, 12, 15, 2, true",
        "12, 10, 20, 0, false",
        "-10, 5, 5, -5, true",
        "-10, 5, -5, -5, false"
    })
    void intersectsWithVariousBbox(double left2, double top2, double right2, double bottom2,
                                  boolean expected) {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(left2, top2, right2, bottom2);
        assertThat(bbox1.intersects(bbox2)).isEqualTo(expected);
    }

    @Test
    void intersectsWithNullBbox() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        Assertions.assertThrows(IllegalArgumentException.class, ()-> bbox.intersects(null));
    }

    @Test
    void intersectsSymmetric() {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(5, 12, 15, 2);
        assertThat(bbox1.intersects(bbox2)).isEqualTo(bbox2.intersects(bbox1));
    }

    // ============ Translate Tests (double, double) ============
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
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        MyBoundingBox2D translated = bbox.translate(dx, dy);
        assertThat(translated.getLeft()).isCloseTo(expL, within(0.0001));
        assertThat(translated.getTop()).isCloseTo(expT, within(0.0001));
        assertThat(translated.getRight()).isCloseTo(expR, within(0.0001));
        assertThat(translated.getBottom()).isCloseTo(expB, within(0.0001));
    }

    @Test
    void translateReturnsNewInstance() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D translated = bbox.translate(5, 5);
        assertThat(translated).isNotSameAs(bbox);
        assertThat(bbox.getLeft()).isCloseTo(0, within(0.0001));
    }

    // ============ Translate by Vector Tests ============
    @ParameterizedTest(name = "Translate by Vector: bbox({0},{1},{2},{3}) + MyVector2D({4},{5})")
    @CsvSource({
        "0, 10, 10, 0, 5, 5",
        "0, 10, 10, 0, -5, -5",
        "5, 15, 15, 5, 0, 0"
    })
    void translateByVector(double left, double top, double right, double bottom,
                          double vx, double vy) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        MyVector2D vector = new MyVector2D(vx, vy);
        MyBoundingBox2D translated1 = bbox.translate(vx, vy);
        MyBoundingBox2D translated2 = bbox.translate(vector);
        assertThat(translated1.getLeft()).isCloseTo(translated2.getLeft(), within(0.0001));
        assertThat(translated1.getTop()).isCloseTo(translated2.getTop(), within(0.0001));
    }

    @Test
    void translateByVectorThrowsNPEWithNull() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        assertThatThrownBy(() -> bbox.translate(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Vector cannot be null");
    }

    // ============ Scale From Center Tests ============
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
        MyPoint2D originalCenter = bbox.getCenter();
        MyPoint2D scaledCenter = scaled.getCenter();
        assertThat(originalCenter.distanceTo(scaledCenter)).isCloseTo(0, within(0.0001));
    }

    @Test
    void scaleFromCenterReturnsNewInstance() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D scaled = bbox.scaleFromCenter(2, 2);
        assertThat(scaled).isNotSameAs(bbox);
        assertThat(bbox.getWidth()).isCloseTo(10, within(0.0001));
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

    // ============ ExpandBy Vector Tests ============
    @ParameterizedTest(name = "ExpandBy: bbox({0},{1},{2},{3}) + MyVector2D({4},{5})")
    @CsvSource({
        "0, 10, 10, 0, 1, 1",
        "0, 10, 10, 0, -1, -1",
        "5, 15, 15, 5, 0, 0"
    })
    void expandByVector(double left, double top, double right, double bottom,
                       double vx, double vy) {
        MyBoundingBox2D bbox = new MyBoundingBox2D(left, top, right, bottom);
        MyVector2D vector = new MyVector2D(vx, vy);
        MyBoundingBox2D expanded = bbox.expandBy(vector);
        assertThat(expanded.getLeft()).isCloseTo(left - vx, within(0.0001));
        assertThat(expanded.getRight()).isCloseTo(right + vx, within(0.0001));
        assertThat(expanded.getTop()).isCloseTo(top + vy, within(0.0001));
        assertThat(expanded.getBottom()).isCloseTo(bottom - vy, within(0.0001));
    }

    @Test
    void expandByThrowsNPEWithNull() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        assertThatThrownBy(() -> bbox.expandBy(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Vector cannot be null");
    }

    // ============ DistanceToBoundary Tests ============
    @ParameterizedTest(name = "DistanceToBoundary: point({0},{1}) in bbox(0,10,10,0) = {2}")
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
        MyPoint2D point = new MyPoint2D(pointX, pointY);
        double distance = bbox.distanceToBoundary(point);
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

    // ============ Equals Tests ============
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
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        assertThat(bbox).isNotEqualTo(null);
    }

    @Test
    void equalsWithDifferentClass() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        Object other = "0,10,10,0";
        assertThat(bbox).isNotEqualTo(other);
    }

    // ============ Comparator Tests ============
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
            assertThat(bbox1)
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(bbox2);
        } else {
            assertThat(bbox1)
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isNotEqualTo(bbox2);
        }
    }

    @Test
    void comparatorNullHandling() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        assertThat(MyBoundingBox2D.COMPARATOR.compare(bbox, null)).isPositive();
        assertThat(MyBoundingBox2D.COMPARATOR.compare(null, bbox)).isNegative();
        assertThat(MyBoundingBox2D.COMPARATOR.compare(null, null)).isZero();
    }

    // ============ ToString Tests ============
    @Test
    void toStringFormat() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0.5, 10.5, 10.5, 0.5);
        String str = bbox.toString();
        assertThat(str).contains("MyBoundingBox2D");
        assertThat(str).contains("0,50");
        assertThat(str).contains("10,50");
    }

    // ============ Integration Tests ============
    @Test
    void immutabilityAndIndependence() {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(0, 10, 10, 0);
        assertThat(bbox1).isNotSameAs(bbox2);
        assertThat(bbox1).isEqualTo(bbox2);
    }

    @Test
    void getSize() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyDimension2D size = bbox.getSize();
        assertThat(size.getWidth()).isCloseTo(10, within(0.0001));
        assertThat(size.getHeight()).isCloseTo(10, within(0.0001));
    }

    @Test
    void negativeCoordinates() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(-10, 10, 10, -10);
        assertThat(bbox.getLeft()).isCloseTo(-10, within(0.0001));
        assertThat(bbox.getRight()).isCloseTo(10, within(0.0001));
        assertThat(bbox.getBottom()).isCloseTo(-10, within(0.0001));
        assertThat(bbox.getTop()).isCloseTo(10, within(0.0001));
        assertThat(bbox.getWidth()).isCloseTo(20, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(20, within(0.0001));
    }

    @Test
    void getCenter() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyPoint2D center = bbox.getCenter();
        assertThat(center.getX()).isCloseTo(5, within(0.0001));
        assertThat(center.getY()).isCloseTo(5, within(0.0001));
    }

    @Test
    void translateAndContains() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyPoint2D point = new MyPoint2D(4, 4);
        assertThat(bbox.contains(point)).isTrue();
        MyBoundingBox2D translated = bbox.translate(5, 5);
        assertThat(translated.contains(point)).isFalse();
    }

    @Test
    void scaleAndDimensions() {
        MyBoundingBox2D bbox = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D scaled = bbox.scaleFromCenter(2, 2);
        assertThat(scaled.getWidth()).isCloseTo(20, within(0.0001));
        assertThat(scaled.getHeight()).isCloseTo(20, within(0.0001));
    }

    @Test
    void translateAndIntersects() {
        MyBoundingBox2D bbox1 = new MyBoundingBox2D(0, 10, 10, 0);
        MyBoundingBox2D bbox2 = new MyBoundingBox2D(12, 10, 20, 0);
        assertThat(bbox1.intersects(bbox2)).isFalse();
        MyBoundingBox2D bbox2Translated = bbox2.translate(-3, 0);
        assertThat(bbox1.intersects(bbox2Translated)).isTrue();
    }
}
