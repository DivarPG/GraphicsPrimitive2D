package geometry;

import my_2D_space.MyDimension2D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static geometry.assertions.DimensionAssert.assertThatDimension;
import static org.assertj.core.api.Assertions.*;


public class MyDimension2DTest {

    // ------ Конструкторы ------
    @ParameterizedTest(name = "Constructor: width={0}, height={1}")
    @CsvSource({
            "10, 20",
            "0.001, 0.002",
            "100000, 200000",
            "1, 1",
            "5.5, 10.3",
            "0.0001, 0.0001"
    })
    void constructorValidPositiveValues(double width, double height) {
        assertThatDimension(new MyDimension2D(width, height))
                .hasWidth(width)
                .hasHeight(height);
    }

    @ParameterizedTest(name = "Constructor with invalid value: width={0}, height={1}")
    @CsvSource({
            "0, 10",
            "10, 0",
            "0, 0",
            "-5, 10",
            "10, -5",
            "-10, -20"
    })
    void constructorThrowsExceptionForNonPositiveValues(double width, double height) {
        assertThatThrownBy(() -> new MyDimension2D(width, height))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Width and height must be positive");
    }

    @ParameterizedTest(name = "Getters: width={0}, height={1}")
    @CsvSource({
            "15.7, 25.3",
            "1, 1",
            "0.001, 0.002",
            "100000, 200000"
    })
    void gettersReturnCorrectValues(double width, double height) {
        assertThatDimension(new MyDimension2D(width, height))
                .hasWidth(width)
                .hasHeight(height);
    }

    // ------ Неизменяемость ------
    @Test
    void dimensionIsImmutable() {
        MyDimension2D dim1 = new MyDimension2D(10, 20);
        MyDimension2D dim2 = new MyDimension2D(10, 20);

        assertThatDimension(dim1).isCloseTo(dim2);
        assertThat(dim1.getWidth()).isCloseTo(10, within(0.0001));
        assertThat(dim1.getHeight()).isCloseTo(20, within(0.0001));
    }

    @ParameterizedTest(name = "Immutability test: width={0}, height={1}")
    @CsvSource({
            "10, 20",
            "5.5, 10.3",
            "100, 200"
    })
    void multipleInstancesAreIndependent(double width, double height) {
        MyDimension2D dim1 = new MyDimension2D(width, height);
        MyDimension2D dim2 = new MyDimension2D(width, height);

        assertThat(dim1).isNotSameAs(dim2);
        assertThatDimension(dim1).isCloseTo(dim2);
        assertThatDimension(dim1).hasWidth(width).hasHeight(height);
    }

    // ------ equals ------
    @ParameterizedTest(name = "Equals test: ({0},{1}) vs ({2},{3})")
    @CsvSource({
            "10, 20, 10, 20, true",
            "10, 20, 10.0, 20.0, true",
            "10, 20, 10.00001, 20, false",
            "10, 20, 10, 20.00001, false",
            "1, 1, 1, 1, true",
            "5.5, 10.5, 5.5, 10.5, true"
    })
    void equalsWorksCorrectly(double w1, double h1, double w2, double h2, boolean shouldBeEqual) {
        MyDimension2D dim1 = new MyDimension2D(w1, h1);
        MyDimension2D dim2 = new MyDimension2D(w2, h2);

        if (shouldBeEqual) {
            assertThat(dim1).isEqualTo(dim2);
        } else {
            assertThat(dim1).isNotEqualTo(dim2);
        }
    }

    @Test
    void equalsWithSameReference() {
        MyDimension2D dim = new MyDimension2D(10, 20);

        assertThat(dim).isEqualTo(dim);
    }

    @Test
    void equalsWithNull() {
        assertThat(new MyDimension2D(10, 20)).isNotEqualTo(null);
    }

    @Test
    void equalsWithDifferentClass() {
        assertThat(new MyDimension2D(10, 20)).isNotEqualTo("10x20");
    }

