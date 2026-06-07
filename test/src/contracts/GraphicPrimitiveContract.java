package contracts;

import MyGraphicPrimitive2D;
import MyBoundingBox2D;
import MyPoint2D;
import assertions.BoundingBoxAssert;
import assertions.PointAssert;
import org.junit.jupiter.api.Test;

public interface GraphicPrimitiveContract {

    MyGraphicPrimitive2D createGraphicPrimitive();
    MyGraphicPrimitive2D createGraphicPrimitiveForMoveScenario();

    @Test
    default void boundingBoxIsNotNull() {
        MyGraphicPrimitive2D prim = createGraphicPrimitive();
        BoundingBoxAssert.assertThatBbox(prim.getBoundingBox()).isNotNull();
    }

    @Test
    default void centerFromBoundingBoxIsFinite() {
        MyGraphicPrimitive2D prim = createGraphicPrimitive();
        MyPoint2D center = prim.getBoundingBox().getCenter();
        PointAssert.assertThatPoint(center).isFinite();
    }

    @Test
    default void centerIsInsideBoundingBox() {
        MyGraphicPrimitive2D prim = createGraphicPrimitive();
        MyBoundingBox2D bbox = prim.getBoundingBox();
        MyPoint2D center = bbox.getCenter();
        BoundingBoxAssert.assertThatBbox(bbox).containsPoint(center);
    }

    @Test
    default void movePreservesBoundingBoxSize() {
        MyGraphicPrimitive2D prim = createGraphicPrimitiveForMoveScenario();
        MyBoundingBox2D bboxBefore = prim.getBoundingBox();
        prim.translate(5, 5);
        BoundingBoxAssert.assertThatBbox(prim.getBoundingBox()).sizeUnchanged(bboxBefore);
    }
}