package geometry.assertions;

import primitives.MyAbstractRectangle;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class AbstractAxisAlignedQuadrilateralAssert<
        SELF extends AbstractAxisAlignedQuadrilateralAssert<SELF, ACTUAL>,
        ACTUAL extends MyAbstractRectangle>
        extends AbstractMutableVertexPolygonAssert<SELF, ACTUAL>
        implements AxisAlignedQuadrilateralAssert {

    protected AbstractAxisAlignedQuadrilateralAssert(ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    public double getWidth() {
        return actual.getWidth();
    }

    @Override
    public double getHeight() {
        return actual.getHeight();
    }

    @Override
    public SELF satisfiesAxisAlignedQuadrilateralContract() {
        satisfiesMutableVertexPolygonContract();
        assertThat(actual.getVerticesCount()).isEqualTo(4);
        assertThat(actual.getWidth()).isGreaterThan(0);
        assertThat(actual.getHeight()).isGreaterThan(0);
        return (SELF) this;
    }
}