import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import ru.algo.spatial.ISpatialGrid;
import ru.algo.spatial.dto.PositionComponent;
import ru.algo.spatial.exception.ObjectNotFoundException;
import ru.algo.spatial.type.ConcurrentSpatialGrid;
import ru.algo.spatial.type.SpatialGrid;
import ru.algo.spatial.type.ValidatedSpatialGrid;


public class ValidatedSpatialGridTest {

    ValidatedSpatialGrid<String> grid;

    @BeforeEach
    void setup() {
        grid = new ValidatedSpatialGrid<>(new ConcurrentSpatialGrid<>(8, 100, 100));
    }

    @Test
    public void updatePositionTest_Null() {
        final String obj1 = "hello";
        final PositionComponent addPoint = new PositionComponent(2, 1);
        final PositionComponent updatePoint = new PositionComponent(4, 5);

        grid.add(obj1, addPoint);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> grid.updatePosition(obj1, null)
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () ->  grid.updatePosition(null, updatePoint)
        );
    }

    @Test
    public void getInCellTest_Null(){
        Assertions.assertThrows(IllegalArgumentException.class, () -> grid.getInCell(null));
    }

    @Test
    public void testRemove_NotExist() {
        final String obj1 = "hello";
        grid.add(obj1, new PositionComponent(2, 1));

        Assertions.assertThrows(ObjectNotFoundException.class, () -> grid.remove("world"));
    }


}
