package zoo.service;

import zoo.exception.StorageFormatException;
import zoo.model.Animal;
import zoo.model.Bat;
import zoo.model.Bird;
import zoo.model.Climate;
import zoo.model.Diet;
import zoo.model.Fish;
import zoo.model.FoodType;
import zoo.model.Mammal;
import zoo.model.Reptile;
import zoo.model.Seal;

/** Создание животных по коду типа (используется меню и загрузкой из файла). */
public final class AnimalFactory {
    public static final String[] KINDS = {"MAMMAL", "BAT", "SEAL", "BIRD", "REPTILE", "FISH"};
    public static final String[] KIND_TITLES = {"Млекопитающее", "Летучая мышь", "Тюлень", "Птица", "Рептилия", "Рыба"};

    private AnimalFactory() {
    }

    public static Animal create(String kind, int id, String name, String species, int age, double weight,
                                Diet diet, Climate climate, FoodType food, String extra) {
        switch (kind) {
            case "MAMMAL":
                return new Mammal(id, name, species, age, weight, diet, climate, food, extra);
            case "BAT":
                return new Bat(id, name, species, age, weight, diet, climate, food, extra);
            case "SEAL":
                return new Seal(id, name, species, age, weight, diet, climate, food, extra);
            case "BIRD":
                return new Bird(id, name, species, age, weight, diet, climate, food, Integer.parseInt(extra.trim()));
            case "REPTILE":
                return new Reptile(id, name, species, age, weight, diet, climate, food, Boolean.parseBoolean(extra.trim()));
            case "FISH":
                return new Fish(id, name, species, age, weight, diet, climate, food, extra);
            default:
                throw new StorageFormatException("Неизвестный тип животного: " + kind);
        }
    }
}
