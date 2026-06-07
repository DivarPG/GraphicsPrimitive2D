import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;

import java.util.Iterator;

public class MySquare extends MyAbstractRectangle{

    public MySquare(MyPoint2D leftTop, MyPoint2D rightBottom) {
        super(leftTop, rightBottom);
        if(Math.abs(leftTop.getX() - rightBottom.getX())
                != Math.abs(leftTop.getY() - rightBottom.getY()))
            throw new IllegalArgumentException("the figure ia not a square");
    }

    public MySquare(double width, MyPoint2D leftTop) {
        super(width, width, leftTop);
    }

    @Override
    protected double calculateArea() {
        return getHeight() * getHeight();
    }

}