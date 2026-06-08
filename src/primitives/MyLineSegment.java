package primitives;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_util.ToleranceDoubleComparator;

import static java.lang.Math.*;

/**
 * Mutable line segment between two distinct points.
 * Invariants: vertices distinct, length constant under translation.
 */
public class MyLineSegment extends MyGraphicPrimitive2D {
    private MyPoint2D _one;
    private MyPoint2D _other;

    private final double _length;

    /**
     * Constructs line segment between two distinct points.
     *
     * @throws NullPointerException     if either point is null
     * @throws IllegalArgumentException if points are equal (using tolerance)
     */
    public MyLineSegment(MyPoint2D one, MyPoint2D other) {
        if (one == null) {
            throw new NullPointerException("One point cannot be null");
        }
        if (other == null) {
            throw new NullPointerException("Other point cannot be null");
        }
        if (one.equalsWithTolerance(other)) {
            throw new IllegalArgumentException("Points must be distinct");
        }
        _one = one;
        _other = other;
        _length = _one.distanceTo(_other);
    }

    public MyPoint2D getOneVertex() {
        return _one;
    }

    public MyPoint2D getOtherVertex() {
        return _other;
    }

    public double getLength() {
        return _length;
    }

    /**
     * Template Method implementation: moves both endpoints.
     */
    @Override
    protected void translateGeometry(double deltaX, double deltaY) {
        _one = _one.translate(deltaX, deltaY);
        _other = _other.translate(deltaX, deltaY);
    }

    @Override
    public boolean contains(MyPoint2D point) {
        if (point == null) {
            throw new NullPointerException("Point cannot be null");
        }

        double dx = _other.getX() - _one.getX();
        double dy = _other.getY() - _one.getY();
        double px = point.getX() - _one.getX();
        double py = point.getY() - _one.getY();

        double crossProduct = abs(dx * py - dy * px);
        if (!ToleranceDoubleComparator.isZero(crossProduct)) {
            return false;
        }

        double dotProduct = px * dx + py * dy;
        double segmentLengthSquared = dx * dx + dy * dy;
        return ToleranceDoubleComparator.greaterOrEqual(dotProduct, 0.0)
                && ToleranceDoubleComparator.lessOrEqual(dotProduct, segmentLengthSquared);
    }

    @Override
    public MyBoundingBox2D getBoundingBox() {
        double minX = ToleranceDoubleComparator.min(_one.getX(), _other.getX());
        double maxX = ToleranceDoubleComparator.max(_one.getX(), _other.getX());
        double minY = ToleranceDoubleComparator.min(_one.getY(), _other.getY());
        double maxY = ToleranceDoubleComparator.max(_one.getY(), _other.getY());
        return new MyBoundingBox2D(minX, maxY, maxX, minY);
    }

    @Override
    public void rotateAroundCenter(double angleDegrees) {
        MyPoint2D center = new MyPoint2D(
                (_one.getX() + _other.getX()) / 2,
                (_one.getY() + _other.getY()) / 2
        );
        _one = _one.rotateAround(center, angleDegrees);
        _other = _other.rotateAround(center, angleDegrees);
    }

    public double getYFromX(double x) {
        if (ToleranceDoubleComparator.equals(_one.getX(), _other.getX())) {
            throw new ArithmeticException("Cannot compute Y from X for vertical line segment");
        }

        double k = (_other.getY() - _one.getY()) / (_other.getX() - _one.getX());
        double b = _one.getY() - k * _one.getX();

        return k * x + b;
    }

    public double getXFromY(double y) {
        if (ToleranceDoubleComparator.equals(_one.getY(), _other.getY())) {
            throw new ArithmeticException("Cannot compute X from Y for horizontal line segment");
        }

        double k = (_other.getY() - _one.getY()) / (_other.getX() - _one.getX());
        double b = _one.getY() - k * _one.getX();

        return (y - b) / k;
    }

    @Override
    public void accept(GraphicPrimitiveVisitor visitor) {
        visitor.visit(this);
    }
}
