package zoo.storage;

import zoo.model.Animal;

/** Сравнение по суточной норме корма (по убыванию). */
public class ByFoodComparator implements AnimalComparator {
    @Override
    public int compare(Animal a, Animal b) {
        return Double.compare(b.getDailyFoodKg(), a.getDailyFoodKg());
    }

    @Override
    public String title() {
        return "по суточной норме корма (убывание)";
    }
}
