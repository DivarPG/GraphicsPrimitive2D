package primitives;

public interface GraphicPrimitiveVisitor {
    void visit(MyCircle circle);

    void visit(MyLineSegment segment);

    void visit(MyRectangle rectangle);

    void visit(MySquare square);

    void visit(MyPolygon polygon);
}