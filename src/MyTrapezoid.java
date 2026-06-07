import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_2D_space.MyVector2D;
import my_util.ToleranceDoubleComparator;

public class MyTrapezoid extends MyAbstractPolygon{

    private boolean _isRotated;
    private MyVector2D _longerBase;
    private MyVector2D _shorterBase;
    private double _height;

    public MyTrapezoid(MyPoint2D leftBottom, MyPoint2D leftTop, MyPoint2D rightTop, MyPoint2D rightBottom){
        if(leftBottom == null || leftTop == null || rightTop == null || rightBottom == null)
            throw new NullPointerException("vertices cannot be null");
        MyVector2D bottomBase = new MyVector2D(rightBottom.getX()-leftBottom.getX(),
                                               rightBottom.getY()-leftBottom.getY());
        MyVector2D topBase = new MyVector2D(rightTop.getX()-leftTop.getX(),
                                            rightTop.getY()-leftTop.getY());

        if(!bottomBase.isParallelTo(topBase)){
            MyVector2D leftBase = new MyVector2D(leftTop.getX()-leftBottom.getX(),
                                                 leftTop.getY()-leftBottom.getY());
            MyVector2D rightBase = new MyVector2D(rightTop.getX()-rightBottom.getX(),
                                                  rightTop.getY()-rightBottom.getY());

            if(!leftBase.isParallelTo(rightBase))
                throw new RuntimeException("the figure is not a trapezoid");
            else {
                if(leftBase.getMagnitude() == rightBase.getMagnitude())
                    throw new RuntimeException("the figure is not a trapezoid");
                else {
                    _isRotated = true;
                    _height = Math.abs(rightTop.getX()- leftTop.getX());
                    if(leftBase.getMagnitude() > rightBase.getMagnitude()) {
                        _shorterBase = rightBase; _longerBase = leftBase;
                    }
                    else {
                        _shorterBase = leftBase; _longerBase = rightBase;
                    }
                }
            }
        }
        else{
            if(bottomBase.getMagnitude() == topBase.getMagnitude())
                throw new RuntimeException("the figure is not a trapezoid");
            else {
                _isRotated = false;
                _height = Math.abs(leftTop.getY()-leftBottom.getY());
                if(bottomBase.getMagnitude() > topBase.getMagnitude()) {
                    _shorterBase = topBase; _longerBase = bottomBase;
                }
                else {
                    _shorterBase = bottomBase; _longerBase = topBase;
                }
            }
        }

        _vertices.add(leftBottom); _vertices.add(leftTop);
        _vertices.add(rightTop);   _vertices.add(rightBottom);
        _area = calculateArea();
        _cachedBoundingBox = null;
    }

    public double getLongerBaseLength(){
        return _longerBase.getMagnitude();
    }

    public double getShorterBaseLength(){
        return _shorterBase.getMagnitude();
    }

    @Override
    protected double calculateArea() {
        return _height * (getLongerBaseLength()+getShorterBaseLength())/2.0;
    }

    @Override
    public boolean contains(MyPoint2D point) {
        if (point == null) {
            throw new NullPointerException("Point cannot be null");
        }
        boolean contains = false;
        if(getBoundingBox().contains(point)){
            if(_isRotated){
                MyLineSegment top = new MyLineSegment(_vertices.get(1), _vertices.get(2));
                MyLineSegment bottom = new MyLineSegment(_vertices.get(0), _vertices.get(3));
                if(top.contains(point) || bottom.contains(point))
                    contains = true;
                else if(top.getYFromX(point.getX()) < point.getY()
                        && bottom.getYFromX(point.getX()) > point.getY())
                    contains = true;
            }
            else{
                MyLineSegment left = new MyLineSegment(_vertices.get(0), _vertices.get(1));
                MyLineSegment right = new MyLineSegment(_vertices.get(2), _vertices.get(3));
                if(left.contains(point) || right.contains(point))
                    contains = true;
                else if(left.getXFromY(point.getY()) < point.getX()
                        && right.getXFromY(point.getY()) > point.getX())
                    contains = true;
            }
        }
        return contains;
    }

    @Override
    public MyBoundingBox2D getBoundingBox() {
        if (_cachedBoundingBox != null) {
            return _cachedBoundingBox;
        }

        double minX = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = Double.MIN_VALUE;

        for (MyPoint2D vertex : _vertices) {
            minX = Math.min(minX, vertex.getX());
            maxX = Math.max(maxX, vertex.getX());
            minY = Math.min(minY, vertex.getY());
            maxY = Math.max(maxY, vertex.getY());
        }

        _cachedBoundingBox = new MyBoundingBox2D(minX, maxY, maxX, minY);
        return _cachedBoundingBox;
    }

}
