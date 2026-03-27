package ru.algo.spatial.type;

import ru.algo.spatial.ISpatialGrid;
import ru.algo.spatial.dto.PositionComponent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Реализация {@link SpatialGrid}
 *
 * @param <T> - тип хранимых объектов
 */
public class SpatialGrid<T> implements ISpatialGrid<T> {

    private final int CELL_SIZE;
    private final int MAX_WIDTH;
    private final int MAX_HEIGHT;

    private final Map<Long, List<T>> spatialGrid = new HashMap<>();
    private final Map<T, PositionComponent> positions = new HashMap<>();
    private int totalEntityCount = 0;

    public SpatialGrid(int cellSize, int maxWidth, int maxHeight) {
        CELL_SIZE = cellSize;
        MAX_WIDTH = maxWidth;
        MAX_HEIGHT = maxHeight;
    }

    /**
     * Метод для кодирования двух int чисел в одно long число.
     *
     * @param x координата x
     * @param y координата y
     * @return число, где первые 32 бита - x, а вторые 32 бита - y
     */
    protected long getKeyByPosition(int x, int y) {

        int cellX = x / CELL_SIZE;
        int cellY = y / CELL_SIZE;

        return (((long) cellX) << 32) | (cellY & 0xffffffffL);
    }

    /**
     * Метод для кодирования двух int чисел в одно long число - ключ.
     * Исходные числа масштабируются в размер ячейки.
     *
     * @see #getCellPosition
     * @param position пара координат
     * @return число, где первые 32 бита - x, а вторые 32 бита - y
     */
    protected long getKeyByPosition(PositionComponent position) {
        return getKeyByPosition(position.x(), position.y());
    }

    /**
     * Метод, обратный методу {@code getKeyByPosition}.
     *
     * @see #getKeyByPosition
     * @param key - ключ-число ячейки
     * @return {@code PositionComponent} левого верхнего угла ячейки, соответствующий {@code key}
     */
    protected PositionComponent getCellPosition(long key) {
        int x = (int) (key >>> 32);
        int y = (int) (key & 0xffffffffL);
        return new PositionComponent(x * CELL_SIZE, y * CELL_SIZE);
    }

