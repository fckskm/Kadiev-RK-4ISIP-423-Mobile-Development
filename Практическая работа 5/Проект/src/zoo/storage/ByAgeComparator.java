package zoo.storage;

import zoo.model.Animal;

/** Сравнение по возрасту (по возрастанию). */
public class ByAgeComparator implements AnimalComparator {
    @Override
    public int compare(Animal a, Animal b) {
        return a.getAge() - b.getAge();
    }

    @Override
    public String title() {
        return "по возрасту";
    }
}
