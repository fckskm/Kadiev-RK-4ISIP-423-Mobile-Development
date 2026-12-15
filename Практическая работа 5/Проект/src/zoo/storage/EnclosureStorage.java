package zoo.storage;

import zoo.model.Enclosure;

/** Хранилище вольеров. */
public class EnclosureStorage extends ObjectStorage {
    public Enclosure get(int index) {
        return (Enclosure) getItem(index);
    }

    public Enclosure findById(int id) {
        for (int i = 0; i < size(); i++) {
            if (get(i).getId() == id) {
                return get(i);
            }
        }
        return null;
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