    /**
     * Метод для вычисления всех ячеек вокруг данной.
     *
     * @param key ключ-число ячейки
     * @return {@code List<Long>} ключи-числа всех ячеек вокруг данной
     */
    protected List<Long> getCellsAroundCell(long key) {

        final PositionComponent leftTop = getCellPosition(key);
        final List<Long> keyList = new ArrayList<>();

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i != 0 || j != 0) {

                    final int cellX = leftTop.x() + i * CELL_SIZE;
                    final int cellY = leftTop.y() + j * CELL_SIZE;

                    if (cellX > MAX_WIDTH || cellX < 0 || cellY > MAX_HEIGHT || cellY < 0){
                        continue;
                    }

                    keyList.add(getKeyByPosition(cellX, cellY));
                }
            }
        }

        return keyList;
    }

    /**
     * Метод нахождения всех объектов, находящихся в ячейке.
     * Если {@code key} = null, то вернёт пустой список
     *
     * @param key - число-ключ ячейки
     * @return {@code List<T>} - список всех объектов ячейки.
     */
    protected List<T> getInCell(long key) {
        return spatialGrid.getOrDefault(key, new ArrayList<>());
    }

    @Override
    public int getCellSize() {
        return CELL_SIZE;
    }

    @Override
    public int getEntityCount() {
        return totalEntityCount;
    }

    /**
     * {@inheritDoc}

     * @throws IllegalArgumentException при некорректных координатах
     */
    @Override
    public void add(T obj, PositionComponent position) {
        validateBounds(position);

        final long spatialKey = getKeyByPosition(position);
        spatialGrid.computeIfAbsent(spatialKey, k -> new ArrayList<>()).add(obj);
        positions.put(obj, position);
        totalEntityCount++;
    }


    @Override
    public void remove(T obj) {

        final PositionComponent position = getPosition(obj);
        if (position == null) {
            return;
        }
        final long key = getKeyByPosition(position);
        final List<T> cell = spatialGrid.get(key);

        cell.remove(obj);
        if (cell.isEmpty()) {
            spatialGrid.remove(key);
        }

        positions.remove(obj);
        totalEntityCount--;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException при некорректных координатах
     * @throws NullPointerException если {@code newPosition} is null или {@code obj} is null
     */
    @Override
    public void updatePosition(T obj, PositionComponent newPosition) {

        validateBounds(newPosition);
        final PositionComponent oldPosition = getPosition(obj);

        if (newPosition.equals(oldPosition)) {
            return;
        }

        final long oldKey = getKeyByPosition(oldPosition);
        final long newKey = getKeyByPosition(newPosition);

        if (oldKey == newKey) {
            positions.put(obj, newPosition);
            return;
        }

        remove(obj);
        add(obj, newPosition);
    }

    @Override
    public boolean contains(T obj){
        return positions.containsKey(obj);
    }

    @Override
    public void clear(){
        spatialGrid.clear();
        positions.clear();
    }


    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException если {@code cellPoint} is null
     */
    @Override
    public List<T> getInCell(PositionComponent cellPoint) {
        validateBounds(cellPoint);
        return getInCell(getKeyByPosition(cellPoint));
    }

    @Override
    public PositionComponent getPosition(T obj) {
        return positions.getOrDefault(obj, null);
    }

    /**
     * {@inheritDoc}
     *
     * @throws NullPointerException если {@code topLeft} is null или {@code bottomRight} is null
     * @throws IllegalArgumentException при некорректных координатах
     */
    @Override
    public List<T> getInRect(PositionComponent topLeft, PositionComponent bottomRight) {

        validateBounds(bottomRight);
        validateBounds(topLeft);

        final int x1 = topLeft.x();
        final int y1 = topLeft.y();
        final int x2 = bottomRight.x();
        final int y2 = bottomRight.y();
        final List<T> lst = new ArrayList<>();

        for (int x = x1; x <= x2 + CELL_SIZE; x+=CELL_SIZE) {
            for (int y = y1; y <= y2 + CELL_SIZE; y+=CELL_SIZE) {
                long key = getKeyByPosition(
                        Math.min(x, MAX_WIDTH),
                        Math.min(y, MAX_HEIGHT)
                );
                lst.addAll(getInCell(key));
            }
        }

        return lst;
    }

    @Override
    public Map<T, PositionComponent> getEntities() {
        return new HashMap<>(positions);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException при некорректных координатах
     */
    @Override
    public List<T> getInPosition(PositionComponent position) {
        validateBounds(position);
        List<T> cellEntities = getInCell(position);

        return cellEntities.stream()
                .filter(x -> position.equals(positions.get(x)))
                .toList();
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException при некорректных координатах
     */
    @Override
    public int getEntityCountInCell(PositionComponent position) {
        validateBounds(position);
        final long spatialKey = getKeyByPosition(position);

        List<T> cell = spatialGrid.get(spatialKey);
        if (cell == null){
            return 0;
        }
        return cell.size();
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException при некорректных координатах
     */
    @Override
    public List<T> getInRadius(PositionComponent center, double radius) {

        validateBounds(center);

        final double searchLimitDistance = radius + CELL_SIZE * Math.sqrt(2) / 2;

        final List<T> result = new ArrayList<>();
        final Set<Long> visited = new HashSet<>();
        List<Long> currentLayer = new ArrayList<>();

        final Long startKey = getKeyByPosition(center);
        currentLayer.add(startKey);
        visited.add(startKey);

        while (!currentLayer.isEmpty()) {
            List<Long> nextLayer = new ArrayList<>();

            for (Long cellKey : currentLayer) {

                for (T entity : getInCell(cellKey)) {
                    final PositionComponent entityPosition = positions.get(entity);
                    final double dist = PositionComponent.distance(entityPosition, center);
                    if (dist <= radius) {
                        result.add(entity);
                    }
                }

                List<Long> neighbors = getCellsAroundCell(cellKey);
                for (Long neighborKey : neighbors) {
                    final PositionComponent neighborLeftTop= getCellPosition(neighborKey);
                    final PositionComponent neighborCenter = new PositionComponent(
                            neighborLeftTop.x() + CELL_SIZE / 2,
                            neighborLeftTop.y() + CELL_SIZE / 2
                    );

                    if (PositionComponent.distance(neighborCenter, center) > searchLimitDistance) {
                        continue;
                    }

                    if (visited.add(neighborKey)) {
                        nextLayer.add(neighborKey);
                    }
                }
            }

            currentLayer = nextLayer;
        }

        return result;

    }

    // todo
    @Override
    public T findNearest(T obj, Predicate<T> predicate) {

        if (!contains(obj)) {
            return null;
        }

        final Set<Long> visited = new HashSet<>();
        List<Long> currentLayer = new ArrayList<>();

        final PositionComponent objPosition = getPosition(obj);
        final Long startKey = getKeyByPosition(objPosition);
        currentLayer.add(startKey);
        visited.add(startKey);

        T nearestObj = null;
        double nearestDist = Double.MAX_VALUE;

        while (!currentLayer.isEmpty()) {
            List<Long> nextLayer = new ArrayList<>();

            for (Long cellKey : currentLayer) {

                for (T entity : getInCell(cellKey)) {

                    if (predicate.test(entity) && entity != obj) {
                        final PositionComponent entityPosition = positions.get(entity);
                        final double dist = PositionComponent.distance(entityPosition, objPosition);
                        if (dist < nearestDist) {
                            nearestObj = entity;
                            nearestDist = dist;
                        }
                    }

                }

                List<Long> neighbors = getCellsAroundCell(cellKey);
                for (Long neighborKey : neighbors) {
                    if (visited.add(neighborKey)) {
                        nextLayer.add(neighborKey);
                    }
                }
            }

            if (nearestObj != null) {
                break;
            }

            currentLayer = nextLayer;
        }

        return nearestObj;

    }

    protected void validateBounds(PositionComponent position) {
        if (position.x() < 0 || position.x() > MAX_WIDTH ||
                position.y() < 0 || position.y() > MAX_HEIGHT) {
            throw new IllegalArgumentException(
                    String.format("Position (%d, %d) is out of bounds [0, %d] x [0, %d]",
                            position.x(), position.y(), MAX_WIDTH, MAX_HEIGHT)
            );
        }
    }



}
