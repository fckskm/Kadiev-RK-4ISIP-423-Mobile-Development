package zoo.model;

import zoo.exception.ValidationException;

/**
 * Абстрактное животное зоопарка. Все поля закрыты, данные проверяются в сеттерах.
 */
public abstract class Animal {
    private int id;
    private String name;
    private String species;
    private int age;
    private double weightKg;
    private Diet diet;
    private Climate climate;
    private FoodType food;
    private HealthStatus status = HealthStatus.HEALTHY;
    private int enclosureId; // 0 — животное ещё не размещено

    protected Animal(int id, String name, String species, int age, double weightKg,
                     Diet diet, Climate climate, FoodType food) {
        setId(id);
        setName(name);
        setSpecies(species);
        setAge(age);
        setWeightKg(weightKg);
        setDiet(diet);
        setClimate(climate);
        setFood(food);
    }

    /** Доля массы тела, которую животное съедает за сутки (у каждого класса своя). */
    public abstract double getFoodCoefficient();

    /** Название класса животных для отчётов. */
    public abstract String getAnimalClass();

    /** Код типа для файла данных. */
    public abstract String getKind();

    /** Дополнительное поле, специфичное для класса (для файла данных). */
    public abstract String getExtra();

    /** Описание особенности животного. */
    public abstract String getFeature();

    /** Суточная норма корма в килограммах — полиморфный расчёт через getFoodCoefficient(). */
    public double getDailyFoodKg() {
        return weightKg * getFoodCoefficient();
    }

    public double getDailyFoodCost() {
        return food.cost(getDailyFoodKg());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new ValidationException("Номер животного должен быть положительным");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Кличка не может быть пустой");
        }
        this.name = name.trim();
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        if (species == null || species.trim().isEmpty()) {
            throw new ValidationException("Вид не может быть пустым");
        }
        this.species = species.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0 || age > 150) {
            throw new ValidationException("Возраст должен быть от 0 до 150 лет");
        }
        this.age = age;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        if (weightKg <= 0 || weightKg > 10000) {
            throw new ValidationException("Масса должна быть больше 0 и не более 10000 кг");
        }
        this.weightKg = weightKg;
    }

    public Diet getDiet() {
        return diet;
    }

    public void setDiet(Diet diet) {
        if (diet == null) {
            throw new ValidationException("Не указан тип питания");
        }
        this.diet = diet;
    }

    public Climate getClimate() {
        return climate;
    }

    public void setClimate(Climate climate) {
        if (climate == null) {
            throw new ValidationException("Не указан климат");
        }
        this.climate = climate;
    }

    public FoodType getFood() {
        return food;
    }

    public void setFood(FoodType food) {
        if (food == null) {
            throw new ValidationException("Не указан вид корма");
        }
        this.food = food;
    }

    public HealthStatus getStatus() {
        return status;
    }

    public void setStatus(HealthStatus status) {
        if (status == null) {
            throw new ValidationException("Не указан статус здоровья");
        }
        this.status = status;
    }

    public int getEnclosureId() {
        return enclosureId;
    }

    public void setEnclosureId(int enclosureId) {
        if (enclosureId < 0) {
            throw new ValidationException("Номер вольера не может быть отрицательным");
        }
        this.enclosureId = enclosureId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((Animal) o).id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("#%d %s «%s» (%s), %d л., %.1f кг, %s, %s",
                id, species, name, getAnimalClass(), age, weightKg, diet.getTitle(), status.getTitle());
    }
}
