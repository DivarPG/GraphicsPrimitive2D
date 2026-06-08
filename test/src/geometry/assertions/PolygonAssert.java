package geometry.assertions;

import primitives.MyPolygon;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyDimension2D;

import static org.assertj.core.api.Assertions.*;

public class PolygonAssert extends AbstractMutableVertexPolygonAssert<PolygonAssert, MyPolygon> {

    public PolygonAssert(MyPolygon actual) {
        super(actual, PolygonAssert.class);
    }

    public static PolygonAssert assertThatPolygon(MyPolygon actual) {
        return new PolygonAssert(actual);
    }

    public PolygonAssert hasArea(double expectedArea) {
        isNotNull();
        assertThat(actual.getArea()).isCloseTo(expectedArea, within(0.01));
        return this;
    }

    public PolygonAssert hasVerticesCount(int expected) {
        isNotNull();
        assertThat(actual.getVerticesCount()).isEqualTo(expected);
        return this;
    }

    public PolygonAssert hasBoundingBoxDimensions(double expectedWidth, double expectedHeight) {
        isNotNull();
        MyBoundingBox2D bbox = actual.getBoundingBox();
        assertThat(bbox.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public PolygonAssert hasCenter(double x, double y) {
        isNotNull();
        MyPoint2D center = actual.getBoundingBox().getCenter();
        assertThat(center)
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(x, y));
        return this;
    }

    public PolygonAssert boundingBoxSizeUnchanged(MyBoundingBox2D before) {
        isNotNull();
        assertThat(actual.getBoundingBox().getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(before.getSize());
        return this;
    }

    public PolygonAssert containsPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isTrue();
        return this;
    }

    public PolygonAssert doesNotContainPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isFalse();
        return this;
    }
}