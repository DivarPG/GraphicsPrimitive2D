package geometry.contracts;

import primitives.MyAbstractPolygon;
import org.junit.jupiter.api.Test;

public interface MutableVertexPolygonContract<T extends MyAbstractPolygon> extends ArealPrimitiveContract<T> {

    @Override
    T createPrimitive();

    T createPolygonForRotationScenario();

    @Test
    default void polygonHasAtLeastThreeVertices() {
        T poly = createPrimitive();
        assert poly.getVerticesCount() >= 3 : "Polygon must have at least 3 vertices";
    }

    @Test
    default void vertexCountIsInvariantAfterRotation() {
        T poly = createPolygonForRotationScenario();
        int countBefore = poly.getVerticesCount();
        poly.rotateAroundCenter(90);
        assert poly.getVerticesCount() == countBefore : "Vertex count must not change after rotation";
    }
}