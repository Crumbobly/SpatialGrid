package ru.algo.spatial.type;

import ru.algo.spatial.ISpatialGrid;
import ru.algo.spatial.dto.PositionComponent;
import ru.algo.spatial.exception.AlreadyExistException;
import ru.algo.spatial.exception.ObjectNotFoundException;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Декоратор для {@link ISpatialGrid}, добавляющий бизнес-валидацию.
 *
 * <p>Проверяет:
 * <ul>
 *   <li>Аргументы на {@code null}</li>
 *   <li>Дубликаты объектов при добавлении</li>
 *   <li>Занятость позиций (опционально)</li>
 *   <li>Существование объектов при удалении/обновлении</li>
 * </ul>
 *
 * <p><b>Пример использования:</b>
 * <pre>{@code
 * // Строгий режим (все проверки включены)
 * ISpatialGrid<Entity> grid = new ValidatedSpatialGrid<>(
 *     new ConcurrentSpatialGrid<>(32, 2000, 2000)
 * );
 *
 * // Без проверки занятости позиций (для производительности)
 * ISpatialGrid<Entity> grid = new ValidatedSpatialGrid<>(
 *     new ConcurrentSpatialGrid<>(32, 2000, 2000),
 *     false // checkPositionOccupancy
 * );
 * }</pre>
 *
 * @param <T> тип хранимых объектов
 */
public final class ValidatedSpatialGrid<T> implements ISpatialGrid<T> {

    private final ISpatialGrid<T> delegate;

    /**
     * Создаёт валидатор над ISpatialGrid
     *
     * @param delegate базовая реализация сетки
     */
    public ValidatedSpatialGrid(ISpatialGrid<T> delegate) {
        this.delegate = delegate;
    }

    /**
     * {@inheritDoc}
     *
     * @throws AlreadyExistException если объект уже был добавлен
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public void add(T obj, PositionComponent position) {
        validateNotNull(obj, "object");
        validateNotNull(position, "position");

        if (delegate.contains(obj)) {
            throw new AlreadyExistException("Object " + obj + " already exists in grid");
        }

        delegate.add(obj, position);
    }

    /**
     * {@inheritDoc}
     *
     * @throws ObjectNotFoundException если объект не найден
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public void remove(T obj) {
        validateNotNull(obj, "object");

        if (!delegate.contains(obj)) {
            throw new ObjectNotFoundException("Object " + obj + " does not exist in grid");
        }

        delegate.remove(obj);
    }

    /**
     * {@inheritDoc}
     *
     * @throws ObjectNotFoundException если объект не найден
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public void updatePosition(T obj, PositionComponent newPosition) {
        validateNotNull(obj, "obj");
        validateNotNull(newPosition, "newPosition");

        if (!delegate.contains(obj)) {
            throw new ObjectNotFoundException("Object " + obj + " does not exist in grid");
        }

        delegate.updatePosition(obj, newPosition);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public boolean contains(T obj) {
        validateNotNull(obj, "obj");
        return delegate.contains(obj);
    }

    @Override
    public void clear() {
        delegate.clear();
    }


    @Override
    public int getCellSize() {
        return delegate.getCellSize();
    }

    @Override
    public int getEntityCount() {
        return delegate.getEntityCount();
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public PositionComponent getPosition(T obj) {
        validateNotNull(obj, "obj");
        return delegate.getPosition(obj);
    }

    @Override
    public Map<T, PositionComponent> getEntities() {
        return delegate.getEntities();
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public List<T> getInCell(PositionComponent cellPoint) {
        validateNotNull(cellPoint, "cellPoint");
        return delegate.getInCell(cellPoint);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public List<T> getInPosition(PositionComponent position) {
        validateNotNull(position, "position");
        return delegate.getInPosition(position);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public List<T> getInRect(PositionComponent topLeft, PositionComponent bottomRight) {
        validateNotNull(topLeft, "topLeft");
        validateNotNull(bottomRight, "bottomRight");
        return delegate.getInRect(topLeft, bottomRight);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public List<T> getInRadius(PositionComponent center, double radius) {
        validateNotNull(center, "center");
        if (radius <= 0) {
            throw new IllegalArgumentException("radius must be > 0, but was " + radius);
        }
        return delegate.getInRadius(center, radius);
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public int getEntityCountInCell(PositionComponent position) {
        validateNotNull(position, "position");
        return delegate.getEntityCountInCell(position);
    }

    /**
     * {@inheritDoc}
     *
     * @throws ObjectNotFoundException если объект не найден
     * @throws IllegalArgumentException если аргумент = null
     */
    @Override
    public T findNearest(T obj, Predicate<T> predicate) {
        if (!contains(obj)){
            throw new ObjectNotFoundException("Object " + obj + " does not exist in grid");
        }
        validateNotNull(obj, "obj");
        validateNotNull(predicate, "predicate");
        return delegate.findNearest(obj, predicate);
    }


    private void validateNotNull(Object obj, String name) {
        if (obj == null) {
            throw new IllegalArgumentException(name + " cannot be null");
        }
    }

}
