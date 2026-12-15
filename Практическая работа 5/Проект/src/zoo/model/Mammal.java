package zoo.model;

/** Млекопитающее. */
public class Mammal extends Animal {
    private String furColor;

    public Mammal(int id, String name, String species, int age, double weightKg,
                  Diet diet, Climate climate, FoodType food, String furColor) {
        super(id, name, species, age, weightKg, diet, climate, food);
        this.furColor = furColor == null ? "не указан" : furColor.trim();
    }

    public String getFurColor() {
        return furColor;
    }

    @Override
    public double getFoodCoefficient() {
        return 0.04;
    }

    @Override
    public String getAnimalClass() {
        return "Млекопитающее";
    }

    @Override
    public String getKind() {
        return "MAMMAL";
    }

    @Override
    public String getExtra() {
        return furColor;
    }

    @Override
    public String getFeature() {
        return "окрас: " + furColor;
    }
}
