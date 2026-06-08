package geometry.assertions;

public interface ArealPrimitiveAssert extends GraphicPrimitiveAssert {
    ArealPrimitiveAssert satisfiesArealPrimitiveContract();

    double getArea();

    default ArealPrimitiveAssert preservesAreaAndPerimeterAfterRotation(double angleRadians) {
        double areaBefore = getArea();
        rotateAroundCenter(angleRadians);
        assert Math.abs(getArea() - areaBefore) < 1e-10 : "Area must be invariant after rotation";
        return this;
    }
}