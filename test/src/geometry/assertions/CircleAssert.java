package geometry.assertions;

import primitives.MyCircle;
import my_2D_space.MyPoint2D;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyDimension2D;

import static org.assertj.core.api.Assertions.*;

public class CircleAssert extends AbstractArealPrimitiveAssert<CircleAssert, MyCircle> {

    public CircleAssert(MyCircle actual) {
        super(actual, CircleAssert.class);
    }

    public static CircleAssert assertThatCircle(MyCircle actual) {
        return new CircleAssert(actual);
    }

    public CircleAssert hasRadius(double expectedRadius) {
        isNotNull();
        assertThat(actual.getRadius()).isCloseTo(expectedRadius, within(0.0001));
        return this;
    }

    public CircleAssert hasCenter(double x, double y) {
        isNotNull();
        assertThat(actual.getCenter())
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(x, y));
        return this;
    }

    public CircleAssert hasArea(double expectedArea) {
        isNotNull();
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        return this;
    }

    public CircleAssert hasBoundingBoxDimensions(double expectedWidth, double expectedHeight) {
        isNotNull();
        MyBoundingBox2D bbox = actual.getBoundingBox();
        assertThat(bbox.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public CircleAssert boundingBoxSizeUnchanged(MyBoundingBox2D before) {
        isNotNull();
        assertThat(actual.getBoundingBox().getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(before.getSize());
        return this;
    }

    public CircleAssert containsPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isTrue();
        return this;
    }

    public CircleAssert doesNotContainPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isFalse();
        return this;
    }
}