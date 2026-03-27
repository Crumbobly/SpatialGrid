import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.algo.spatial.ISpatialGrid;
import ru.algo.spatial.dto.PositionComponent;
import ru.algo.spatial.type.ConcurrentSpatialGrid;
import ru.algo.spatial.type.SpatialGrid;
import ru.algo.spatial.type.ValidatedSpatialGrid;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class SpatialGridTest {


    private static Stream<Arguments> provideGridImplementations() {
        return Stream.of(
                Arguments.of(new SpatialGrid<>(8, 100, 100)),
                Arguments.of(new ConcurrentSpatialGrid<>(8, 100, 100)),
                Arguments.of(new ValidatedSpatialGrid<>(
                        new ConcurrentSpatialGrid<>(8, 100, 100))
                )
        );
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void testAdd(ISpatialGrid<String> grid) {
        final String obj1 = "hello";
        final String obj2 = "world ";
        final PositionComponent addPoint1 = new PositionComponent(2, 1);
        final PositionComponent addPoint2 = new PositionComponent(52, 12);
        grid.add(obj1, addPoint1);
        grid.add(obj2, addPoint2);

        Assertions.assertEquals(
                grid.getEntities(),
                Map.of(obj1, addPoint1, obj2, addPoint2)
        );
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void testAdd_Negative(ISpatialGrid<String> grid) {
        final String obj1 = "!";
        final PositionComponent addPoint1 = new PositionComponent(-100, -100);

        Assertions.assertThrows(IllegalArgumentException.class, () -> grid.add(obj1, addPoint1));
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void testRemove(ISpatialGrid<String> grid) {
        final String obj1 = "hello";
        grid.add(obj1, new PositionComponent(2, 1));

        grid.remove(obj1);
        Assertions.assertEquals(0, grid.getEntities().size());
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void updatePositionTest(ISpatialGrid<String> grid) {
        final String obj1 = "hello";
        final PositionComponent addPoint = new PositionComponent(2, 1);
        final PositionComponent updatePoint = new PositionComponent(4, 5);

        grid.add(obj1, addPoint);
        grid.updatePosition(obj1, updatePoint);

        Assertions.assertEquals(Map.of(obj1, updatePoint), grid.getEntities());
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void updatePositionTest_Negative(ISpatialGrid<String> grid) {
        final String obj1 = "hello";
        final PositionComponent addPoint = new PositionComponent(2, 1);
        final PositionComponent updatePoint = new PositionComponent(-10, 1);

        grid.add(obj1, addPoint);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () ->  grid.updatePosition(obj1, updatePoint)
        );
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void containsTest(ISpatialGrid<String> grid) {
        final String obj1 = "hello";
        final PositionComponent addPoint = new PositionComponent(2, 1);

        grid.add(obj1, addPoint);
        Assertions.assertTrue(grid.contains(obj1));
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void containsTest_NotExist(ISpatialGrid<String> grid) {
        final String obj1 = "hello";
        final String obj2 = "world";
        final PositionComponent addPoint = new PositionComponent(2, 1);

        grid.add(obj1, addPoint);
        Assertions.assertFalse(grid.contains(obj2));
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInCellTest(ISpatialGrid<String> grid){
        final String obj = "hello";
        final PositionComponent addPoint = new PositionComponent(4, 2);
        grid.add(obj, addPoint);

        final PositionComponent searchPoint1 = new PositionComponent(5, 5);
        final PositionComponent searchPoint2 = new PositionComponent(1, 2);

        final List<String> lst1 = grid.getInCell(searchPoint1);
        final List<String> lst2 = grid.getInCell(searchPoint2);

        Assertions.assertEquals(List.of(obj), lst1);
        Assertions.assertEquals(List.of(obj), lst2);
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInCellTest_ManyCells(ISpatialGrid<String> grid){
        final String obj1 = "hello";
        final String obj2 = "world";
        final PositionComponent addPoint1 = new PositionComponent(4, 2);
        final PositionComponent addPoint2 = new PositionComponent(16, 2);
        grid.add(obj1, addPoint1);
        grid.add(obj2, addPoint2);

        final PositionComponent searchPoint1 = new PositionComponent(5, 5);
        final PositionComponent searchPoint2 = new PositionComponent(17, 3);
        final PositionComponent searchPoint3 = new PositionComponent(15, 2);
        final List<String> lst1 = grid.getInCell(searchPoint1);
        final List<String> lst2 = grid.getInCell(searchPoint2);
        final List<String> lst3 = grid.getInCell(searchPoint3);

        Assertions.assertEquals(List.of(obj1), lst1);
        Assertions.assertEquals(List.of(obj2), lst2);
        Assertions.assertEquals(List.of(), lst3);

    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInCellTest_Negative(ISpatialGrid<String> grid){
        final PositionComponent cellPoint = new PositionComponent(-1, -4);

        Assertions.assertThrows(IllegalArgumentException.class, () -> grid.getInCell(cellPoint));
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInCellTest_NonExist(ISpatialGrid<String> grid){
        final PositionComponent cellPoint = new PositionComponent(0, 0);
        final List<String> lst = grid.getInCell(cellPoint);

        Assertions.assertEquals(0, lst.size());
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getPositionTest(ISpatialGrid<String> grid){
        final String obj1 = "hello";
        final String obj2 = "world";
        final PositionComponent addPoint1 = new PositionComponent(4, 2);
        final PositionComponent addPoint2 = new PositionComponent(46, 1);
        grid.add(obj1, addPoint1);
        grid.add(obj2, addPoint2);

        Assertions.assertEquals(addPoint1, grid.getPosition(obj1));
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getPositionTest_NotExist(ISpatialGrid<String> grid){
        final String obj1 = "hello";
        final String obj2 = "world";
        final PositionComponent addPoint1 = new PositionComponent(4, 2);
        grid.add(obj1, addPoint1);

        Assertions.assertNull(grid.getPosition(obj2));
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInRectTest(ISpatialGrid<String> grid) {
        grid.add("1", new PositionComponent(1,1));
        grid.add("2", new PositionComponent(2,3));
        grid.add("3", new PositionComponent(11,10));
        grid.add("4", new PositionComponent(5,6));
        grid.add("5", new PositionComponent(8,9));
        grid.add("6", new PositionComponent(12,12));

        final PositionComponent p1 = new PositionComponent(0, 0);
        final PositionComponent p2 = new PositionComponent(3, 6);

        Assertions.assertEquals(
                Set.of("1", "2", "3", "4", "5", "6"),
                new HashSet<>(grid.getInRect(p1, p2)));

    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInRectTest2(ISpatialGrid<String> grid) {
        grid.add("1", new PositionComponent(1,1));
        grid.add("2", new PositionComponent(2,3));
        grid.add("3", new PositionComponent(11,10));
        grid.add("4", new PositionComponent(5,6));
        grid.add("5", new PositionComponent(8,9));
        grid.add("6", new PositionComponent(12,12));


        final PositionComponent p1 = new PositionComponent(90, 90);
        final PositionComponent p2 = new PositionComponent(99, 99);

        Assertions.assertEquals(
                List.of(),
                grid.getInRect(p1, p2));

    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInRectTest3(ISpatialGrid<String> grid) {
        grid.add("1", new PositionComponent(4,4));
        grid.add("2", new PositionComponent(14,14));
        grid.add("3", new PositionComponent(16,16));

        final PositionComponent p1 = new PositionComponent(0, 0);
        final PositionComponent p2 = new PositionComponent(10, 10);

        Assertions.assertEquals(
                List.of("1", "2", "3"),
                grid.getInRect(p1, p2));

    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInRectTest_Negative(ISpatialGrid<String> grid) {

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> grid.getInRect(
                        new PositionComponent(-1, -1),
                        new PositionComponent(10, 10)
                )
        );


        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> grid.getInRect(
                        new PositionComponent(7, 2),
                        new PositionComponent(101, 101)
                )
        );

    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInPositionTest(ISpatialGrid<String> grid){
        grid.add("1", new PositionComponent(1,1));
        grid.add("2", new PositionComponent(2,3));
        grid.add("3", new PositionComponent(2,3));

        Assertions.assertEquals(List.of("1"), grid.getInPosition(new PositionComponent(1,1)));
        Assertions.assertEquals(List.of("2", "3"), grid.getInPosition(new PositionComponent(2,3)));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> grid.getInPosition(new PositionComponent(101, 101))
        );
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getEntityCountInCellTest(ISpatialGrid<String> grid){
        grid.add("1", new PositionComponent(1,1));
        grid.add("2", new PositionComponent(2,3));
        grid.add("3", new PositionComponent(2,3));

        Assertions.assertEquals(3, grid.getEntityCountInCell(new PositionComponent(2,2)));
        Assertions.assertEquals(0, grid.getEntityCountInCell(new PositionComponent(55,22)));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> grid.getEntityCountInCell(new PositionComponent(-1, -1))
        );
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInRadiusTest(ISpatialGrid<String> grid){
        final PositionComponent center = new PositionComponent(10,10);
        final float radius = 10;

        grid.add("1", new PositionComponent(1,1));
        grid.add("2", new PositionComponent(23,5));
        grid.add("3", new PositionComponent(10,0));
        grid.add("4", new PositionComponent(0,0));
        grid.add("5", new PositionComponent(20,20));
        grid.add("6", new PositionComponent(10,10));
        grid.add("7", new PositionComponent(7,5));

        final List<String> expected = List.of("3", "6", "7");
        final List<String> actual = grid.getInRadius(center, radius);

        final Set<String> expectedSet = new HashSet<>(expected);
        final Set<String> actualSet = new HashSet<>(actual);

        Assertions.assertEquals(expectedSet, actualSet);
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInRadiusSpatialHashTest(ISpatialGrid<String> grid) {

        final PositionComponent center = new PositionComponent(15, 15);
        final float radius = 12.0f;

        grid.add("1", new PositionComponent(12, 12));
        grid.add("2", new PositionComponent(18, 18));
        grid.add("3", new PositionComponent(22, 15));
        grid.add("4", new PositionComponent(15, 22));
        grid.add("5", new PositionComponent(22, 22));
        grid.add("6", new PositionComponent(15, 27));

        grid.add("7", new PositionComponent(35, 15));
        grid.add("8", new PositionComponent(15, 35));
        grid.add("9", new PositionComponent(15, 28));
        grid.add("10", new PositionComponent(35, 35));
        grid.add("11", new PositionComponent(25, 5));


        final List<String> expected = List.of("1", "2", "3", "4", "5", "6");
        final List<String> actual = grid.getInRadius(center, radius);

        final Set<String> expectedSet = new HashSet<>(expected);
        final Set<String> actualSet = new HashSet<>(actual);

        Assertions.assertEquals(expectedSet, actualSet);
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void getInRadiusTest3(ISpatialGrid<String> grid){
        final PositionComponent center = new PositionComponent(-1,0);
        final float radius = 10;

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> grid.getInRadius(center, radius)
        );
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void findNearestTest(ISpatialGrid<String> grid){
        grid.add("1", new PositionComponent(12, 12));

        grid.add("2", new PositionComponent(16, 16));
        grid.add("3", new PositionComponent(7, 7));

        Assertions.assertEquals("2", grid.findNearest("1", x -> true));
    }

    @ParameterizedTest
    @MethodSource("provideGridImplementations")
    public void findNearestTest2(ISpatialGrid<String> grid) {

        grid.add("source", new PositionComponent(15, 15));

        grid.add("close_friendly", new PositionComponent(17, 15));
        grid.add("nearest_enemy", new PositionComponent(22, 15));
        grid.add("far_enemy", new PositionComponent(15, 25));
        grid.add("distant_enemy", new PositionComponent(35, 35));

        final Predicate<String> isEnemyFilter = id -> !id.equals("close_friendly");

        Assertions.assertEquals("nearest_enemy", grid.findNearest("source", isEnemyFilter));
    }


}
