package primitives;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;

/**
 * Abstract base for all 2D graphic primitives.
 * Mutable primitives with Template Method pattern for translate().
 * <p>
 * Template Method:
 * translate() calls translateGeometry() then invalidateCaches()
 * Subclasses override these protected methods, not translate().
 */
public abstract class MyGraphicPrimitive2D {

    /**
     * Template Method: translate with automatic cache invalidation.
     * This method calls translateGeometry() then invalidateCaches().
     * DO NOT OVERRIDE. Override translateGeometry() instead.
     */
    public final void translate(double deltaX, double deltaY) {
        translateGeometry(deltaX, deltaY);
        invalidateCaches();
    }

    public abstract void rotateAroundCenter(double angleDegrees);

    /**
     * Translates geometric data (points, centers, etc.) by (deltaX, deltaY).
     * Subclasses implement geometric movement here.
     *
     * @param deltaX horizontal offset
     * @param deltaY vertical offset
     */
    protected abstract void translateGeometry(double deltaX, double deltaY);

    /**
     * Invalidates all cached computed values.
     * Called automatically after translateGeometry().
     * Override if subclass has caches (bounding box, area, etc.).
     * Default: no caches.
     */
    protected void invalidateCaches() {
        // Override in subclasses that have caches
    }

    /**
     * Returns true if this primitive contains the point (including boundary).
     *
     * @throws NullPointerException if point is null
     */
    public abstract boolean contains(MyPoint2D point);

    /**
     * Returns the axis-aligned bounding box of this primitive.
     */
    public abstract MyBoundingBox2D getBoundingBox();

    public abstract void accept(GraphicPrimitiveVisitor visitor);
}
