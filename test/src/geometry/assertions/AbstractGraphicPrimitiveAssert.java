package geometry.assertions;

import primitives.MyGraphicPrimitive2D;
import my_2D_space.MyBoundingBox2D;
import org.assertj.core.api.AbstractAssert;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class AbstractGraphicPrimitiveAssert<
        SELF extends AbstractGraphicPrimitiveAssert<SELF, ACTUAL>,
        ACTUAL extends MyGraphicPrimitive2D>
        extends AbstractAssert<SELF, ACTUAL>
        implements GraphicPrimitiveAssert {

    protected AbstractGraphicPrimitiveAssert(ACTUAL actual, Class<?> selfType) {
        super(actual, selfType);
    }

    @Override
    public MyBoundingBox2D getBoundingBox() {
        return actual.getBoundingBox();
    }

    @Override
    public void translate(double dx, double dy) {
        actual.translate(dx, dy);
    }

    @Override
    public void rotateAroundCenter(double angleDegrees) {
        actual.rotateAroundCenter(angleDegrees);
    }

    @Override
    public GraphicPrimitiveAssert satisfiesGraphicPrimitiveContract() {
        isNotNull();
        assertThat(actual.getBoundingBox()).isNotNull();
        return this;
    }

    protected SELF myself() {
        return (SELF) this;
    }
}