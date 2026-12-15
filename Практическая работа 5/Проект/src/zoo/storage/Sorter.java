package zoo.storage;

import zoo.model.Animal;

/** Собственные алгоритмы сортировки массива животных. */
public final class Sorter {
    private Sorter() {
    }

    /** Сортировка вставками. */
    public static void insertionSort(Animal[] array, AnimalComparator comparator) {
        for (int i = 1; i < array.length; i++) {
            Animal current = array[i];
            int j = i - 1;
            while (j >= 0 && comparator.compare(array[j], current) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = current;
        }
    }

    /** Сортировка выбором. */
    public static void selectionSort(Animal[] array, AnimalComparator comparator) {
        for (int i = 0; i < array.length - 1; i++) {
            int best = i;
            for (int j = i + 1; j < array.length; j++) {
                if (comparator.compare(array[j], array[best]) < 0) {
                    best = j;
                }
            }
            Animal tmp = array[i];
            array[i] = array[best];
            array[best] = tmp;
        }
    }
}
