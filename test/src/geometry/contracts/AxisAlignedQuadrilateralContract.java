package geometry.contracts;

import primitives.MyAbstractRectangle;
import org.junit.jupiter.api.Test;

public interface AxisAlignedQuadrilateralContract<T extends MyAbstractRectangle> extends MutableVertexPolygonContract<T> {

    @Override
    T createPrimitive();

    T createQuadrilateralForDimensionScenario();

    @Test
    default void quadrilateralHasFourVertices() {
        T rect = createPrimitive();
        assert rect.getVerticesCount() == 4 : "Quadrilateral must have 4 vertices";
    }

    @Test
    default void widthAndHeightArePositive() {
        T rect = createPrimitive();
        assert rect.getWidth() > 0 : "Width must be positive";
        assert rect.getHeight() > 0 : "Height must be positive";
    }

    @Test
    default void sideLengthsPreservedAfterRotation() {
        T rect = createPrimitive();
        double widthBefore = rect.getWidth();
        double heightBefore = rect.getHeight();
        rect.rotateAroundCenter(90);
        assert rect.getWidth() == heightBefore : "Width should become previous height after 90° rotation";
        assert rect.getHeight() == widthBefore : "Height should become previous width after 90° rotation";
    }
}