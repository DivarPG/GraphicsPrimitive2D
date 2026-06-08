package primitives;

/**
 * Abstract base for primitives with measurable area.
 */
public abstract class MyAreaGraphicPrimitive2D extends MyGraphicPrimitive2D {

    protected double _area;

    /**
     * Returns the area of this figure.
     */
    public double getArea() {
        return _area;
    }

    protected abstract double calculateArea();
}
