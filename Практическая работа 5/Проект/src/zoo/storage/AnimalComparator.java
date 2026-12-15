package zoo.storage;

import zoo.model.Animal;

/** Собственный интерфейс сравнения животных (вместо Comparable). */
public interface AnimalComparator {
    /** Отрицательное число, если a должно идти раньше b. */
    int compare(Animal a, Animal b);

    String title();
}
