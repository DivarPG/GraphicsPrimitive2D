package my_2D_space;

import my_util.ToleranceDoubleComparator;

import java.util.Comparator;

/**
 * Immutable 2D dimension (width and height).
 * Constraints: both dimensions must be positive.
 * Uses my_util.ToleranceDoubleComparator for tolerance-aware validation.
 */
public class MyDimension2D {
    private final double _width;
    private final double _height;

    /**
     * Comparator for my_2D_space.MyDimension2D that compares by width first, then height.
     * Uses tolerance-aware comparisons via Double.compare().
     */
    public static final Comparator<MyDimension2D> COMPARATOR = (d1, d2) -> {
        if (d1 == null && d2 == null) return 0;
        if (d1 == null) return -1;
        if (d2 == null) return 1;

        int widthComp = Double.compare(d1._width, d2._width);
        return widthComp != 0 ? widthComp : Double.compare(d1._height, d2._height);
    };

    /**
     * Constructs dimensions of given size.
     *
     * @throws IllegalArgumentException if width or height is not positive
     */
    public MyDimension2D(double width, double height) {
        if (!ToleranceDoubleComparator.isPositive(width) || !ToleranceDoubleComparator.isPositive(height)) {
            throw new IllegalArgumentException("Width and height must be positive");
        }

        _width = width;
        _height = height;
    }

    public double getWidth() {
        return _width;
    }

    public double getHeight() {
        return _height;
    }

    @Override
    public String toString() {
        return String.format("my_2D_space.MyDimension2D(%.2f × %.2f)", _width, _height);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        MyDimension2D other = (MyDimension2D) obj;
        return Double.doubleToLongBits(_width) == Double.doubleToLongBits(other._width)
                && Double.doubleToLongBits(_height) == Double.doubleToLongBits(other._height);
    }

    @Override
    public int hashCode() {
        return Long.hashCode(Double.doubleToLongBits(_width))
                ^ Long.hashCode(Double.doubleToLongBits(_height));
    }
}