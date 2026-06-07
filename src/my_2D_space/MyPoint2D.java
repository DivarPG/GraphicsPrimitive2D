package my_2D_space;

import my_util.ToleranceDoubleComparator;

import java.util.Comparator;

/**
 * Immutable 2D point in Cartesian coordinate system.
 * Thread-safe through immutability. All operations return new instances.
 * Uses my_util.ToleranceDoubleComparator for tolerance-aware equality checks.
 */
public class MyPoint2D {

    private final double _x;
    private final double _y;

    /**
     * ✅ Comparator for my_2D_space.MyPoint2D that compares by X coordinate first, then Y.
     * Uses ToleranceDoubleComparator for tolerance-aware comparisons.
     */
    public static final Comparator<MyPoint2D> COMPARATOR = (p1, p2) -> {
        if (p1 == null && p2 == null) return 0;
        if (p1 == null) return -1;
        if (p2 == null) return 1;

        int xComp = ToleranceDoubleComparator.INSTANCE.compare(p1._x, p2._x);
        if (xComp != 0) return xComp;
        
        return ToleranceDoubleComparator.INSTANCE.compare(p1._y, p2._y);
    };

    /**
     * Constructs point with given coordinates.
     *
     * @param x X coordinate
     * @param y Y coordinate
     */
    public MyPoint2D(double x, double y) {
        _x = x;
        _y = y;
    }

    /**
     * Returns X coordinate.
     */
    public double getX() {
        return _x;
    }

    /**
     * Returns Y coordinate.
     */
    public double getY() {
        return _y;
    }

    /**
     * ✅ Returns Euclidean distance to another point.
     * Implemented through vector and its magnitude: distance = vectorTo(other).getMagnitude()
     *
     * @param other target point
     * @return distance (always non-negative)
     * @throws IllegalArgumentException if other is null
     */
    public double distanceTo(MyPoint2D other) {
        if (other == null) {
            throw new IllegalArgumentException("Other point cannot be null");
        }
        return vectorTo(other).getMagnitude();
    }

    /**
     * ✅ Returns new point translated by given offset (this instance unchanged).
     * Implementation: delegates to translate(MyVector2D)
     *
     * @param deltaX displacement along X axis
     * @param deltaY displacement along Y axis
     * @return new MyPoint2D after translation
     */
    public MyPoint2D translate(double deltaX, double deltaY) {
        return translate(new MyVector2D(deltaX, deltaY));
    }

    /**
     * ✅ Returns new point translated by given vector.
     * Result = this + vector
     *
     * @param vector displacement vector to apply
     * @return new MyPoint2D (this point shifted by vector)
     * @throws IllegalArgumentException if vector is null
     */
    public MyPoint2D translate(MyVector2D vector) {
        if (vector == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }
        return new MyPoint2D(_x + vector.getDx(), _y + vector.getDy());
    }

    /**
     * Returns displacement vector FROM this point TO another point.
     * Vector = other - this
     *
     * @param other target point
     * @return new MyVector2D (from this → other)
     * @throws IllegalArgumentException if other is null
     */
    public MyVector2D vectorTo(MyPoint2D other) {
        if (other == null) {
            throw new IllegalArgumentException("Target point cannot be null");
        }
        return new MyVector2D(other._x - _x, other._y - _y);
    }

    /**
     * Returns new point rotated around origin (0, 0) by angle.
     * Rotation is counter-clockwise.
     *
     * @param angleDegrees rotation angle in degrees (positive = counter-clockwise)
     * @return new MyPoint2D rotated around origin
     */
    public MyPoint2D rotateAroundOrigin(double angleDegrees) {
        double angleRad = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRad);
        double sin = Math.sin(angleRad);
        
        double newX = _x * cos - _y * sin;
        double newY = _x * sin + _y * cos;
        
        return new MyPoint2D(newX, newY);
    }

    /**
     * Returns new point rotated around pivot point by angle.
     * Rotation is counter-clockwise.
     *
     * @param pivot center of rotation
     * @param angleDegrees rotation angle in degrees (positive = counter-clockwise)
     * @return new MyPoint2D rotated around pivot
     * @throws IllegalArgumentException if pivot is null
     */
    public MyPoint2D rotateAround(MyPoint2D pivot, double angleDegrees) {
        if (pivot == null) {
            throw new IllegalArgumentException("Pivot point cannot be null");
        }

        // Translate to origin, rotate, translate back
        MyPoint2D translated = new MyPoint2D(_x - pivot._x, _y - pivot._y);
        MyPoint2D rotated = translated.rotateAroundOrigin(angleDegrees);
        return new MyPoint2D(rotated._x + pivot._x, rotated._y + pivot._y);
    }

    /**
     * Returns true if this point equals another using my_util.ToleranceDoubleComparator tolerance.
     *
     * @param other point to compare with
     * @return true if coordinates equal within tolerance
     * @throws IllegalArgumentException if other is null
     */
    public boolean equalsWithTolerance(MyPoint2D other) {
        if (other == null) {
            throw new IllegalArgumentException("Other point cannot be null");
        }

        return ToleranceDoubleComparator.INSTANCE.equals(_x, other._x) &&
               ToleranceDoubleComparator.INSTANCE.equals(_y, other._y);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || !(obj instanceof MyPoint2D)) return false;

        MyPoint2D other = (MyPoint2D) obj;
        return Double.doubleToLongBits(_x) == Double.doubleToLongBits(other._x) &&
               Double.doubleToLongBits(_y) == Double.doubleToLongBits(other._y);
    }

    @Override
    public int hashCode() {
        return Long.hashCode(Double.doubleToLongBits(_x)) ^
               Long.hashCode(Double.doubleToLongBits(_y));
    }

    @Override
    public String toString() {
        return String.format("MyPoint2D(%.2f, %.2f)", _x, _y);
    }
}
