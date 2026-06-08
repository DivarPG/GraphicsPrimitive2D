package geometry;

import primitives.MyCircle;
import primitives.MyLineSegment;
import primitives.MyRectangle;
import primitives.MySquare;
import primitives.MyPolygon;
import primitives.MyGraphicPrimitive2D;
import primitives.MyAreaGraphicPrimitive2D;
import primitives.MyAbstractPolygon;
import primitives.MyAbstractRectangle;
import my_2D_space.MyPoint2D;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static geometry.assertions.GeometryAssertions.*;

class SubstitutionScenariosTest {

    @Test
    void everyGraphicPrimitiveCanBeUsedThroughGraphicPrimitiveReference() {
        List<MyGraphicPrimitive2D> primitives = List.of(
                new MyCircle(new MyPoint2D(0, 0), 5.0),
                new MyLineSegment(new MyPoint2D(0, 0), new MyPoint2D(10, 1)),
                new MyRectangle(new MyPoint2D(0, 5), new MyPoint2D(10, 0)),
                new MySquare(new MyPoint2D(0, 10), new MyPoint2D(10, 0)),
                new MyPolygon(Arrays.asList(
                        new MyPoint2D(0, 0),
                        new MyPoint2D(0, 10),
                        new MyPoint2D(10, 10),
                        new MyPoint2D(10, 0)))
        );

        for (MyGraphicPrimitive2D primitive : primitives) {
            assertThatGraphicPrimitive(primitive)
                    .satisfiesGraphicPrimitiveContract()
                    .satisfiesMoveByContract(5, -2)
                    .preservesCenterAfterRotation(90)
                    .satisfiesGraphicPrimitiveContract();
        }
    }

    @Test
    void everyArealPrimitiveCanBeUsedThroughArealPrimitiveReference() {
        List<MyAreaGraphicPrimitive2D> primitives = List.of(
                new MyCircle(new MyPoint2D(0, 0), 5.0),
                new MyRectangle(new MyPoint2D(0, 5), new MyPoint2D(10, 0)),
                new MySquare(new MyPoint2D(0, 10), new MyPoint2D(10, 0)),
                new MyPolygon(Arrays.asList(
                        new MyPoint2D(0, 0),
                        new MyPoint2D(0, 10),
                        new MyPoint2D(10, 10),
                        new MyPoint2D(10, 0)))
        );

        for (MyAreaGraphicPrimitive2D primitive : primitives) {
            assertThatArealPrimitive(primitive)
                    .satisfiesArealPrimitiveContract()
                    .preservesAreaAndPerimeterAfterRotation(90)
                    .satisfiesArealPrimitiveContract();
        }
    }

    @Test
    void everyMutableVertexPolygonCanBeUsedThroughPolygonReference() {
        List<MyAbstractPolygon> polygons = List.of(
                new MyRectangle(new MyPoint2D(0, 5), new MyPoint2D(10, 0)),
                new MySquare(new MyPoint2D(0, 10), new MyPoint2D(10, 0)),
                new MyPolygon(Arrays.asList(
                        new MyPoint2D(0, 0),
                        new MyPoint2D(0, 10),
                        new MyPoint2D(10, 10),
                        new MyPoint2D(10, 0)))
        );

        for (MyAbstractPolygon polygon : polygons) {
            assertThatMutableVertexPolygon(polygon)
                    .satisfiesMutableVertexPolygonContract()
                    .preservesVertexCountAfterRotation(90)
                    .satisfiesMutableVertexPolygonContract();
        }
    }

    @Test
    void everyQuadrilateralCanBeUsedThroughQuadrilateralReference() {
        List<MyAbstractRectangle> quadrilaterals = List.of(
                new MyRectangle(new MyPoint2D(0, 5), new MyPoint2D(10, 0)),
                new MySquare(new MyPoint2D(0, 10), new MyPoint2D(10, 0))
        );

        for (MyAbstractRectangle quadrilateral : quadrilaterals) {
            assertThatAxisAlignedQuadrilateral(quadrilateral)
                    .satisfiesAxisAlignedQuadrilateralContract()
                    .preservesSideLengthsAfterRotation(90)
                    .satisfiesAxisAlignedQuadrilateralContract();
        }
    }
}