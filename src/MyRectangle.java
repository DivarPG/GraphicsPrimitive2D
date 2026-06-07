import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;

import java.util.Iterator;

public class MyRectangle extends MyAbstractRectangle {

    public MyRectangle(MyPoint2D leftTop, MyPoint2D rightBottom) {
        super(leftTop, rightBottom);
        if(Math.abs(leftTop.getX() - rightBottom.getX())
                == Math.abs(leftTop.getY() - rightBottom.getY()))
            throw new IllegalArgumentException("the figure ia not a rectangle");
    }

    public MyRectangle(double width, double height, MyPoint2D leftTop) {
        super(width, height, leftTop);
        if(width == height)
            throw new IllegalArgumentException("the figure ia not a rectangle");
    }

    @Override
    protected double calculateArea() {
        return getHeight() * getWidth();
    }
}