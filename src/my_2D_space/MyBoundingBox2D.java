package my_2D_space;

import my_util.ToleranceDoubleComparator;

import java.util.Comparator;

/**
 * Immutable axis-aligned bounding box in 2D space.
 * All operations use my_util.ToleranceDoubleComparator for tolerance-aware comparisons.
 * Constructor expects already valid coordinates (left < right, bottom < top).
 */
public class MyBoundingBox2D {

    private final MyDimension2D _size;
    private final double _left;
    private final double _right;
    private final double _bottom;
    private final double _top;

    /**
     * ✅ Comparator for my_2D_space.MyBoundingBox2D that compares by left, then bottom, then right, then top.
     * Uses ToleranceDoubleComparator for tolerance-aware comparisons.
     */
    public static final Comparator<MyBoundingBox2D> COMPARATOR = (b1, b2) -> {
        if (b1 == null && b2 == null) return 0;
        if (b1 == null) return -1;
        if (b2 == null) return 1;

        int leftComp = ToleranceDoubleComparator.INSTANCE.compare(b1._left, b2._left);
        if (leftComp != 0) return leftComp;

        int bottomComp = ToleranceDoubleComparator.INSTANCE.compare(b1._bottom, b2._bottom);
        if (bottomComp != 0) return bottomComp;

        int rightComp = ToleranceDoubleComparator.INSTANCE.compare(b1._right, b2._right);
        if (rightComp != 0) return rightComp;

        return ToleranceDoubleComparator.INSTANCE.compare(b1._top, b2._top);
    };

    // ============ Primary Constructor ============

    /**
     * Primary constructor: initializes bounding box with given boundaries.
     *
     * @param left   leftmost X coordinate
     * @param top    topmost Y coordinate
     * @param right  rightmost X coordinate
     * @param bottom bottommost Y coordinate
     * @throws IllegalArgumentException if boundaries are invalid (left >= right or bottom >= top)
     */
    public MyBoundingBox2D(double left, double top, double right, double bottom) {
        if (left >= right || bottom >= top) {
            throw new IllegalArgumentException(
                    String.format("Invalid bounding box: left=%.2f, right=%.2f, bottom=%.2f, top=%.2f",
                            left, right, bottom, top)
            );
        }

        _left = left;
        _right = right;
        _bottom = bottom;
        _top = top;
        _size = new MyDimension2D(right - left, top - bottom);
    }

    // ============ Delegating Constructors ============

    /**
     * ✅ Constructs bounding box from two corner points: leftTop and rightBottom.
     * Delegates to primary constructor after validation and extraction.
     *
     * @param leftTop     top-left corner (provides left and top coordinates)
     * @param rightBottom bottom-right corner (provides right and bottom coordinates)
     * @throws IllegalArgumentException if points are null or boundaries are invalid
     */
    public MyBoundingBox2D(MyPoint2D leftTop, MyPoint2D rightBottom) {
        this(
                leftTop != null ? leftTop.getX() : throwNPE("leftTop point"),
                leftTop != null ? leftTop.getY() : throwNPE("leftTop point"),
                rightBottom != null ? rightBottom.getX() : throwNPE("rightBottom point"),
                rightBottom != null ? rightBottom.getY() : throwNPE("rightBottom point")
        );
    }

    /**
     * Constructs bounding box from leftTop corner with given width and height.
     * Delegates to primary constructor after validation and computation.
     *
     * @param leftTop top-left corner point
     * @param width   width of bounding box (must be positive)
     * @param height  height of bounding box (must be positive)
     * @throws IllegalArgumentException if leftTop is null or dimensions are invalid
     */
    public MyBoundingBox2D(MyPoint2D leftTop, double width, double height) {
        this(
                leftTop != null ? leftTop.getX() : throwNPE("leftTop point"),
                leftTop != null ? leftTop.getY() : throwNPE("leftTop point"),
                leftTop != null ? leftTop.getX() + validatePositive(width, "width") : throwNPE("leftTop point"),
                leftTop != null ? leftTop.getY() - validatePositive(height, "height") : throwNPE("leftTop point")
        );
    }

