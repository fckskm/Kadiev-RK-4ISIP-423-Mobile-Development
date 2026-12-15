package zoo.model;

/** Тюлень: млекопитающее, которое умеет плавать. */
public class Seal extends Mammal implements Swimmable {
    public Seal(int id, String name, String species, int age, double weightKg,
                Diet diet, Climate climate, FoodType food, String furColor) {
        super(id, name, species, age, weightKg, diet, climate, food, furColor);
    }

    @Override
    public double getFoodCoefficient() {
        return 0.06;
    }

    @Override
    public String getKind() {
        return "SEAL";
    }

    @Override
    public int getMaxDepthM() {
        return 100;
    }

    @Override
    public String swim() {
        return getName() + " ныряет на глубину до " + getMaxDepthM() + " м";
    }

    @Override
    public String getFeature() {
        return super.getFeature() + ", ныряет до " + getMaxDepthM() + " м";
    }
}
