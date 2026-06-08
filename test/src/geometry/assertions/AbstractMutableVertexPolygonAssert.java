package geometry.assertions;

import primitives.MyAbstractPolygon;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class AbstractMutableVertexPolygonAssert<
        SELF extends AbstractMutableVertexPolygonAssert<SELF, ACTUAL>,
        ACTUAL extends MyAbstractPolygon>
        extends AbstractArealPrimitiveAssert<SELF, ACTUAL>
        implements MutableVertexPolygonAssert {

    protected AbstractMutableVertexPolygonAssert(ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    public int getVertexCount() {
        return actual.getVerticesCount();
    }

    @Override
    public SELF satisfiesMutableVertexPolygonContract() {
        satisfiesArealPrimitiveContract();
        assertThat(actual.getVerticesCount()).isGreaterThanOrEqualTo(3);
        return (SELF) this;
    }
}