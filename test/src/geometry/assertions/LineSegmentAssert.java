package geometry.assertions;

import primitives.MyLineSegment;
import my_2D_space.MyPoint2D;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyDimension2D;

import static org.assertj.core.api.Assertions.*;

public class LineSegmentAssert extends AbstractGraphicPrimitiveAssert<LineSegmentAssert, MyLineSegment> {

    public LineSegmentAssert(MyLineSegment actual) {
        super(actual, LineSegmentAssert.class);
    }

    public static LineSegmentAssert assertThatLineSegment(MyLineSegment actual) {
        return new LineSegmentAssert(actual);
    }

    public LineSegmentAssert hasLength(double expectedLength) {
        isNotNull();
        assertThat(actual.getLength()).isCloseTo(expectedLength, within(0.0001));
        return this;
    }

    public LineSegmentAssert hasStartVertex(double x, double y) {
        isNotNull();
        assertThat(actual.getOneVertex())
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(x, y));
        return this;
    }

    public LineSegmentAssert hasEndVertex(double x, double y) {
        isNotNull();
        assertThat(actual.getOtherVertex())
                .usingComparator(MyPoint2D.COMPARATOR)
                .isEqualTo(new MyPoint2D(x, y));
        return this;
    }

    public LineSegmentAssert hasBoundingBoxDimensions(double expectedWidth, double expectedHeight) {
        isNotNull();
        MyBoundingBox2D bbox = actual.getBoundingBox();
        assertThat(bbox.getWidth()).isCloseTo(expectedWidth, within(0.0001));
        assertThat(bbox.getHeight()).isCloseTo(expectedHeight, within(0.0001));
        return this;
    }

    public LineSegmentAssert boundingBoxSizeUnchanged(MyBoundingBox2D before) {
        isNotNull();
        assertThat(actual.getBoundingBox().getSize())
                .usingComparator(MyDimension2D.COMPARATOR)
                .isEqualTo(before.getSize());
        return this;
    }

    public LineSegmentAssert lengthIsInvariantAfterTranslation(double dx, double dy) {
        isNotNull();
        double lengthBefore = actual.getLength();
        actual.translate(dx, dy);
        assertThat(actual.getLength()).isCloseTo(lengthBefore, within(0.0001));
        return this;
    }

    public LineSegmentAssert containsPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isTrue();
        return this;
    }

    public LineSegmentAssert doesNotContainPoint(double x, double y) {
        isNotNull();
        assertThat(actual.contains(new MyPoint2D(x, y))).isFalse();
        return this;
    }
}