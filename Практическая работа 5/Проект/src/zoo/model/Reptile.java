package zoo.model;

/** Рептилия. */
public class Reptile extends Animal {
    private boolean venomous;

    public Reptile(int id, String name, String species, int age, double weightKg,
                   Diet diet, Climate climate, FoodType food, boolean venomous) {
        super(id, name, species, age, weightKg, diet, climate, food);
        this.venomous = venomous;
    }

    public boolean isVenomous() {
        return venomous;
    }

    @Override
    public double getFoodCoefficient() {
        return 0.02;
    }

    @Override
    public String getAnimalClass() {
        return "Рептилия";
    }

    @Override
    public String getKind() {
        return "REPTILE";
    }

    @Override
    public String getExtra() {
        return String.valueOf(venomous);
    }

    @Override
    public String getFeature() {
        return venomous ? "ядовитая" : "неядовитая";
    }
}
