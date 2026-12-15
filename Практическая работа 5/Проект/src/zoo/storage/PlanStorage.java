package zoo.storage;

import zoo.model.FeedingPlan;

/** Хранилище расписаний кормления. */
public class PlanStorage extends ObjectStorage {
    public FeedingPlan get(int index) {
        return (FeedingPlan) getItem(index);
    }

    public FeedingPlan findByAnimal(int animalId) {
        for (int i = 0; i < size(); i++) {
            if (get(i).getAnimalId() == animalId) {
                return get(i);
            }
        }
        return null;
    }

    /** Добавляет расписание, заменяя прежнее расписание того же животного. */
    public void put(FeedingPlan plan) {
        for (int i = 0; i < size(); i++) {
            if (get(i).getAnimalId() == plan.getAnimalId()) {
                removeAt(i);
                break;
            }
        }
        add(plan);
    }

    public void removeByAnimal(int animalId) {
        for (int i = 0; i < size(); i++) {
            if (get(i).getAnimalId() == animalId) {
                removeAt(i);
                return;
            }
        }
    }
}
