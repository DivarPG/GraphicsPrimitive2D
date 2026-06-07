package assertions;

import my_2D_space.MyPoint2D;
import org.assertj.core.api.AbstractAssert;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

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

    public PointAssert isFinite() {
        isNotNull();
        assertThat(actual.getX()).isFinite();
        assertThat(actual.getY()).isFinite();
        return this;
    }
}