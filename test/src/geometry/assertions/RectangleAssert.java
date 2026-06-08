package geometry.assertions;

import primitives.MyRectangle;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyDimension2D;

import static org.assertj.core.api.Assertions.*;

public class RectangleAssert extends AbstractAxisAlignedQuadrilateralAssert<RectangleAssert, MyRectangle> {

    public RectangleAssert(MyRectangle actual) {
        super(actual, RectangleAssert.class);
    }

    public static RectangleAssert assertThatRectangle(MyRectangle actual) {
        return new RectangleAssert(actual);
    }

    public RectangleAssert hasWidth(double expectedWidth) {
        isNotNull();
        assertThat(actual.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        return this;
    }

    public RectangleAssert hasHeight(double expectedHeight) {
        isNotNull();
        assertThat(actual.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public RectangleAssert hasArea(double expectedArea) {
        isNotNull();
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        return this;
    }

    public RectangleAssert hasBoundingBoxDimensions(double expectedWidth, double expectedHeight) {
        isNotNull();
        MyBoundingBox2D bbox = actual.getBoundingBox();
        assertThat(bbox.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public RectangleAssert hasCenter(double x, double y) {
        isNotNull();
        MyPoint2D center = actual.getBoundingBox().getCenter();
        assertThat(center)
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(x, y));
        return this;
    }

    public RectangleAssert hasBoundingBox(MyBoundingBox2D expected) {
        isNotNull();
        assertThat(actual.getBoundingBox())
                .usingComparator(MyBoundingBox2D.COMPARATOR)
                .isEqualTo(expected);
        return this;
    }

    public RectangleAssert boundingBoxSizeUnchanged(MyBoundingBox2D before) {
        isNotNull();
        assertThat(actual.getBoundingBox().getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(before.getSize());
        return this;
    }

    public RectangleAssert hasVerticesCount(int expected) {
        isNotNull();
        assertThat(actual.getVerticesCount()).isEqualTo(expected);
        return this;
    }

    public RectangleAssert containsPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isTrue();
        return this;
    }

    public RectangleAssert doesNotContainPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isFalse();
        return this;
    }
}