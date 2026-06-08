package primitives;

import my_2D_space.MyBoundingBox2D;
import my_2D_space.MyPoint2D;
import my_util.ToleranceDoubleComparator;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.within;

/**
 * Abstract base for rectangles.
 * <p>
 * Axis-aligned rectangle defined by left-top corner and size.
 * Optimized area and containment operations.
 */
public abstract class MyAbstractRectangle extends MyAbstractPolygon {

    public double getHeight() {
        return getLeftTop().getY() - getRightBottom().getY();
    }

    public double getWidth() {
        return getRightBottom().getX() - getLeftTop().getX();
    }

    public MyPoint2D getLeftTop() {
        double minX = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (MyPoint2D v : _vertices) {
            minX = Math.min(minX, v.getX());
            maxY = Math.max(maxY, v.getY());
        }
        return new MyPoint2D(minX, maxY);
    }

    public MyPoint2D getRightBottom() {
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        for (MyPoint2D v : _vertices) {
            maxX = Math.max(maxX, v.getX());
            minY = Math.min(minY, v.getY());
        }
        return new MyPoint2D(maxX, minY);
    }

    public MyAbstractRectangle(MyPoint2D leftTop, MyPoint2D rightBottom) {
        if (leftTop == null || rightBottom == null) {
            throw new NullPointerException("Corners cannot be null");
        }

        // Validate rectangle invariants
        if (leftTop.getX() >= rightBottom.getX() ||
                leftTop.getY() <= rightBottom.getY()) {
            throw new IllegalArgumentException("Bottom-right must be southeast of top-left");
        }
        resolveLeftBottomRightTop(leftTop, rightBottom);
        _area = calculateArea();
        _cachedBoundingBox = null;
    }

    public MyAbstractRectangle(double width, double height, MyPoint2D leftTop) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be positive");
        }
        if (leftTop == null) {
            throw new NullPointerException("left top corner cannot be null");
        }
        resolveVerticesFromSizeAndLeftTop(width, height, leftTop);
        _area = calculateArea();
        _cachedBoundingBox = null;
    }

    protected void resolveLeftBottomRightTop(MyPoint2D leftTop, MyPoint2D rightBottom) {
        MyPoint2D leftBottom = new MyPoint2D(leftTop.getX(), rightBottom.getY());
        MyPoint2D rightTop = new MyPoint2D(rightBottom.getX(), leftTop.getY());
        _vertices.add(leftBottom);
        _vertices.add(leftTop);
        _vertices.add(rightTop);
        _vertices.add(rightBottom);
    }

    protected void resolveVerticesFromSizeAndLeftTop(double width, double height, MyPoint2D leftTop) {
        MyPoint2D leftBottom = new MyPoint2D(leftTop.getX(), leftTop.getY() - height);
        MyPoint2D rightTop = new MyPoint2D(leftTop.getX() + width, leftTop.getY());
        MyPoint2D rightBottom = new MyPoint2D(rightTop.getX(), leftBottom.getY());

        _vertices.add(leftBottom);
        _vertices.add(leftTop);
        _vertices.add(rightTop);
        _vertices.add(rightBottom);
    }

    @Override
    public boolean contains(MyPoint2D point) {
        if (point == null) {
            throw new NullPointerException("Point cannot be null");
        }

        boolean contains = true;

        if (ToleranceDoubleComparator.greater(getLeftTop().getX(), point.getX())
                || ToleranceDoubleComparator.less(getRightBottom().getX(), point.getX()))
            contains = false;

        if (ToleranceDoubleComparator.less(getLeftTop().getY(), point.getY())
                || ToleranceDoubleComparator.greater(getRightBottom().getY(), point.getY()))
            contains = false;

        return contains;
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

        for (MyPoint2D v : _vertices) {
            minX = Math.min(minX, v.getX());
            maxX = Math.max(maxX, v.getX());
            minY = Math.min(minY, v.getY());
            maxY = Math.max(maxY, v.getY());
        }

        _cachedBoundingBox = new MyBoundingBox2D(minX, maxY, maxX, minY);
        return _cachedBoundingBox;
    }

    @Override
    public void rotateAroundCenter(double angleDegrees) {
        MyBoundingBox2D bbox = getBoundingBox();
        MyPoint2D center = bbox.getCenter();

        // Поворачиваем все вершины вокруг центра
        List<MyPoint2D> rotated = new ArrayList<>();
        for (MyPoint2D vertex : _vertices) {
            rotated.add(vertex.rotateAround(center, angleDegrees));
        }

        // Строим новый bounding box, охватывающий все повёрнутые точки
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (MyPoint2D v : rotated) {
            minX = Math.min(minX, v.getX());
            maxX = Math.max(maxX, v.getX());
            minY = Math.min(minY, v.getY());
            maxY = Math.max(maxY, v.getY());
        }

        // Устанавливаем вершины как углы нового осе‑выровненного прямоугольника
        MyPoint2D leftTop = new MyPoint2D(minX, maxY);
        MyPoint2D rightTop = new MyPoint2D(maxX, maxY);
        MyPoint2D rightBottom = new MyPoint2D(maxX, minY);
        MyPoint2D leftBottom = new MyPoint2D(minX, minY);

        _vertices.clear();
        _vertices.add(leftTop);
        _vertices.add(rightTop);
        _vertices.add(rightBottom);
        _vertices.add(leftBottom);

        invalidateCaches();
    }
}