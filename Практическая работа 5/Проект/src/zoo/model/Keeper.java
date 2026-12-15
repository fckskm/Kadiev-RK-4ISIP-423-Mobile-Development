package zoo.model;

import java.util.Arrays;
import zoo.exception.ValidationException;

/** Смотритель, закреплённый за несколькими вольерами (не более трёх). */
public class Keeper {
    public static final int MAX_ENCLOSURES = 3;

    private int id;
    private String name;
    private int[] enclosureIds = new int[MAX_ENCLOSURES];
    private int count;

    public Keeper(int id, String name) {
        setId(id);
        setName(name);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new ValidationException("Номер смотрителя должен быть положительным");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Имя смотрителя не может быть пустым");
        }
        this.name = name.trim();
    }

    public int getCount() {
        return count;
    }

    public int[] getEnclosureIds() {
        return Arrays.copyOf(enclosureIds, count);
    }

    public boolean isAssigned(int enclosureId) {
        for (int i = 0; i < count; i++) {
            if (enclosureIds[i] == enclosureId) {
                return true;
            }
        }
        return false;
    }

    public void assign(int enclosureId) {
        if (isAssigned(enclosureId)) {
            throw new ValidationException("Вольер №" + enclosureId + " уже закреплён за смотрителем " + name);
        }
        if (count >= MAX_ENCLOSURES) {
            throw new ValidationException("За смотрителем можно закрепить не более " + MAX_ENCLOSURES + " вольеров");
        }
        enclosureIds[count] = enclosureId;
        count++;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((Keeper) o).id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("Смотритель №%d %s, вольеров: %d", id, name, count);
    }
}
