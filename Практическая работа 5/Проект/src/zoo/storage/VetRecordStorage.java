package zoo.storage;

import zoo.model.VetRecord;

/** Хранилище ветеринарных записей. */
public class VetRecordStorage extends ObjectStorage {
    public VetRecord get(int index) {
        return (VetRecord) getItem(index);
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
