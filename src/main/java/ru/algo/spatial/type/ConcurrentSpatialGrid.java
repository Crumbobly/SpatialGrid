package ru.algo.spatial.type;

import ru.algo.spatial.dto.PositionComponent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Потокобезопасная реализация {@link SpatialGrid} с {@link ReadWriteLock}.
 *
 * <p><b>Важно:</b> Этот класс:
 * <ul>
 *   <li>Гарантирует потокобезопасность всех операций</li>
 *   <li>НЕ проверяет аргументы на {@code null} (fail-fast отсутствует)</li>
 *   <li>НЕ проверяет бизнес-правила (дубликаты, занятость позиций)</li>
 * </ul>
 *
 * <p>Для строгой валидации используйте {@link ValidatedSpatialGrid}.
 *
 * @param <T> тип хранимых объектов
 */
public class ConcurrentSpatialGrid<T> extends SpatialGrid<T> {

    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public ConcurrentSpatialGrid(int cellSize, int maxWidth, int maxHeight) {
        super(cellSize, maxWidth, maxHeight);
    }

    private <R> R readLock(Supplier<R> action) {
        lock.readLock().lock();
        try {
            return action.get();
        } finally {
            lock.readLock().unlock();
        }
    }

    private void writeLock(Runnable action) {
        lock.writeLock().lock();
        try {
            action.run();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public int getCellSize() {
        return super.getCellSize();
    }

    @Override
    public List<T> getInCell(long key) {
        return readLock(() -> super.getInCell(key));
    }

    @Override
    public List<T> getInCell(PositionComponent cellPoint) {
        return readLock(() -> super.getInCell(cellPoint));
    }

    @Override
    public PositionComponent getPosition(T obj) {
        return readLock(() -> super.getPosition(obj));
    }

    @Override
    public List<T> getInRect(PositionComponent topLeft, PositionComponent bottomRight) {
        return readLock(() -> super.getInRect(topLeft, bottomRight));
    }

    @Override
    public Map<T, PositionComponent> getEntities() {
        return readLock(super::getEntities);
    }

    @Override
    public List<T> getInPosition(PositionComponent position) {
        return readLock(() -> super.getInPosition(position));
    }

    @Override
    public int getEntityCount() {
        return readLock(super::getEntityCount);
    }

    @Override
    public int getEntityCountInCell(PositionComponent position) {
        return readLock(() -> super.getEntityCountInCell(position));
    }

    @Override
    public void clear() {
        writeLock(super::clear);
    }

    @Override
    public void add(T obj, PositionComponent position) {
        writeLock(() -> super.add(obj, position));
    }

    @Override
    public void remove(T obj) {
        writeLock(() -> super.remove(obj));
    }

    @Override
    public void updatePosition(T obj, PositionComponent newPosition) {
        writeLock(() -> super.updatePosition(obj, newPosition));
    }

    @Override
    public List<T> getInRadius(PositionComponent center, double radius) {
        return readLock(() -> super.getInRadius(center, radius));
    }

    @Override
    public T findNearest(T obj, Predicate<T> predicate) {
        return readLock(() -> super.findNearest(obj, predicate));
    }


}
