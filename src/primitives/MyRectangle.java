package primitives;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;

import java.util.ArrayList;
import java.util.List;

public class MyRectangle extends MyAbstractRectangle {

    public MyRectangle(MyPoint2D leftTop, MyPoint2D rightBottom) {
        super(leftTop, rightBottom);
        if (Math.abs(leftTop.getX() - rightBottom.getX())
                == Math.abs(leftTop.getY() - rightBottom.getY()))
            throw new IllegalArgumentException("the figure ia not a rectangle");
    }

    public MyRectangle(double width, double height, MyPoint2D leftTop) {
        super(width, height, leftTop);
        if (width == height)
            throw new IllegalArgumentException("the figure ia not a rectangle");
    }

    @Override
    protected double calculateArea() {
        return getHeight() * getWidth();
    }

    @Override
    public void rotateAroundCenter(double angleDegrees) {
        MyBoundingBox2D bbox = getBoundingBox();
        MyPoint2D center = bbox.getCenter();
        List<MyPoint2D> newVertices = new ArrayList<>();
        for (MyPoint2D vertex : _vertices) {
            newVertices.add(vertex.rotateAround(center, angleDegrees));
        }
        _vertices = newVertices;
        invalidateCaches();
    }

    @Override
    public void accept(GraphicPrimitiveVisitor visitor) {
        visitor.visit(this);
    }
}