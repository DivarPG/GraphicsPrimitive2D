package my_2D_space;

import my_util.ToleranceDoubleComparator;

import java.util.Comparator;

/**
 * Immutable 2D vector in Cartesian coordinate system.
 * Thread-safe through immutability. All operations return new instances.
 * Uses my_util.ToleranceDoubleComparator for tolerance-aware equality checks.
 * 
 * Vector = displacement from one point to another (dx, dy).
 * Unlike MyPoint2D (absolute position), MyVector2D represents direction and magnitude.
 */
public class MyVector2D {

    private final double _dx;
    private final double _dy;
    private final double _magnitude;

    /**
     * ✅ Comparator for my_2D_space.MyVector2D that compares by X component first, then Y.
     * Uses ToleranceDoubleComparator for tolerance-aware comparisons.
     */
    public static final Comparator<MyVector2D> COMPARATOR = (v1, v2) -> {
        if (v1 == null && v2 == null) return 0;
        if (v1 == null) return -1;
        if (v2 == null) return 1;

        int dxComp = ToleranceDoubleComparator.INSTANCE.compare(v1._dx, v2._dx);
        if (dxComp != 0) return dxComp;
        
        return ToleranceDoubleComparator.INSTANCE.compare(v1._dy, v2._dy);
    };

    public MyVector2D(double dx, double dy) {
        _dx = dx;
        _dy = dy;
        _magnitude = calculateMagnitude();
    }

    public double getDx() { return _dx; }
    public double getDy() { return _dy; }

    /**
     * ✅ Returns magnitude (length) of vector: sqrt(dx² + dy²).
     * Cached after first computation for performance.
     */
    public double getMagnitude() {
        return _magnitude;
    }

    private double calculateMagnitude() {
        return Math.sqrt(_dx * _dx + _dy * _dy);
    }


    /**
     * ✅ Returns unit vector (normalized to magnitude 1).
     * Projection onto unit direction.
     *
     * @return new MyVector2D with magnitude = 1.0
     * @throws IllegalArgumentException if this is zero vector
     */
    public MyVector2D normalize() {
        double mag = getMagnitude();
        if (mag == 0) {
            throw new IllegalArgumentException("Cannot normalize zero vector");
        }
        return new MyVector2D(_dx / mag, _dy / mag);
    }

    /**
     * ✅ Returns projection of this vector onto another vector.
     * Projection = (this · other / |other|²) × other
     *
     * @param other target vector to project onto
     * @return new MyVector2D (projection of this onto other)
     * @throws IllegalArgumentException if other is null or zero vector
     */
    public MyVector2D projectOnto(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot project onto null vector");
        double otherMagSq = other._dx * other._dx + other._dy * other._dy;
        if (otherMagSq == 0) {
            throw new IllegalArgumentException("Cannot project onto zero vector");
        }
        double scalarProj = dotProduct(other) / otherMagSq;
        return other.scale(scalarProj);
    }

    /**
     * ✅ Returns scalar projection of this vector onto another.
     * Scalar projection = this · other / |other|
     *
     * @param other target vector
     * @return scalar component along other direction
     * @throws IllegalArgumentException if other is null or zero vector
     */
    public double scalarProjectionOnto(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot project onto null vector");
        double otherMag = other.getMagnitude();
        if (otherMag == 0) {
            throw new IllegalArgumentException("Cannot project onto zero vector");
        }
        return dotProduct(other) / otherMag;
    }

    /**
     * ✅ Returns component of this vector in X direction (projection on X axis).
     */
    public double getXComponent() {
        return _dx;
    }

    /**
     * ✅ Returns component of this vector in Y direction (projection on Y axis).
     */
    public double getYComponent() {
        return _dy;
    }

    public MyVector2D scale(double scalar) {
        return new MyVector2D(_dx * scalar, _dy * scalar);
    }

    public MyVector2D add(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot add null vector");
        return new MyVector2D(_dx + other._dx, _dy + other._dy);
    }

    public MyVector2D negate() {
        return new MyVector2D(-_dx, -_dy);
    }

    public double dotProduct(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot compute dot product with null vector");
        return _dx * other._dx + _dy * other._dy;
    }

