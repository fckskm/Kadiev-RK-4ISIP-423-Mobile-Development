package zoo.model;

import zoo.exception.ValidationException;

/** Вид корма и его стоимость за килограмм. */
public enum FoodType {
    MEAT("Мясо", 650.0),
    FISH("Рыба", 420.0),
    PLANTS("Растительный корм", 120.0),
    GRAIN("Зерно", 90.0),
    INSECTS("Насекомые", 800.0);

    private final String title;
    private final double pricePerKg;

    FoodType(String title, double pricePerKg) {
        this.title = title;
        this.pricePerKg = pricePerKg;
    }

    public String getTitle() {
        return title;
    }

    public double getPricePerKg() {
        return pricePerKg;
    }

    public double cost(double kg) {
        return kg * pricePerKg;
    }

    public static FoodType parse(String text) {
        for (FoodType f : values()) {
            if (f.name().equalsIgnoreCase(text.trim())) {
                return f;
            }
        }
        throw new ValidationException("Неизвестный вид корма: " + text);
    }
}
