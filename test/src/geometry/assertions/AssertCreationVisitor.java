package geometry.assertions;

import primitives.*;

import static geometry.assertions.CircleAssert.assertThatCircle;
import static geometry.assertions.LineSegmentAssert.assertThatLineSegment;
import static geometry.assertions.PolygonAssert.assertThatPolygon;
import static geometry.assertions.RectangleAssert.assertThatRectangle;
import static geometry.assertions.SquareAssert.assertThatSquare;

public class AssertCreationVisitor implements GraphicPrimitiveVisitor {
    private GraphicPrimitiveAssert result;

    public GraphicPrimitiveAssert getResult() {
        return result;
    }

    @Override
    public void visit(MyCircle circle) {
        result = assertThatCircle(circle);
    }

    @Override
    public void visit(MyLineSegment segment) {
        result = assertThatLineSegment(segment);
    }

    @Override
    public void visit(MyRectangle rectangle) {
        result = assertThatRectangle(rectangle);
    }

    @Override
    public void visit(MySquare square) {
        result = assertThatSquare(square);
    }

    @Override
    public void visit(MyPolygon polygon) {
        result = assertThatPolygon(polygon);
    }
}