    public double crossProduct(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot compute cross product with null vector");
        return _dx * other._dy - _dy * other._dx;
    }

    public double angleBetween(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot compute angle with null vector");
        double mag1 = getMagnitude();
        double mag2 = other.getMagnitude();
        if (mag1 == 0 || mag2 == 0) {
            throw new IllegalArgumentException("Cannot compute angle with zero-magnitude vector");
        }
        double cosAngle = dotProduct(other) / (mag1 * mag2);
        cosAngle = Math.max(-1, Math.min(1, cosAngle));
        return Math.acos(cosAngle);
    }

    /**
     * ✅ Returns true if this vector and another have OPPOSITE directions (antiparallel).
     * Opposite if cross product ≈ 0 AND dot product < 0
     *
     * @param other vector to compare with
     * @return true if vectors point in opposite directions
     * @throws IllegalArgumentException if other is null
     */
    public boolean isOppositeDirectionTo(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot compare with null vector");
        // ✅ Проверяем: antiparallel (cross ≈ 0) И противоположно (dot < 0)
        return ToleranceDoubleComparator.INSTANCE.isZero(crossProduct(other)) &&
               dotProduct(other) < 0;
    }

    /**
     * ✅ Returns vector rotated by angle in CLOCKWISE direction.
     * Rotation matrix (clockwise):
     * [cos(θ)   sin(θ)] [dx]
     * [-sin(θ)  cos(θ)] [dy]
     *
     * @param angleDegrees rotation angle in degrees (positive = clockwise)
     * @return new MyVector2D rotated clockwise
     */
    public MyVector2D rotateClockwise(double angleDegrees) {
        double angleRad = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRad);
        double sin = Math.sin(angleRad);
        
        // Clockwise rotation: cos(θ)x + sin(θ)y, -sin(θ)x + cos(θ)y
        double newDx = _dx * cos + _dy * sin;
        double newDy = -_dx * sin + _dy * cos;
        
        return new MyVector2D(newDx, newDy);
    }

    /**
     * ✅ Returns vector rotated by angle in COUNTER-CLOCKWISE direction.
     * Rotation matrix (counter-clockwise):
     * [cos(θ)  -sin(θ)] [dx]
     * [sin(θ)   cos(θ)] [dy]
     *
     * @param angleDegrees rotation angle in degrees (positive = counter-clockwise)
     * @return new MyVector2D rotated counter-clockwise
     */
    public MyVector2D rotateCounterClockwise(double angleDegrees) {
        double angleRad = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRad);
        double sin = Math.sin(angleRad);
        
        // Counter-clockwise rotation: cos(θ)x - sin(θ)y, sin(θ)x + cos(θ)y
        double newDx = _dx * cos - _dy * sin;
        double newDy = _dx * sin + _dy * cos;
        
        return new MyVector2D(newDx, newDy);
    }

    /**
     * Returns true if this is zero vector within tolerance.
     */
    public boolean isZero() {
        return ToleranceDoubleComparator.INSTANCE.isZero(_dx) &&
               ToleranceDoubleComparator.INSTANCE.isZero(_dy);
    }

    /**
     * Returns true if perpendicular to another within tolerance.
     */
    public boolean isPerpendicularTo(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot compare with null vector");
        return ToleranceDoubleComparator.INSTANCE.isZero(dotProduct(other));
    }

    /**
     * Returns true if parallel to another within tolerance.
     */
    public boolean isParallelTo(MyVector2D other) {
        if (other == null) throw new IllegalArgumentException("Cannot compare with null vector");
        return ToleranceDoubleComparator.INSTANCE.isZero(crossProduct(other));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || !(obj instanceof MyVector2D)) return false;

        MyVector2D other = (MyVector2D) obj;
        return Double.doubleToLongBits(_dx) == Double.doubleToLongBits(other._dx) &&
               Double.doubleToLongBits(_dy) == Double.doubleToLongBits(other._dy);
    }

    @Override
    public int hashCode() {
        return Long.hashCode(Double.doubleToLongBits(_dx)) ^
               Long.hashCode(Double.doubleToLongBits(_dy));
    }

    @Override
    public String toString() {
        return String.format("MyVector2D(dx=%.4f, dy=%.4f)", _dx, _dy);
    }
}
