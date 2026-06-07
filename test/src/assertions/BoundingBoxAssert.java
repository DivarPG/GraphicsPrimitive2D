package assertions;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyDimension2D;
import my_2D_space.MyPoint2D;
import org.assertj.core.api.AbstractAssert;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

public class BoundingBoxAssert extends AbstractAssert<BoundingBoxAssert, MyBoundingBox2D> {

    public BoundingBoxAssert(MyBoundingBox2D actual) {
        super(actual, BoundingBoxAssert.class);
    }

    public static BoundingBoxAssert assertThatBbox(MyBoundingBox2D actual) {
        return new BoundingBoxAssert(actual);
    }

    public BoundingBoxAssert isNotNull() {
        assertThat(actual).isNotNull();
        return this;
    }

    public BoundingBoxAssert hasDimensions(double expectedWidth, double expectedHeight) {
        isNotNull();
        assertThat(actual.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        assertThat(actual.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public BoundingBoxAssert sizeUnchanged(MyBoundingBox2D before) {
        isNotNull();
        assertThat(actual.getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(before.getSize());
        return this;
    }

    public BoundingBoxAssert containsPoint(MyPoint2D point) {
        isNotNull();
        assertThat(actual.contains(point)).isTrue();
        return this;
    }
}