    /**
     * Constructs bounding box from leftTop corner with given dimensions object.
     * Delegates to constructor(leftTop, width, height).
     *
     * @param leftTop    top-left corner point
     * @param dimensions size (width and height)
     * @throws IllegalArgumentException if leftTop or dimensions is null
     */
    public MyBoundingBox2D(MyPoint2D leftTop, MyDimension2D dimensions) {
        this(
                leftTop,
                dimensions != null ? dimensions.getWidth() : throwNPE("dimensions"),
                dimensions != null ? dimensions.getHeight() : throwNPE("dimensions")
        );
    }

    // ============ Validation Helper Methods ============

    /**
     * Helper to throw NPE with message and return dummy value for constructor chaining.
     */
    private static double throwNPE(String param) {
        throw new IllegalArgumentException(param + " cannot be null");
    }

    /**
     * Helper to validate that value is positive.
     */
    private static double validatePositive(double value, String name) {
        if (!ToleranceDoubleComparator.INSTANCE.isPositive(value)) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return value;
    }

    // ============ Static Validation Method ============

    /**
     * Static method to validate bounding box boundaries without creating instance.
     *
     * @param left   leftmost X coordinate
     * @param top    topmost Y coordinate
     * @param right  rightmost X coordinate
     * @param bottom bottommost Y coordinate
     * @return true if boundaries are valid (left < right AND bottom < top)
     */
    public static boolean isValid(double left, double top, double right, double bottom) {
        return left < right && bottom < top;
    }

    // ============ Getters ============

    /**
     * Returns width of bounding box (right - left).
     */
    public double getWidth() {
        return _size.getWidth();
    }

    /**
     * Returns height of bounding box (top - bottom).
     */
    public double getHeight() {
        return _size.getHeight();
    }

    /**
     * Returns leftmost X coordinate.
     */
    public double getLeft() {
        return _left;
    }

    /**
     * Returns rightmost X coordinate.
     */
    public double getRight() {
        return _right;
    }

    /**
     * Returns bottommost Y coordinate.
     */
    public double getBottom() {
        return _bottom;
    }

    /**
     * Returns topmost Y coordinate.
     */
    public double getTop() {
        return _top;
    }

    /**
     * Returns center point of bounding box.
     *
     * @return new MyPoint2D at center coordinates
     */
    public MyPoint2D getCenter() {
        return new MyPoint2D((_left + _right) / 2, (_bottom + _top) / 2);
    }

    /**
     * Returns size (width and height) of bounding box.
     *
     * @return new MyDimension2D representing bounding box size
     */
    public MyDimension2D getSize() {
        return _size;
    }

    // ============ Containment Tests ============

    /**
     * Returns true if point is inside or on boundary of this bounding box.
     *
     * @param point point to test
     * @return true if left ≤ x ≤ right AND bottom ≤ y ≤ top
     * @throws IllegalArgumentException if point is null
     */
    public boolean contains(MyPoint2D point) {
        if (point == null) {
            throw new IllegalArgumentException("Point cannot be null");
        }

        double x = point.getX();
        double y = point.getY();
        return x >= _left && x <= _right && y >= _bottom && y <= _top;
    }

    /**
     * Returns true if another bounding box intersects with this one.
     *
     * @param other bounding box to test
     * @return true if bounding boxes overlap or touch
     * @throws IllegalArgumentException if other is null
     */
    public boolean intersects(MyBoundingBox2D other) {
        if (other == null) {
            throw new IllegalArgumentException("Other bounding box cannot be null");
        }

        return !(_left > other._right || _right < other._left ||
                _bottom > other._top || _top < other._bottom);
    }

    // ============ Transformation Methods ============

    /**
     * ✅ Returns new bounding box translated by given offset (dx, dy).
     * Implementation: delegates to translate(MyVector2D)
     *
     * @param dx horizontal displacement
     * @param dy vertical displacement
     * @return new MyBoundingBox2D after translation
     */
    public MyBoundingBox2D translate(double dx, double dy) {
        return translate(new MyVector2D(dx, dy));
    }

    /**
     * ✅ Returns new bounding box translated by given vector.
     *
     * @param vector displacement vector
     * @return new MyBoundingBox2D after translation
     * @throws IllegalArgumentException if vector is null
     */
    public MyBoundingBox2D translate(MyVector2D vector) {
        if (vector == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }

        return new MyBoundingBox2D(
                _left + vector.getDx(),
                _top + vector.getDy(),
                _right + vector.getDx(),
                _bottom + vector.getDy()
        );
    }

