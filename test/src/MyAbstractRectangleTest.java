import my_2D_space.MyPoint2D;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

abstract class MyAbstractRectangleTest extends MyAreaPrimitive2DTest {

    // -----------------------------------------------------------------

    protected static boolean hasParallelSide(List<MyPoint2D> vertices){
        return (vertices.get(0).getX() == vertices.get(1).getX())
                && (vertices.get(2).getX() == vertices.get(3).getX())
                && (vertices.get(0).getY() == vertices.get(1).getY())
                && (vertices.get(2).getY() == vertices.get(1).getY());
    }

    @Test
    abstract void mediumSizedPrimitive_and_inscribedInSquare();

    @Override
    abstract void fixedBoundingRectangle();

    @Test
    abstract void degeneratedIntoALine();

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Vertically extended rectangle (5.0 × 10.0),           5.0,    10.0",
            "Horizontally extended rectangle (10.0 × 5.0),         10.0,   5.0",
            "Very vertically extended rectangle (5.0 × 557.0),     5.0,    557.0",
            "Very horizontally extended rectangle (557.0 × 5.0),   557.0,  5.0"
    })
    public abstract void nonSquareAndHaveAnAreaBoundingRectangle(String description, double width, double height);
}