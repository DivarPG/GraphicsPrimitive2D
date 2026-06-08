package geometry.contracts;

import primitives.MyAreaGraphicPrimitive2D;
import org.junit.jupiter.api.Test;

public interface ArealPrimitiveContract<T extends MyAreaGraphicPrimitive2D> extends GraphicPrimitiveContract<T> {

    @Override
    T createPrimitive();

    @Test
    default void areaIsPositive() {
        T prim = createPrimitive();
        assert prim.getArea() > 0 : "Area must be positive";
    }

    @Test
    default void areaIsInvariantAfterTranslation() {
        T prim = createPrimitive();
        double areaBefore = prim.getArea();
        prim.translate(10, -5);
        assert prim.getArea() == areaBefore : "Area must not change after translation";
    }
}