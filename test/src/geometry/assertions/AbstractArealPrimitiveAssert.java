package geometry.assertions;

import primitives.MyAreaGraphicPrimitive2D;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class AbstractArealPrimitiveAssert<
        SELF extends AbstractArealPrimitiveAssert<SELF, ACTUAL>,
        ACTUAL extends MyAreaGraphicPrimitive2D>
        extends AbstractGraphicPrimitiveAssert<SELF, ACTUAL>
        implements ArealPrimitiveAssert {

    protected AbstractArealPrimitiveAssert(ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    public double getArea() {
        return actual.getArea();
    }

    @Override
    public SELF satisfiesArealPrimitiveContract() {
        satisfiesGraphicPrimitiveContract();
        assertThat(actual.getArea()).isGreaterThan(0);
        return (SELF) this;
    }
}