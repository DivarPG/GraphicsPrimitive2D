import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive unit tests for MyPoint2D using best practices:
 * - @ParameterizedTest with @CsvSource for data-driven testing
 * - AssertJ for fluent, expressive assertions
 * - SUD (System Under Test) naming convention
 * - Tests IMMUTABLE point - all operations return new instances
 * - Tests using ToleranceDoubleComparator for equality
 */
public class MyPoint2DTest {

    // ============ Constructor Tests ============
    @ParameterizedTest(name = "Constructor: MyPoint2D({0}, {1})")
    @CsvSource({
        "0, 0",
        "5.5, 10.3",
        "-7.2, -3.8",
        "100.5, 200.7",
        "-100.5, 200.7",
        "0.0001, 0.0002"
    })
    void constructorAndGetters(double x, double y) {
        MyPoint2D point = new MyPoint2D(x, y);
        assertThat(point.getX()).isCloseTo(x, within(0.0001));
        assertThat(point.getY()).isCloseTo(y, within(0.0001));
    }

    // ============ Distance Tests ============
    @ParameterizedTest(name = "Distance: p1=({0},{1}) p2=({2},{3}) expected={4}")
    @CsvSource({
        "0, 0, 10, 0, 10",
        "0, 0, 0, 10, 10",
        "0, 0, 3, 4, 5",
        "5, 10, 5, 10, 0",
        "-3, -4, 0, 0, 5",
        "2, 3, 5, 7, 5",
        "1, 1, 4, 5, 5",
        "-1, -1, -1, -1, 0",
        "0, 0, 1, 1, 1.414"
    })
    void distanceTo(double x1, double y1, double x2, double y2, double expectedDistance) {
        MyPoint2D p1 = new MyPoint2D(x1, y1);
        MyPoint2D p2 = new MyPoint2D(x2, y2);
        assertThat(p1.distanceTo(p2)).isCloseTo(expectedDistance, within(0.01));
    }

    @Test
    void distanceToSymmetric() {
        MyPoint2D p1 = new MyPoint2D(2, 3);
        MyPoint2D p2 = new MyPoint2D(5, 7);
        double dist1to2 = p1.distanceTo(p2);
        double dist2to1 = p2.distanceTo(p1);
        assertThat(dist1to2).isCloseTo(dist2to1, within(0.0001));
    }

