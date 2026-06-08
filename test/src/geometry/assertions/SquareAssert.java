package geometry.assertions;

import primitives.MySquare;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyDimension2D;

import static org.assertj.core.api.Assertions.*;

public class SquareAssert extends AbstractAxisAlignedQuadrilateralAssert<SquareAssert, MySquare> {

    public SquareAssert(MySquare actual) {
        super(actual, SquareAssert.class);
    }

    public static SquareAssert assertThatSquare(MySquare actual) {
        return new SquareAssert(actual);
    }

    public SquareAssert hasSide(double expectedSide) {
        isNotNull();
        assertThat(actual.getWidth()).isCloseTo(expectedSide, within(0.0001));
        assertThat(actual.getHeight()).isCloseTo(expectedSide, within(0.0001));
        return this;
    }

    public SquareAssert hasArea(double expectedArea) {
        isNotNull();
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        return this;
    }

    public SquareAssert hasBoundingBoxDimensions(double expectedWidth, double expectedHeight) {
        isNotNull();
        MyBoundingBox2D bbox = actual.getBoundingBox();
        assertThat(bbox.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public SquareAssert hasCenter(double x, double y) {
        isNotNull();
        MyPoint2D center = actual.getBoundingBox().getCenter();
        assertThat(center)
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(x, y));
        return this;
    }

    public SquareAssert hasVerticesCount(int expected) {
        isNotNull();
        assertThat(actual.getVerticesCount()).isEqualTo(expected);
        return this;
    }

    public SquareAssert boundingBoxSizeUnchanged(MyBoundingBox2D before) {
        isNotNull();
        assertThat(actual.getBoundingBox().getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(before.getSize());
        return this;
    }

    public SquareAssert containsPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isTrue();
        return this;
    }

    public SquareAssert doesNotContainPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isFalse();
        return this;
    }
}