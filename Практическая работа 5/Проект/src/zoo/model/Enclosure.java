package zoo.model;

import java.util.Arrays;
import zoo.exception.IncompatibleAnimalsException;
import zoo.exception.ValidationException;

/** Вольер: хранит массив животных, проверяет вместимость, климат и совместимость. */
public class Enclosure {
    private int id;
    private String name;
    private Climate climate;
    private int capacity;
    private Animal[] animals = new Animal[4];
    private int count;

    public Enclosure(int id, String name, Climate climate, int capacity) {
        setId(id);
        setName(name);
        setClimate(climate);
        setCapacity(capacity);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new ValidationException("Номер вольера должен быть положительным");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Название вольера не может быть пустым");
        }
        this.name = name.trim();
    }

    public Climate getClimate() {
        return climate;
    }

    public void setClimate(Climate climate) {
        if (climate == null) {
            throw new ValidationException("Не указан климат вольера");
        }
        this.climate = climate;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity < 1 || capacity > 100) {
            throw new ValidationException("Вместимость вольера должна быть от 1 до 100");
        }
        if (capacity < count) {
            throw new ValidationException("Вместимость меньше числа животных в вольере");
        }
        this.capacity = capacity;
    }

    public int getCount() {
        return count;
    }

    public boolean isFull() {
        return count >= capacity;
    }

    public Animal getAnimal(int index) {
        if (index < 0 || index >= count) {
            throw new ValidationException("Нет животного с индексом " + index);
        }
        return animals[index];
    }

    /** Копия массива животных вольера без пустых ячеек. */
    public Animal[] getAnimals() {
        return Arrays.copyOf(animals, count);
    }

    /**
     * Проверка возможности размещения. Правила: есть свободное место, климат подходит виду,
     * хищники и травоядные не делят вольер.
     */
    public void checkCanAccept(Animal animal) throws IncompatibleAnimalsException {
        if (isFull()) {
            throw new ValidationException("Вольер «" + name + "» заполнен (" + count + "/" + capacity + ")");
        }
        if (!animal.getClimate().fits(climate)) {
            throw new IncompatibleAnimalsException(String.format(
                    "Климат вольера «%s» (%s) не подходит виду «%s» (нужен: %s)",
                    name, climate.getTitle(), animal.getSpecies(), animal.getClimate().getTitle()));
        }
        for (int i = 0; i < count; i++) {
            Animal neighbour = animals[i];
            if (!animal.getDiet().canShareEnclosureWith(neighbour.getDiet())) {
                throw new IncompatibleAnimalsException(String.format(
                        "«%s» (%s) не может жить в одном вольере с «%s» (%s)",
                        animal.getName(), animal.getDiet().getTitle(),
                        neighbour.getName(), neighbour.getDiet().getTitle()));
            }
        }
    }

    public void add(Animal animal) throws IncompatibleAnimalsException {
        checkCanAccept(animal);
        if (count == animals.length) {
            animals = Arrays.copyOf(animals, animals.length * 2);
        }
        animals[count] = animal;
        count++;
        animal.setEnclosureId(id);
    }

    /** Убирает животное из вольера; true, если оно там было. */
    public boolean remove(Animal animal) {
        for (int i = 0; i < count; i++) {
            if (animals[i].equals(animal)) {
                for (int j = i; j < count - 1; j++) {
                    animals[j] = animals[j + 1];
                }
                count--;
                animals[count] = null;
                animal.setEnclosureId(0);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((Enclosure) o).id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("Вольер №%d «%s», %s, занято %d из %d", id, name, climate.getTitle(), count, capacity);
    }
}