    @Test
    void distanceToThrowsNPEWithNull() {
        MyPoint2D p1 = new MyPoint2D(5, 10);
        assertThatThrownBy(() -> p1.distanceTo(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Other point cannot be null");
    }

    @ParameterizedTest(name = "Distance various sizes: p1=({0},{1}) p2=({2},{3})")
    @CsvSource({
        "0, 0, 3, 4",
        "1000, 2000, 1000, 2000",
        "0.0001, 0.0002, 0.0003, 0.0004",
        "-1000, -2000, -1000, -2000"
    })
    void distanceToVariousSizes(double x1, double y1, double x2, double y2) {
        MyPoint2D p1 = new MyPoint2D(x1, y1);
        MyPoint2D p2 = new MyPoint2D(x2, y2);
        double distance = p1.distanceTo(p2);
        assertThat(distance).isGreaterThanOrEqualTo(0);
    }

    // ============ Translate Tests (Returns New Instance) ============
    @ParameterizedTest(name = "Translate: ({0},{1}) by ({2},{3}) -> ({4},{5})")
    @CsvSource({
        "0, 0, 5, 10, 5, 10",
        "5, 10, -5, -10, 0, 0",
        "5, 10, 0, 0, 5, 10",
        "-10, -20, 10, 20, 0, 0",
        "1.5, 2.5, 3.5, 4.5, 5, 7",
        "0, 0, -5, -10, -5, -10"
    })
    void translate(double origX, double origY, double deltaX, double deltaY,
                   double expectedX, double expectedY) {
        MyPoint2D original = new MyPoint2D(origX, origY);
        MyPoint2D translated = original.translate(deltaX, deltaY);
        assertThat(translated.getX()).isCloseTo(expectedX, within(0.0001));
        assertThat(translated.getY()).isCloseTo(expectedY, within(0.0001));
    }

    @Test
    void translateReturnedNewInstance() {
        MyPoint2D original = new MyPoint2D(5, 10);
        MyPoint2D translated = original.translate(5, 10);
        assertThat(translated).isNotSameAs(original);
        assertThat(original.getX()).isCloseTo(5, within(0.0001));
        assertThat(original.getY()).isCloseTo(10, within(0.0001));
    }

    @Test
    void translateImmutability() {
        MyPoint2D original = new MyPoint2D(5, 10);
        MyPoint2D translated = original.translate(5, 10);
        // Original should not be changed
        assertThat(original.getX()).isCloseTo(5, within(0.0001));
        assertThat(original.getY()).isCloseTo(10, within(0.0001));
        // Translated is new point
        assertThat(translated.getX()).isCloseTo(10, within(0.0001));
        assertThat(translated.getY()).isCloseTo(20, within(0.0001));
    }

    @ParameterizedTest(name = "Translate chain: origin -> translate1 -> translate2")
    @CsvSource({
        "0, 0, 5, 5, 5, 5, 10, 10",
        "1, 2, 3, 4, 5, 6, 9, 12"
    })
    void translateChain(double origX, double origY,
                        double dx1, double dy1,
                        double dx2, double dy2,
                        double finalX, double finalY) {
        MyPoint2D p0 = new MyPoint2D(origX, origY);
        MyPoint2D p1 = p0.translate(dx1, dy1);
        MyPoint2D p2 = p1.translate(dx2, dy2);
        // Verify immutability of all
        assertThat(p0.getX()).isCloseTo(origX, within(0.0001));
        assertThat(p0.getY()).isCloseTo(origY, within(0.0001));
        assertThat(p2.getX()).isCloseTo(finalX, within(0.0001));
        assertThat(p2.getY()).isCloseTo(finalY, within(0.0001));
    }

    // ============ Translate by Vector Tests ============
    @ParameterizedTest(name = "Translate by Vector: ({0},{1}) + MyVector2D({2},{3}) -> ({4},{5})")
    @CsvSource({
        "0, 0, 5, 10, 5, 10",
        "5, 10, -5, -10, 0, 0",
        "1.5, 2.5, 3.5, 4.5, 5, 7",
        "-10, -20, 10, 20, 0, 0"
    })
    void translateByVector(double origX, double origY, double vx, double vy,
                          double expectedX, double expectedY) {
        MyPoint2D original = new MyPoint2D(origX, origY);
        MyVector2D vector = new MyVector2D(vx, vy);
        MyPoint2D translated = original.translate(vector);
        assertThat(translated.getX()).isCloseTo(expectedX, within(0.0001));
        assertThat(translated.getY()).isCloseTo(expectedY, within(0.0001));
    }

    @Test
    void translateByVectorThrowsNPEWithNull() {
        MyPoint2D p = new MyPoint2D(5, 10);
        assertThatThrownBy(() -> p.translate(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Vector cannot be null");
    }

    @Test
    void translateByVectorEquivalentToCoordinates() {
        MyPoint2D p = new MyPoint2D(2, 3);
        double dx = 5, dy = 7;
        MyVector2D v = new MyVector2D(dx, dy);
        MyPoint2D t1 = p.translate(dx, dy);
        MyPoint2D t2 = p.translate(v);
        assertThat(t1.equalsWithTolerance(t2)).isTrue();
    }

    // ============ VectorTo Tests ============
    @ParameterizedTest(name = "VectorTo: ({0},{1}) -> ({2},{3}) = MyVector2D({4},{5})")
    @CsvSource({
        "0, 0, 5, 10, 5, 10",
        "5, 10, 0, 0, -5, -10",
        "1, 1, 4, 5, 3, 4",
        "-3, -4, 0, 0, 3, 4"
    })
    void vectorTo(double x1, double y1, double x2, double y2, double expectedDx, double expectedDy) {
        MyPoint2D p1 = new MyPoint2D(x1, y1);
        MyPoint2D p2 = new MyPoint2D(x2, y2);
        MyVector2D vector = p1.vectorTo(p2);
        assertThat(vector.getDx()).isCloseTo(expectedDx, within(0.0001));
        assertThat(vector.getDy()).isCloseTo(expectedDy, within(0.0001));
    }

    @Test
    void vectorToThrowsNPEWithNull() {
        MyPoint2D p = new MyPoint2D(5, 10);
        assertThatThrownBy(() -> p.vectorTo(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Target point cannot be null");
    }

    @Test
    void vectorToZeroForSamePoint() {
        MyPoint2D p1 = new MyPoint2D(5, 10);
        MyPoint2D p2 = new MyPoint2D(5, 10);
        MyVector2D vector = p1.vectorTo(p2);
        assertThat(vector.isZero()).isTrue();
    }

    @Test
    void vectorToAndDistanceConsistency() {
        MyPoint2D p1 = new MyPoint2D(0, 0);
        MyPoint2D p2 = new MyPoint2D(3, 4);
        MyVector2D vector = p1.vectorTo(p2);
        double distance = p1.distanceTo(p2);
        assertThat(distance).isCloseTo(vector.getMagnitude(), within(0.0001));
    }

    @Test
    void vectorToInversePair() {
        MyPoint2D p1 = new MyPoint2D(2, 3);
        MyPoint2D p2 = new MyPoint2D(5, 7);
        MyVector2D v1 = p1.vectorTo(p2);
        MyVector2D v2 = p2.vectorTo(p1);
        assertThat(v2.isOppositeDirectionTo(v1)).isTrue();
    }

    // ============ EqualsWithTolerance Tests ============
    @ParameterizedTest(name = "EqualsWithTolerance: p1=({0},{1}) p2=({2},{3}) expected={4}")
    @CsvSource({
        "5, 10, 5, 10, true",
        "5, 10, 5.00000000001, 10, true",
        "0, 0, 0, 0, true",
        "-5, -10, -5, -10, true",
        "5.5, 10.5, 5.5, 10.5, true",
        "5, 10, 5.1, 10, false",
        "5, 10, 5, 10.1, false"
    })
    void equalsWithTolerance(double x1, double y1, double x2, double y2, boolean shouldBeEqual) {
        MyPoint2D p1 = new MyPoint2D(x1, y1);
        MyPoint2D p2 = new MyPoint2D(x2, y2);
        boolean result = p1.equalsWithTolerance(p2);
        assertThat(result).as("EqualsWithTolerance failed").isEqualTo(shouldBeEqual);
    }

    @Test
    void equalsWithToleranceThrowsNPEWithNull() {
        MyPoint2D p1 = new MyPoint2D(5, 10);
        assertThatThrownBy(() -> p1.equalsWithTolerance(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Other point cannot be null");
    }

    // ============ Comparator Tests ============
    @ParameterizedTest(name = "Comparator: p1=({0},{1}) p2=({2},{3}) expected={4}")
    @CsvSource({
        "5, 10, 5, 10, true",
        "0, 0, 0, 0, true",
        "-5, -10, -5, -10, true",
        "5.5, 10.5, 5.5, 10.5, true",
        "5, 10, 6, 10, false",
        "5, 10, 5, 11, false",
        "1, 2, 2, 1, false"
    })
    void comparatorEquality(double x1, double y1, double x2, double y2, boolean shouldBeEqual) {
        MyPoint2D p1 = new MyPoint2D(x1, y1);
        MyPoint2D p2 = new MyPoint2D(x2, y2);
        if (shouldBeEqual) {
            assertThat(p1)
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(p2);
        } else {
            assertThat(p1)
                .usingComparator(MyPoint2D.COMPARATOR)
                .isNotEqualTo(p2);
        }
    }

    @Test
    void comparatorNullHandling() {
        MyPoint2D p1 = new MyPoint2D(5, 10);
        assertThat(MyPoint2D.COMPARATOR.compare(p1, null)).isPositive();
        assertThat(MyPoint2D.COMPARATOR.compare(null, p1)).isNegative();
        assertThat(MyPoint2D.COMPARATOR.compare(null, null)).isZero();
    }

    @ParameterizedTest(name = "Comparator ordering: x1={0} vs x2={1}")
    @CsvSource({
        "1, 2",
        "-5, -3",
        "0, 1",
        "-1, 0"
    })
    void comparatorOrdering(double x1, double x2) {
        MyPoint2D p1 = new MyPoint2D(x1, 0);
        MyPoint2D p2 = new MyPoint2D(x2, 0);
        assertThat(MyPoint2D.COMPARATOR.compare(p1, p2)).isNegative();
        assertThat(MyPoint2D.COMPARATOR.compare(p2, p1)).isPositive();
    }

    // ============ Rotation Tests ============
    @ParameterizedTest(name = "RotateAroundOrigin: ({0},{1}) by {2}°")
    @CsvSource({
        "1, 0, 90",
        "1, 0, 180",
        "1, 0, -90",
        "0, 0, 45"
    })
    void rotateAroundOrigin(double x, double y, double angle) {
        MyPoint2D p = new MyPoint2D(x, y);
        MyPoint2D rotated = p.rotateAroundOrigin(angle);
        MyPoint2D rotatedBack = rotated.rotateAroundOrigin(-angle);
        assertThat(rotatedBack.equalsWithTolerance(p)).isTrue();
    }

    @ParameterizedTest(name = "RotateAround: ({0},{1}) around ({2},{3}) by {4}°")
    @CsvSource({
        "1, 0, 0, 0, 90",
        "2, 0, 1, 0, 90",
        "1, 1, 1, 1, 180"
    })
    void rotateAround(double px, double py, double pivotX, double pivotY, double angle) {
        MyPoint2D point = new MyPoint2D(px, py);
        MyPoint2D pivot = new MyPoint2D(pivotX, pivotY);
        MyPoint2D rotated = point.rotateAround(pivot, angle);
        MyPoint2D rotatedBack = rotated.rotateAround(pivot, -angle);
        assertThat(rotatedBack.equalsWithTolerance(point)).isTrue();
    }

    @Test
    void rotateAroundThrowsNPEWithNull() {
        MyPoint2D p = new MyPoint2D(5, 10);
        assertThatThrownBy(() -> p.rotateAround(null, 45))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Pivot point cannot be null");
    }

    // ============ Integration Tests ============
    @Test
    void translateAndDistance() {
        MyPoint2D origin = new MyPoint2D(0, 0);
        MyPoint2D p1 = new MyPoint2D(3, 4);
        MyPoint2D translated = origin.translate(3, 4);
        assertThat(p1.distanceTo(translated)).isCloseTo(0, within(0.0001));
    }

    @Test
    void translateAndEqualsWithTolerance() {
        MyPoint2D p1 = new MyPoint2D(0, 0);
        MyPoint2D p2 = p1.translate(5, 10);
        MyPoint2D p3 = new MyPoint2D(5, 10);
        assertThat(p2.equalsWithTolerance(p3)).isTrue();
    }

    @Test
    void distanceToTranslatedPoint() {
        MyPoint2D p1 = new MyPoint2D(0, 0);
        MyPoint2D p2 = new MyPoint2D(10, 0);
        MyPoint2D p2Translated = p2.translate(5, 5);
        double distance = p1.distanceTo(p2Translated);
        assertThat(distance).isCloseTo(Math.sqrt(225 + 25), within(0.01));
    }

    @Test
    void multipleTranslations() {
        MyPoint2D p1 = new MyPoint2D(0, 0);
        MyPoint2D p2 = p1.translate(5, 0);
        MyPoint2D p3 = p2.translate(0, 5);
        MyPoint2D p4 = p3.translate(-5, -5);
        assertThat(p4.equalsWithTolerance(p1)).isTrue();
    }

    @Test
    void vectorAndTranslationConsistency() {
        MyPoint2D p1 = new MyPoint2D(2, 3);
        MyPoint2D p2 = new MyPoint2D(5, 7);
        MyVector2D v = p1.vectorTo(p2);
        MyPoint2D p1PlusV = p1.translate(v);
        assertThat(p1PlusV.equalsWithTolerance(p2)).isTrue();
    }

    // ============ ToString Test ============
    @Test
    void toStringFormat() {
        MyPoint2D point = new MyPoint2D(5.5, 10.3);
        String str = point.toString();
        assertThat(str).contains("MyPoint2D");
        assertThat(str).contains("5,50");
        assertThat(str).contains("10,30");
    }
}
