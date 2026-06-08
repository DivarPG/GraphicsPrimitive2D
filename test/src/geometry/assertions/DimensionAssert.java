package geometry.assertions;

import my_2D_space.MyDimension2D;
import org.assertj.core.api.AbstractAssert;

import static org.assertj.core.api.Assertions.*;

public class DimensionAssert extends AbstractAssert<DimensionAssert, MyDimension2D> {

    public DimensionAssert(MyDimension2D actual) {
        super(actual, DimensionAssert.class);
    }

    public static DimensionAssert assertThatDimension(MyDimension2D actual) {
        return new DimensionAssert(actual);
    }

    public DimensionAssert hasWidth(double expectedWidth) {
        isNotNull();
        assertThat(actual.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        return this;
    }

    public DimensionAssert hasHeight(double expectedHeight) {
        isNotNull();
        assertThat(actual.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public DimensionAssert isCloseTo(MyDimension2D expected) {
        isNotNull();
        assertThat(actual)
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(expected);
        return this;
    }

    public DimensionAssert isNotCloseTo(MyDimension2D expected) {
        isNotNull();
        assertThat(actual)
                .usingComparator(MyDimension2D.COMPARATOR)
                .isNotEqualTo(expected);
        return this;
    }
}