package zoo.storage;

import zoo.model.Visitor;

/** Хранилище проданных билетов (посетителей). */
public class VisitorStorage extends ObjectStorage {
    public Visitor get(int index) {
        return (Visitor) getItem(index);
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
}
