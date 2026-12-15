package zoo.model;

import zoo.exception.FoodShortageException;
import zoo.exception.ValidationException;

/** Склад кормов: количество килограммов каждого вида корма. */
public class FoodStock {
    private final double[] kg = new double[FoodType.values().length];

    public double get(FoodType type) {
        return kg[type.ordinal()];
    }

    public void add(FoodType type, double amount) {
        if (amount <= 0) {
            throw new ValidationException("Количество корма должно быть больше нуля");
        }
        kg[type.ordinal()] += amount;
    }

    /** Списание корма; при нехватке выбрасывает FoodShortageException и ничего не списывает. */
    public void take(FoodType type, double amount) {
        if (amount <= 0) {
            throw new ValidationException("Количество корма должно быть больше нуля");
        }
        double have = kg[type.ordinal()];
        if (have + 1e-9 < amount) {
            throw new FoodShortageException(type.getTitle(), amount - have);
        }
        kg[type.ordinal()] = have - amount;
    }

    public void set(FoodType type, double amount) {
        if (amount < 0) {
            throw new ValidationException("Остаток корма не может быть отрицательным");
        }
        kg[type.ordinal()] = amount;
    }
}
