package geometry.assertions;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;

public interface GraphicPrimitiveAssert {
    GraphicPrimitiveAssert satisfiesGraphicPrimitiveContract();

    MyBoundingBox2D getBoundingBox();

    void translate(double dx, double dy);

    void rotateAroundCenter(double angleDegrees);

    default GraphicPrimitiveAssert preservesCenterAfterRotation(double angleDegrees) {
        MyBoundingBox2D bbox = getBoundingBox();
        MyPoint2D centerBefore = bbox.getCenter();
        rotateAroundCenter(angleDegrees);
        PointAssert.assertThatPoint(getBoundingBox().getCenter()).isCloseTo(centerBefore);
        return this;
    }

    default GraphicPrimitiveAssert satisfiesMoveByContract(double dx, double dy) {
        MyBoundingBox2D bboxBefore = getBoundingBox();
        translate(dx, dy);
        BoundingBoxAssert.assertThatBbox(getBoundingBox()).sizeUnchanged(bboxBefore);
        return this;
    }
}