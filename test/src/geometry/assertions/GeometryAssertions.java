package geometry.assertions;

import primitives.MyGraphicPrimitive2D;
import primitives.MyAreaGraphicPrimitive2D;
import primitives.MyAbstractPolygon;
import primitives.MyAbstractRectangle;

public final class GeometryAssertions {
    private GeometryAssertions() {
    }

    public static GraphicPrimitiveAssert assertThatGraphicPrimitive(MyGraphicPrimitive2D actual) {
        AssertCreationVisitor visitor = new AssertCreationVisitor();
        actual.accept(visitor);
        return visitor.getResult();
    }

    public static ArealPrimitiveAssert assertThatArealPrimitive(MyAreaGraphicPrimitive2D actual) {
        return (ArealPrimitiveAssert) assertThatGraphicPrimitive(actual);
    }

    public static MutableVertexPolygonAssert assertThatMutableVertexPolygon(MyAbstractPolygon actual) {
        return (MutableVertexPolygonAssert) assertThatGraphicPrimitive(actual);
    }

    public static AxisAlignedQuadrilateralAssert assertThatAxisAlignedQuadrilateral(MyAbstractRectangle actual) {
        return (AxisAlignedQuadrilateralAssert) assertThatGraphicPrimitive(actual);
    }
}