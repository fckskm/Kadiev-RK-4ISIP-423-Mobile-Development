package zoo.model;

import zoo.exception.ValidationException;

/** Птица. */
public class Bird extends Animal implements Flyable {
    private int wingspanCm;

    public Bird(int id, String name, String species, int age, double weightKg,
                Diet diet, Climate climate, FoodType food, int wingspanCm) {
        super(id, name, species, age, weightKg, diet, climate, food);
        setWingspanCm(wingspanCm);
    }

    public int getWingspanCm() {
        return wingspanCm;
    }

    public void setWingspanCm(int wingspanCm) {
        if (wingspanCm <= 0 || wingspanCm > 500) {
            throw new ValidationException("Размах крыльев должен быть от 1 до 500 см");
        }
        this.wingspanCm = wingspanCm;
    }

    @Override
    public double getFoodCoefficient() {
        return 0.10;
    }

    @Override
    public String getAnimalClass() {
        return "Птица";
    }

    @Override
    public String getKind() {
        return "BIRD";
    }

    @Override
    public String getExtra() {
        return String.valueOf(wingspanCm);
    }

    @Override
    public int getMaxAltitudeM() {
        return wingspanCm * 8;
    }

    @Override
    public String fly() {
        return getName() + " взлетает на высоту до " + getMaxAltitudeM() + " м";
    }

    @Override
    public String getFeature() {
        return "размах крыльев " + wingspanCm + " см, полёт до " + getMaxAltitudeM() + " м";
    }
}