    // ------ hashCode ------
    @Test
    void hashCodeConsistency() {
        MyDimension2D dim1 = new MyDimension2D(10, 20);
        MyDimension2D dim2 = new MyDimension2D(10, 20);

        assertThat(dim1.hashCode()).isEqualTo(dim2.hashCode());
    }

    @Test
    void hashCodeDifference() {
        MyDimension2D dim1 = new MyDimension2D(10, 20);
        MyDimension2D dim2 = new MyDimension2D(15, 25);

        assertThat(dim1.hashCode()).isNotEqualTo(dim2.hashCode());
    }

    // ------ comparator ------
    @ParameterizedTest(name = "Comparator: ({0},{1}) vs ({2},{3})")
    @CsvSource({
            "10, 20, 10, 20, true",
            "5, 10, 10, 10, false",
            "10, 5, 10, 10, false",
            "1, 1, 1, 1, true",
            "5.5, 10.5, 5.5, 10.5, true"
    })
    void comparatorEquality(double w1, double h1, double w2, double h2, boolean shouldBeEqual) {
        MyDimension2D dim1 = new MyDimension2D(w1, h1);
        MyDimension2D dim2 = new MyDimension2D(w2, h2);

        if (shouldBeEqual) {
            assertThatDimension(dim1).isCloseTo(dim2);
        } else {
            assertThatDimension(dim1).isNotCloseTo(dim2);
        }
    }

    @ParameterizedTest(name = "Comparator ordering: width comparison {0} vs {1}")
    @CsvSource({
            "1, 2",
            "5, 10",
            "10, 15"
    })
    void comparatorOrderingByWidth(double w1, double w2) {
        MyDimension2D dim1 = new MyDimension2D(w1, 10);
        MyDimension2D dim2 = new MyDimension2D(w2, 10);

        assertThat(MyDimension2D.COMPARATOR.compare(dim1, dim2)).isNegative();
        assertThat(MyDimension2D.COMPARATOR.compare(dim2, dim1)).isPositive();
    }

    @ParameterizedTest(name = "Comparator ordering by height: {0} vs {1}")
    @CsvSource({
            "1, 2",
            "5, 10",
            "15, 20"
    })
    void comparatorOrderingByHeight(double h1, double h2) {
        MyDimension2D dim1 = new MyDimension2D(10, h1);
        MyDimension2D dim2 = new MyDimension2D(10, h2);

        assertThat(MyDimension2D.COMPARATOR.compare(dim1, dim2)).isNegative();
        assertThat(MyDimension2D.COMPARATOR.compare(dim2, dim1)).isPositive();
    }

    @Test
    void comparatorNullHandling() {
        MyDimension2D dim = new MyDimension2D(10, 20);

        assertThat(MyDimension2D.COMPARATOR.compare(dim, null)).isPositive();
        assertThat(MyDimension2D.COMPARATOR.compare(null, dim)).isNegative();
        assertThat(MyDimension2D.COMPARATOR.compare(null, null)).isZero();
    }

    // ------ toString ------
    @Test
    void toStringFormat() {
        String str = new MyDimension2D(5.5, 10.3).toString();

        assertThat(str).contains("MyDimension2D", "5,50", "10,30", "×");
    }

    @Test
    void multipleInstancesWithComparator() {
        MyDimension2D dim1 = new MyDimension2D(10, 20);
        MyDimension2D dim2 = new MyDimension2D(10, 20);
        MyDimension2D dim3 = new MyDimension2D(15, 25);

        assertThatDimension(dim1).isCloseTo(dim2);
        assertThatDimension(dim1).isNotCloseTo(dim3);
    }

    @Test
    void extremeValues() {
        assertThatThrownBy(() -> new MyDimension2D(Double.MIN_VALUE, Double.MIN_VALUE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void equalsWithSquareDimensions() {
        MyDimension2D square = new MyDimension2D(15, 15);

        assertThatDimension(square).hasWidth(15).hasHeight(15);
        assertThat(square.getWidth()).isCloseTo(square.getHeight(), within(0.0001));
    }
}