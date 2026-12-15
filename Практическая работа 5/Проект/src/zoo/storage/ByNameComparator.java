package zoo.storage;

import zoo.model.Animal;

/** Сравнение по кличке (по алфавиту). */
public class ByNameComparator implements AnimalComparator {
    @Override
    public int compare(Animal a, Animal b) {
        return a.getName().compareToIgnoreCase(b.getName());
    }

    @Override
    public String title() {
        return "по кличке";
    }
}
