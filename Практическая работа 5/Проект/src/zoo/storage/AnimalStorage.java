package zoo.storage;

import java.util.Arrays;
import zoo.model.Animal;

/** Хранилище животных. */
public class AnimalStorage extends ObjectStorage {
    public Animal get(int index) {
        return (Animal) getItem(index);
    }

    public Animal findById(int id) {
        for (int i = 0; i < size(); i++) {
            if (get(i).getId() == id) {
                return get(i);
            }
        }
        return null;
    }

    public boolean removeById(int id) {
        for (int i = 0; i < size(); i++) {
            if (get(i).getId() == id) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    public int nextId() {
        int max = 0;
        for (int i = 0; i < size(); i++) {
            if (get(i).getId() > max) {
                max = get(i).getId();
            }
        }
        return max + 1;
    }

    public Animal[] toArray() {
        Animal[] result = new Animal[size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = get(i);
        }
        return result;
    }

    /** Поиск по подстроке клички или вида без учёта регистра. */
    public Animal[] search(String text) {
        String q = text.trim().toLowerCase();
        Animal[] found = new Animal[4];
        int n = 0;
        for (int i = 0; i < size(); i++) {
            Animal a = get(i);
            if (a.getName().toLowerCase().contains(q) || a.getSpecies().toLowerCase().contains(q)) {
                if (n == found.length) {
                    found = Arrays.copyOf(found, n * 2);
                }
                found[n++] = a;
            }
        }
        return Arrays.copyOf(found, n);
    }

    /** Отсортированная копия массива; byInsertion выбирает алгоритм. */
    public Animal[] sorted(AnimalComparator comparator, boolean byInsertion) {
        Animal[] copy = toArray();
        if (byInsertion) {
            Sorter.insertionSort(copy, comparator);
        } else {
            Sorter.selectionSort(copy, comparator);
        }
        return copy;
    }
}
