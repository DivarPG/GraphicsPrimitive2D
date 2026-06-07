import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

abstract class MyAbstractPolygonTest extends MyAreaPrimitive2DTest {

    // -----------------------------------------------------------------
    @Override
    abstract void standardPrimitiveWithBoundingBoxCenterAtVariousPositions(String description, double centerX, double centerY);

    @Override
    abstract void mediumSizedPrimitive_and_inscribedInSquare();

    @Override
    abstract void degeneratedIntoAPoint();

    @Override
    abstract void fixedBoundingRectangle();

    @Override
    abstract void standardDisplacementDifferentDirections(String description, double angle);

    @Override
    abstract void variousDisplacementScalesInStandardDirection(String description, double scale);

    @Test
    abstract void degeneratedIntoALine();
    // -----------------------------------------------------------------

}