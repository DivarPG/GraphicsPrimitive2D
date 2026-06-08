package geometry.assertions;

import my_2D_space.MyPoint2D;
import org.assertj.core.api.AbstractAssert;

import static org.assertj.core.api.Assertions.*;

public class PointAssert extends AbstractAssert<PointAssert, MyPoint2D> {

    public PointAssert(MyPoint2D actual) {
        super(actual, PointAssert.class);
    }

    public static PointAssert assertThatPoint(MyPoint2D actual) {
        return new PointAssert(actual);
    }

    public PointAssert isCloseTo(MyPoint2D expected) {
        isNotNull();
        assertThat(actual)
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(expected);
        return this;
    }

    public PointAssert isNotCloseTo(MyPoint2D expected) {
        isNotNull();
        assertThat(actual)
                .usingComparator(MyPoint2D.COMPARATOR)
                .isNotEqualTo(expected);
        return this;
    }

    public PointAssert hasCoordinates(double x, double y) {
        isNotNull();
        assertThat(actual.getX()).isCloseTo(x, within(0.0001));
        assertThat(actual.getY()).isCloseTo(y, within(0.0001));
        return this;
    }

    public PointAssert isFinite() {
        isNotNull();
        assertThat(actual.getX()).isFinite();
        assertThat(actual.getY()).isFinite();
        return this;
    }
}