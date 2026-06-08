package primitives;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_util.ToleranceDoubleComparator;

import static java.lang.Math.*;

/**
 * Mutable circle in 2D space with cached bounding box.
 * Invariants: radius > 0, center changes only via translate().
 */
public class MyCircle extends MyAreaGraphicPrimitive2D {
    private MyPoint2D _center;
    private final double _radius;

    private MyBoundingBox2D _cachedBoundingBox;

    /**
     * Constructs circle with given center and radius.
     *
     * @throws NullPointerException     if center is null
     * @throws IllegalArgumentException if radius is not positive
     */
    public MyCircle(MyPoint2D center, double radius) {
        if (center == null) {
            throw new NullPointerException("Center cannot be null");
        }
        if (!ToleranceDoubleComparator.isPositive(radius)) {
            throw new IllegalArgumentException("Radius must be positive");
        }
        _center = center;
        _radius = radius;

        _area = calculateArea();
        _cachedBoundingBox = null;
    }

    @Override
    public void rotateAroundCenter(double angleDegrees) {
    }

    @Override
    public void accept(GraphicPrimitiveVisitor visitor) {
        visitor.visit(this);
    }

    public MyPoint2D getCenter() {
        return _center;
    }

    public double getRadius() {
        return _radius;
    }

    /**
     * Template Method implementation: moves center geometry.
     */
    @Override
    protected void translateGeometry(double deltaX, double deltaY) {
        _center = _center.translate(deltaX, deltaY);
    }

    /**
     * Invalidates cached bounding box.
     */
    @Override
    protected void invalidateCaches() {
        _cachedBoundingBox = null;
    }

    @Override
    public boolean contains(MyPoint2D point) {
        if (point == null) {
            throw new NullPointerException("Point cannot be null");
        }
        return ToleranceDoubleComparator.lessOrEqual(_center.distanceTo(point), _radius);
    }

    @Override
    protected double calculateArea() {
        return PI * _radius * _radius;
    }

    @Override
    public MyBoundingBox2D getBoundingBox() {
        if (_cachedBoundingBox != null) {
            return _cachedBoundingBox;
        }
        double x = _center.getX();
        double y = _center.getY();
        _cachedBoundingBox = new MyBoundingBox2D(
                x - _radius, y + _radius,
                x + _radius, y - _radius
        );
        return _cachedBoundingBox;
    }
}
