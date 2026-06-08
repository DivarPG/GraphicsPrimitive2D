package geometry.assertions;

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

    public BoundingBoxAssert doesNotContainPoint(MyPoint2D point) {
        isNotNull();
        assertThat(actual.contains(point)).isFalse();
        return this;
    }

    public BoundingBoxAssert hasLeft(double expected) {
        isNotNull();
        assertThat(actual.getLeft()).isCloseTo(expected, within(0.0001));
        return this;
    }

    public BoundingBoxAssert hasTop(double expected) {
        isNotNull();
        assertThat(actual.getTop()).isCloseTo(expected, within(0.0001));
        return this;
    }

    public BoundingBoxAssert hasRight(double expected) {
        isNotNull();
        assertThat(actual.getRight()).isCloseTo(expected, within(0.0001));
        return this;
    }

    public BoundingBoxAssert hasBottom(double expected) {
        isNotNull();
        assertThat(actual.getBottom()).isCloseTo(expected, within(0.0001));
        return this;
    }

    public BoundingBoxAssert hasWidth(double expected) {
        isNotNull();
        assertThat(actual.getWidth()).isCloseTo(expected, within(0.0001));
        return this;
    }

    public BoundingBoxAssert hasHeight(double expected) {
        isNotNull();
        assertThat(actual.getHeight()).isCloseTo(expected, within(0.0001));
        return this;
    }

    public BoundingBoxAssert isIntersectingWith(MyBoundingBox2D other) {
        isNotNull();
        assertThat(actual.intersects(other)).isTrue();
        return this;
    }

    public BoundingBoxAssert isNotIntersectingWith(MyBoundingBox2D other) {
        isNotNull();
        assertThat(actual.intersects(other)).isFalse();
        return this;
    }

    public BoundingBoxAssert isCloseTo(MyBoundingBox2D expected) {
        isNotNull();
        assertThat(actual)
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expected);
        return this;
    }

    public BoundingBoxAssert isNotCloseTo(MyBoundingBox2D expected) {
        isNotNull();
        assertThat(actual)
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isNotEqualTo(expected);
        return this;
    }
}