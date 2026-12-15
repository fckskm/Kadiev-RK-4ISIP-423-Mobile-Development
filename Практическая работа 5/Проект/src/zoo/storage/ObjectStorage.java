package zoo.storage;

import java.util.Arrays;
import zoo.exception.ValidationException;

/**
 * Общее хранилище на массиве Object[] с автоматическим расширением (без дженериков).
 * Типизированные хранилища наследуют его и приводят элементы к нужному классу.
 */
public class ObjectStorage {
    private Object[] items = new Object[4];
    private int size;

    public int size() {
        return size;
    }

    public void add(Object item) {
        if (item == null) {
            throw new ValidationException("Нельзя добавить пустой элемент");
        }
        if (size == items.length) {
            items = Arrays.copyOf(items, items.length * 2); // удваиваем ёмкость
        }
        items[size] = item;
        size++;
    }

    protected Object getItem(int index) {
        if (index < 0 || index >= size) {
            throw new ValidationException("Индекс " + index + " вне диапазона 0.." + (size - 1));
        }
        return items[index];
    }

    protected void removeAt(int index) {
        if (index < 0 || index >= size) {
            throw new ValidationException("Индекс " + index + " вне диапазона 0.." + (size - 1));
        }
        for (int i = index; i < size - 1; i++) {
            items[i] = items[i + 1];
        }
        size--;
        items[size] = null;
    }

    public void clear() {
        items = new Object[4];
        size = 0;
    }

    /** Текущая ёмкость внутреннего массива (для демонстрации расширения). */
    public int capacity() {
        return items.length;
    }
}
