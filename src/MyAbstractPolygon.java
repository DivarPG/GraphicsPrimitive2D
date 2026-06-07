import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_util.ToleranceDoubleComparator;

/**
 * Abstract base for simple (non-self-intersecting) polygons.
 * Mutable polygon with 3+ points. Only translate() modifies.
 * Validates: no duplicate points, no self-intersections, no collinear vertices.
 * Uses cached bounding box and area for performance.
 * Implements Iterable<my_2D_space.MyPoint2D> for efficient vertex iteration.
 */
public abstract class MyAbstractPolygon extends MyAreaGraphicPrimitive2D implements Iterable<MyPoint2D>{

    protected MyBoundingBox2D _cachedBoundingBox;

    protected List<MyPoint2D> _vertices = new ArrayList<>();

    /**
     * Returns the vertices of this figure.
     */
    public final List<MyPoint2D> getVertices(){ return this._vertices; }

    public final int getVerticesCount(){ return this._vertices.size(); };

    @Override
    protected void invalidateCaches() {
        _cachedBoundingBox = null;
    }

    @Override
    protected void translateGeometry(double deltaX, double deltaY) {
        List<MyPoint2D> newVertices = new ArrayList<>();
        for(MyPoint2D vertex : _vertices){
            newVertices.add(vertex.translate(deltaX, deltaY));
        }
        _vertices = newVertices;
    }

    @Override
    public Iterator<MyPoint2D> iterator() {
        return _vertices.iterator();
    }

}
