package primitives;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;

import java.util.ArrayList;
import java.util.List;

public class MyPolygon extends MyAbstractPolygon {
    protected static final int MIN_VERTEX_COUNT = 3;

    public MyPolygon(List<MyPoint2D> vertices) {
        if (vertices == null)
            throw new NullPointerException("vertices cannot be null");
        if (vertices.size() < MIN_VERTEX_COUNT)
            throw new IllegalArgumentException("polygon must have at least 3 vertices");
        _vertices = vertices;
        _area = calculateArea();
        _cachedBoundingBox = null;
    }

    @Override
    public void rotateAroundCenter(double angleDegrees) {
        MyBoundingBox2D bbox = getBoundingBox();
        MyPoint2D center = bbox.getCenter();
        List<MyPoint2D> newVertices = new ArrayList<>();
        for (MyPoint2D vertex : _vertices) {
            newVertices.add(vertex.rotateAround(center, angleDegrees));
        }
        _vertices = newVertices;
        invalidateCaches();
    }

    @Override
    protected double calculateArea() {
        double area = 0.0;
        int verticesCount = getVerticesCount();
        MyPoint2D current;
        MyPoint2D next;

        for (int i = 0; i < verticesCount; i++) {
            current = _vertices.get(i);
            next = _vertices.get((i + 1) % verticesCount);
            area += current.getX() * next.getY() - next.getX() * current.getY();
        }
        area = Math.abs(area) / 2;
        return area;
    }

    @Override
    public boolean contains(MyPoint2D point) {
        if (point == null) {
            throw new NullPointerException("Point cannot be null");
        }
        //... Здесь должна быть реализация операции
        return getBoundingBox().contains(point);
    }

    @Override
    public MyBoundingBox2D getBoundingBox() {
        if (_cachedBoundingBox != null) {
            return _cachedBoundingBox;
        }

        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;

        for (MyPoint2D vertex : _vertices) {
            minX = Math.min(minX, vertex.getX());
            maxX = Math.max(maxX, vertex.getX());
            minY = Math.min(minY, vertex.getY());
            maxY = Math.max(maxY, vertex.getY());
        }

        _cachedBoundingBox = new MyBoundingBox2D(minX, maxY, maxX, minY);
        return _cachedBoundingBox;
    }

    @Override
    public void accept(GraphicPrimitiveVisitor visitor) {
        visitor.visit(this);
    }
}
