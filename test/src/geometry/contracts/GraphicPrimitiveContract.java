package geometry.contracts;

import primitives.MyGraphicPrimitive2D;
import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import geometry.assertions.BoundingBoxAssert;
import geometry.assertions.PointAssert;
import org.junit.jupiter.api.Test;

public interface GraphicPrimitiveContract<T extends MyGraphicPrimitive2D> {

    T createPrimitive();

    T createPrimitiveForMoveScenario();

    T createPrimitiveForRotationScenario();

    @Test
    default void satisfiesGraphicPrimitiveContract() {
        T prim = createPrimitive();
        BoundingBoxAssert.assertThatBbox(prim.getBoundingBox()).isNotNull();
        PointAssert.assertThatPoint(prim.getBoundingBox().getCenter()).isFinite();
        BoundingBoxAssert.assertThatBbox(prim.getBoundingBox())
                .containsPoint(prim.getBoundingBox().getCenter());
    }

    @Test
    default void moveByPreservesBoundingBoxSize() {
        T prim = createPrimitiveForMoveScenario();
        MyBoundingBox2D bboxBefore = prim.getBoundingBox();
        prim.translate(5, 5);
        BoundingBoxAssert.assertThatBbox(prim.getBoundingBox()).sizeUnchanged(bboxBefore);
    }

    @Test
    default void rotateAroundCenterPreservesCenter() {
        T prim = createPrimitiveForRotationScenario();
        MyPoint2D centerBefore = prim.getBoundingBox().getCenter();
        prim.rotateAroundCenter(45);
        PointAssert.assertThatPoint(prim.getBoundingBox().getCenter()).isCloseTo(centerBefore);
    }
}