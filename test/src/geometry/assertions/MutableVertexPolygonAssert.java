package geometry.assertions;

public interface MutableVertexPolygonAssert extends ArealPrimitiveAssert {
    MutableVertexPolygonAssert satisfiesMutableVertexPolygonContract();

    int getVertexCount();

    default MutableVertexPolygonAssert preservesVertexCountAfterRotation(double angleRadians) {
        int countBefore = getVertexCount();
        rotateAroundCenter(angleRadians);
        assert getVertexCount() == countBefore : "Vertex count must be invariant after rotation";
        return this;
    }
}