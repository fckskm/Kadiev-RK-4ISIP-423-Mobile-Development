package zoo.exception;

/**
 * Непроверяемое исключение: на складе не хватает корма.
 */
public class FoodShortageException extends RuntimeException {
    private final String foodName;
    private final double missingKg;

    public FoodShortageException(String foodName, double missingKg) {
        super(String.format("Не хватает корма «%s»: недостаёт %.3f кг", foodName, missingKg));
        this.foodName = foodName;
        this.missingKg = missingKg;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getMissingKg() {
        return missingKg;
    }
}
