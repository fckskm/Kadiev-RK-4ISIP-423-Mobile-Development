package zoo.model;

/** Летучая мышь: млекопитающее, которое умеет летать. */
public class Bat extends Mammal implements Flyable {
    public Bat(int id, String name, String species, int age, double weightKg,
               Diet diet, Climate climate, FoodType food, String furColor) {
        super(id, name, species, age, weightKg, diet, climate, food, furColor);
    }

    @Override
    public double getFoodCoefficient() {
        return 0.30; // мелкие летающие звери едят много относительно массы
    }

    @Override
    public String getKind() {
        return "BAT";
    }

    @Override
    public int getMaxAltitudeM() {
        return 300;
    }

    @Override
    public String fly() {
        return getName() + " летает на высоте до " + getMaxAltitudeM() + " м";
    }

    @Override
    public String getFeature() {
        return super.getFeature() + ", летает до " + getMaxAltitudeM() + " м";
    }
}
