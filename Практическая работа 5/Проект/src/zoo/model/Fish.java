package zoo.model;

/** Рыба. */
public class Fish extends Animal implements Swimmable {
    private final String waterType;

    public Fish(int id, String name, String species, int age, double weightKg,
                Diet diet, Climate climate, FoodType food, String waterType) {
        super(id, name, species, age, weightKg, diet, climate, food);
        this.waterType = waterType == null ? "пресная" : waterType.trim();
    }

    public String getWaterType() {
        return waterType;
    }

    @Override
    public double getFoodCoefficient() {
        return 0.05;
    }

    @Override
    public String getAnimalClass() {
        return "Рыба";
    }

    @Override
    public String getKind() {
        return "FISH";
    }

    @Override
    public String getExtra() {
        return waterType;
    }

    @Override
    public int getMaxDepthM() {
        return "морская".equalsIgnoreCase(waterType) ? 200 : 30;
    }

    @Override
    public String swim() {
        return getName() + " плавает на глубине до " + getMaxDepthM() + " м";
    }

    @Override
    public String getFeature() {
        return "вода: " + waterType + ", глубина до " + getMaxDepthM() + " м";
    }
}
