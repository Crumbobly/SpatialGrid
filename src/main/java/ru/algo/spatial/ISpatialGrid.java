package ru.algo.spatial;

import ru.algo.spatial.dto.PositionComponent;
import ru.algo.spatial.exception.AlreadyExistException;
import ru.algo.spatial.type.ConcurrentSpatialGrid;
import ru.algo.spatial.type.SpatialGrid;
import ru.algo.spatial.type.ValidatedSpatialGrid;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Класс пространственного хэша. Позволяет оптимально хранить объекты в 2d "мире".
 * <p>
 * Для ускорения доступа данные разбиты на логические ячейки.
 * <u> В каждой ячейке на любой позиции может быть любое количество элементов. </u>
 *
 * <p><b>Примечание:</b>
 * Базовые реализации (например, {@link SpatialGrid}) НЕ проверяют дубликаты объектов или занятость позиции, а также не являются потокобезопасными.
 * Для потокобезопасности используйте {@link ConcurrentSpatialGrid} или {@link ValidatedSpatialGrid} с более строгими проверками</p>
 *
 * @param <T> тип хранимых объектов
 */
public interface ISpatialGrid<T> {

    /**
     *
     * @return Базовый размер ячейки
     */
    int getCellSize();

    /**
     *
     * @return Общее количество объектов
     */
    int getEntityCount();

    /**
     * Метод добавления объекта
     *
     * @param obj Объект для добавления
     * @param position Его будущая позиция
     */
    void add(T obj, PositionComponent position);

    /**
     * Метод удаления объекта
     *
     * @param obj Объект для удаления
     */
    void remove(T obj);

    /**
     * Метод обновления позиции объекта
     *
     * @param obj Объект, для которого меняем позицию
     * @param newPosition Координаты новой позиции
     */
    void updatePosition(T obj, PositionComponent newPosition);

    /**
     *
     * @param obj Объект, который ищем
     * @return true - если объект был добавлен в класс, false - иначе.
     */
    boolean contains(T obj);

    /**
     * Метод очистки
     */
    void clear();


    /**
     * @param position Координаты ячейки
     * @return Количество объектов в ячейке
     */
    int getEntityCountInCell(PositionComponent position);

    /**
     * @param obj Объект для которого ищем координаты
     * @return Координаты этого объекта, если он существует - иначе null.
     */
    PositionComponent getPosition(T obj);

    /**
     * @return Копию словаря всех объектов и их координат
     */
    Map<T, PositionComponent> getEntities();

    /**
     * Метод нахождения всех объектов, находящихся в одной позиции
     *
     * @param position Координаты позиции
     * @return {@code List<T>} - список всех объектов позиции
     * @see #getInCell
     */
    List<T> getInPosition(PositionComponent position);

    /**
     * Метод нахождения всех объектов, находящихся в ячейке.
     *
     * @param cellPoint любая координата внутри ячейки
     * @return {@code List<T>} - список всех объектов ячейки
     */
    List<T> getInCell(PositionComponent cellPoint);

    /**
     * Метод нахождения всех объектов, находящихся на определенном удалении (радиусе) от начальной координаты.
     *
     * @param center Любая координата
     * @return {@code List<T>} - список всех найденных объектов
     */
    List<T> getInRadius(PositionComponent center, double radius) ;

    /**
     * Метод нахождения всех объектов, находящихся во всех ячейках пересекаемых выбранным прямоугольника.
     * Если ячейка не входит полностью в область поиска, то она всё равно берётся полностью.

     * @param topLeft Координаты с левым верхним углом области
     * @param bottomRight Координаты с правым нижним угол области
     * @return {@code List<T>} - список всех найденных объектов
     */
    List<T> getInRect(PositionComponent topLeft, PositionComponent bottomRight);

    /**
     *
     * @param obj Объект, относительно позиции которого ведётся поиск
     * @param predicate Условие для поиска
     * @return Ближайший найденный объект
     */
    T findNearest(T obj, Predicate<T> predicate);

}
