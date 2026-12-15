package zoo.storage;

import zoo.model.Keeper;

/** Хранилище смотрителей. */
public class KeeperStorage extends ObjectStorage {
    public Keeper get(int index) {
        return (Keeper) getItem(index);
    }

    public Keeper findById(int id) {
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
