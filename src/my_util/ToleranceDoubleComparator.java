package my_util;

import java.util.Comparator;

/**
 * Tolerance-aware double comparator with Java Comparator integration.
 * <p>
 * Compares floating-point numbers with tolerance (epsilon-based).
 * Each value v is treated as approximately equal to any value within [v - ε, v + ε].
 * <p>
 * Implements Comparator for collections (sorting, TreeMap, TreeSet)
 * and provides static methods for geometric operations.
 * <p>
 * Epsilon = 1e-10 (0.0000000001)
 */
public final class ToleranceDoubleComparator implements Comparator<Double> {
    private static final double EPSILON = 1e-10;

    public static final ToleranceDoubleComparator INSTANCE = new ToleranceDoubleComparator();

    private ToleranceDoubleComparator() {
    }

    @Override
    public int compare(Double a, Double b) {
        if (a == null && b == null) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a.doubleValue(), b.doubleValue());
    }

    /**
     * Compares two double values for equality with tolerance.
     * Returns true if |a - b| <= EPSILON.
     *
     * @param a first value
     * @param b second value
     * @return true if values are approximately equal within tolerance
     */
    public static boolean equals(double a, double b) {
        return Math.abs(a - b) <= EPSILON;
    }

    /**
     * Checks if a > b with tolerance.
     * Returns true if (a - b) > EPSILON.
     *
     * @param a first value
     * @param b second value
     * @return true if a is significantly greater than b
     */
    public static boolean greater(double a, double b) {
        return (a - b) > EPSILON;
    }

    /**
     * Checks if a < b with tolerance.
     * Returns true if (b - a) > EPSILON.
     *
     * @param a first value
     * @param b second value
     * @return true if a is significantly less than b
     */
    public static boolean less(double a, double b) {
        return (b - a) > EPSILON;
    }

    /**
     * Checks if a >= b with tolerance.
     * Returns true if NOT (b - a) > EPSILON.
     *
     * @param a first value
     * @param b second value
     * @return true if a is greater than or approximately equal to b
     */
    public static boolean greaterOrEqual(double a, double b) {
        return !less(a, b);
    }

    /**
     * Checks if a <= b with tolerance.
     * Returns true if NOT (a - b) > EPSILON.
     *
     * @param a first value
     * @param b second value
     * @return true if a is less than or approximately equal to b
     */
    public static boolean lessOrEqual(double a, double b) {
        return !greater(a, b);
    }

    /**
     * Checks if value is approximately zero.
     * Returns true if |value| <= EPSILON.
     *
     * @param value value to check
     * @return true if value is close to zero
     */
    public static boolean isZero(double value) {
        return Math.abs(value) <= EPSILON;
    }

    /**
     * Checks if value is positive with tolerance.
     * Returns true if value > EPSILON.
     *
     * @param value value to check
     * @return true if value is significantly positive
     */
    public static boolean isPositive(double value) {
        return value > EPSILON;
    }

    /**
     * Checks if value is negative with tolerance.
     * Returns true if value < -EPSILON.
     *
     * @param value value to check
     * @return true if value is significantly negative
     */
    public static boolean isNegative(double value) {
        return value < -EPSILON;
    }

    /**
     * Checks if value is non-negative with tolerance.
     * Returns true if value >= -EPSILON.
     *
     * @param value value to check
     * @return true if value is non-negative within tolerance
     */
    public static boolean isNonNegative(double value) {
        return value >= -EPSILON;
    }

    /**
     * Returns minimum of two values (standard comparison, no tolerance).
     * Uses Double.compare for IEEE 754 compliance.
     *
     * @param a first value
     * @param b second value
     * @return minimum value
     */
    public static double min(double a, double b) {
        return Double.compare(a, b) <= 0 ? a : b;
    }

    /**
     * Returns maximum of two values (standard comparison, no tolerance).
     * Uses Double.compare for IEEE 754 compliance.
     *
     * @param a first value
     * @param b second value
     * @return maximum value
     */
    public static double max(double a, double b) {
        return Double.compare(a, b) >= 0 ? a : b;
    }

    /**
     * Compares two double values respecting sign and tolerance.
     * Returns -1, 0, or 1 based on tolerance-aware comparison.
     *
     * @param a first value
     * @param b second value
     * @return -1 if a < b, 0 if a ~= b, 1 if a > b (within tolerance)
     */
    public static int compare(double a, double b) {
        if (equals(a, b)) return 0;
        if (less(a, b)) return -1;
        return 1;
    }

    /**
     * Returns the epsilon value used for tolerance comparisons.
     *
     * @return EPSILON value (1e-10)
     */
    public static double getEpsilon() {
        return EPSILON;
    }
}