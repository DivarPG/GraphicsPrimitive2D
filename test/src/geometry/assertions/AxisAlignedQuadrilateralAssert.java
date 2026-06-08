package geometry.assertions;

import static org.assertj.core.api.Assertions.*;

public interface AxisAlignedQuadrilateralAssert extends MutableVertexPolygonAssert {
    AxisAlignedQuadrilateralAssert satisfiesAxisAlignedQuadrilateralContract();

    double getWidth();

    double getHeight();

    default AxisAlignedQuadrilateralAssert preservesSideLengthsAfterRotation(double angleRadians) {
        double wBefore = getWidth();
        double hBefore = getHeight();
        rotateAroundCenter(angleRadians);
        assertThat(getWidth()).as("Width should become previous height").isCloseTo(hBefore, within(0.0001));
        assertThat(getHeight()).as("Height should become previous width").isCloseTo(wBefore, within(0.0001));
        return this;
    }
}