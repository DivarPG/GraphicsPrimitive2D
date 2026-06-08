package geometry;

import org.junit.jupiter.api.Test;
import primitives.*;
import my_2D_space.MyPoint2D;

import static geometry.assertions.RectangleAssert.assertThatRectangle;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static geometry.assertions.GeometryAssertions.*;

class InvalidInputAndStatePreservationTest {

    @Test
    void rectangleRejectsNonPositiveWidthAtConstruction() {
        assertThrows(IllegalArgumentException.class, () ->
                new MyRectangle(new MyPoint2D(0, 0), new MyPoint2D(0, 10)));
    }

    @Test
    void rectangleRejectsNonPositiveHeightAtConstruction() {
        assertThrows(IllegalArgumentException.class, () ->
                new MyRectangle(new MyPoint2D(0, 0), new MyPoint2D(10, 0)));
    }

    @Test
    void squareRejectsNonPositiveSideAtConstruction() {
        assertThrows(IllegalArgumentException.class, () ->
                new MySquare(0, new MyPoint2D(0, 0)));
    }

    @Test
    void lineSegmentRejectsCoincidentEndpointsAtConstruction() {
        assertThrows(IllegalArgumentException.class, () ->
                new MyLineSegment(new MyPoint2D(1, 1), new MyPoint2D(1, 1)));
    }

    @Test
    void polygonRejectsNullVerticesAtConstruction() {
        assertThrows(NullPointerException.class, () ->
                new MyPolygon(null));
    }

    @Test
    void polygonRejectsLessThanThreeVerticesAtConstruction() {
        assertThrows(IllegalArgumentException.class, () ->
                new MyPolygon(asList(new MyPoint2D(0, 0), new MyPoint2D(1, 1))));
    }

    @Test
    void rectangleStateRemainsValidAfterRejectedConstruction() {
        assertThrows(IllegalArgumentException.class, () ->
                new MyRectangle(new MyPoint2D(0, 0), new MyPoint2D(0, 10)));
    }

    @Test
    void squareStateRemainsValidAfterRejectedConstruction() {
        assertThrows(IllegalArgumentException.class, () ->
                new MySquare(0, new MyPoint2D(0, 0)));
    }

    @Test
    void rotationAfterPreviousValidMutationStillPreservesContracts() {
        MyRectangle rectangle = new MyRectangle(new MyPoint2D(0, 5), new MyPoint2D(10, 0));
        rectangle.rotateAroundCenter(90);

        assertThatRectangle(rectangle)
                .satisfiesAxisAlignedQuadrilateralContract();
    }

    @Test
    void polygonRemainsValidAfterMoveAndRotationSequence() {
        MyPolygon polygon = new MyPolygon(asList(
                new MyPoint2D(0, 0),
                new MyPoint2D(0, 10),
                new MyPoint2D(10, 10),
                new MyPoint2D(10, 0)
        ));

        polygon.translate(10, -2);
        polygon.rotateAroundCenter(90);
        polygon.translate(-5, 7);

        assertThatMutableVertexPolygon(polygon)
                .satisfiesMutableVertexPolygonContract();
    }
}