    /**
     * Returns new bounding box scaled from center by given factors.
     * Scaling is applied equally from center point.
     *
     * @param scaleX horizontal scale factor (must be positive)
     * @param scaleY vertical scale factor (must be positive)
     * @return new MyBoundingBox2D scaled from center
     * @throws IllegalArgumentException if scale factors are not positive
     */
    public MyBoundingBox2D scaleFromCenter(double scaleX, double scaleY) {
        if (!ToleranceDoubleComparator.INSTANCE.isPositive(scaleX) ||
                !ToleranceDoubleComparator.INSTANCE.isPositive(scaleY)) {
            throw new IllegalArgumentException("Scale factors must be positive");
        }

        MyPoint2D center = getCenter();
        double halfWidth = getWidth() / 2 * scaleX;
        double halfHeight = getHeight() / 2 * scaleY;

        return new MyBoundingBox2D(
                center.getX() - halfWidth,
                center.getY() + halfHeight,
                center.getX() + halfWidth,
                center.getY() - halfHeight
        );
    }

    /**
     * ✅ Returns new bounding box that expands by given vector offset.
     * Expands in all directions by vector magnitude.
     *
     * @param vector expansion vector (positive = expand outward)
     * @return new MyBoundingBox2D expanded by vector components
     * @throws IllegalArgumentException if vector is null
     */
    public MyBoundingBox2D expandBy(MyVector2D vector) {
        if (vector == null) {
            throw new IllegalArgumentException("Vector cannot be null");
        }

        return new MyBoundingBox2D(
                _left - vector.getDx(),
                _top + vector.getDy(),
                _right + vector.getDx(),
                _bottom - vector.getDy()
        );
    }

    // ============ Distance Calculations ============

    /**
     * Returns distance from point to outer boundary of this bbox.
     * If point is inside bbox, returns negative distance (how far inside).
     * If point is outside bbox, returns positive distance to closest boundary.
     *
     * @param point target point
     * @return distance from point to boundary (negative if inside, positive if outside)
     * @throws IllegalArgumentException if point is null
     */
    public double distanceToBoundary(MyPoint2D point) {
        if (point == null) {
            throw new IllegalArgumentException("Point cannot be null");
        }

        double x = point.getX();
        double y = point.getY();

        // Find closest point on boundary (clamped to bbox)
        double closestX = Math.max(_left, Math.min(x, _right));
        double closestY = Math.max(_bottom, Math.min(y, _top));

        // Distance from point to closest boundary point
        double dx = x - closestX;
        double dy = y - closestY;
        double distanceToClosest = Math.sqrt(dx * dx + dy * dy);

        // If point is inside bbox, return negative distance
        if (contains(point)) {
            // Distance to closest boundary from inside
            double distToLeft = x - _left;
            double distToRight = _right - x;
            double distToBottom = y - _bottom;
            double distToTop = _top - y;

            double minDistToBoundary = Math.min(
                    Math.min(distToLeft, distToRight),
                    Math.min(distToBottom, distToTop)
            );

            return -minDistToBoundary; // Negative = inside
        }

        return distanceToClosest; // Positive = outside
    }

    // ============ Equality and Comparison ============

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || !(obj instanceof MyBoundingBox2D)) return false;

        MyBoundingBox2D other = (MyBoundingBox2D) obj;
        return Double.doubleToLongBits(_left) == Double.doubleToLongBits(other._left) &&
                Double.doubleToLongBits(_right) == Double.doubleToLongBits(other._right) &&
                Double.doubleToLongBits(_bottom) == Double.doubleToLongBits(other._bottom) &&
                Double.doubleToLongBits(_top) == Double.doubleToLongBits(other._top);
    }

    @Override
    public int hashCode() {
        return Long.hashCode(Double.doubleToLongBits(_left)) ^
                Long.hashCode(Double.doubleToLongBits(_right)) ^
                Long.hashCode(Double.doubleToLongBits(_bottom)) ^
                Long.hashCode(Double.doubleToLongBits(_top));
    }

    @Override
    public String toString() {
        return String.format("MyBoundingBox2D[left=%.2f, right=%.2f, bottom=%.2f, top=%.2f]",
                _left, _right, _bottom, _top);
    }
}
