package zoo.service;

import java.time.LocalDate;
import zoo.exception.IncompatibleAnimalsException;
import zoo.model.Animal;
import zoo.model.Climate;
import zoo.model.Diet;
import zoo.model.Enclosure;
import zoo.model.FoodType;
import zoo.model.HealthStatus;

/** Демонстрационные данные: 8 вольеров, 23 животных, смотрители, осмотры, билеты. */
public final class DemoData {
    private DemoData() {
    }

    private static void animal(Zoo zoo, int enclosureId, String kind, String name, String species, int age,
                               double weight, Diet diet, Climate climate, FoodType food, String extra)
            throws IncompatibleAnimalsException {
        Animal a = AnimalFactory.create(kind, zoo.getAnimals().nextId(), name, species, age, weight, diet, climate, food, extra);
        zoo.registerAnimal(a);
        zoo.placeAnimal(a.getId(), enclosureId);
        // расписание: два кормления, время зависит от номера животного
        int shift = a.getId() % 3;
        zoo.setFeedingPlan(a.getId(), new int[]{8 + shift, 16 + shift});
    }

    public static void fill(Zoo zoo) {
        try {
            zoo.addEnclosure(new Enclosure(1, "Арктический берег", Climate.ARCTIC, 6));
            zoo.addEnclosure(new Enclosure(2, "Тропический павильон", Climate.TROPICAL, 8));
            zoo.addEnclosure(new Enclosure(3, "Пустыня (хищники)", Climate.DESERT, 5));
            zoo.addEnclosure(new Enclosure(4, "Пустыня (травоядные)", Climate.DESERT, 4));
            zoo.addEnclosure(new Enclosure(5, "Морской аквариум", Climate.AQUATIC, 10));
            zoo.addEnclosure(new Enclosure(6, "Пресный пруд", Climate.AQUATIC, 6));
            zoo.addEnclosure(new Enclosure(7, "Лесная поляна", Climate.TEMPERATE, 8));
            zoo.addEnclosure(new Enclosure(8, "Хищные птицы", Climate.TEMPERATE, 3));

            animal(zoo, 1, "SEAL", "Нептун", "Тюлень пятнистый", 8, 120, Diet.CARNIVORE, Climate.ARCTIC, FoodType.FISH, "серый");
            animal(zoo, 1, "SEAL", "Луна", "Тюлень пятнистый", 6, 95, Diet.CARNIVORE, Climate.ARCTIC, FoodType.FISH, "светло-серый");
            animal(zoo, 1, "MAMMAL", "Умка", "Белый медведь", 12, 450, Diet.CARNIVORE, Climate.ARCTIC, FoodType.FISH, "белый");
            animal(zoo, 1, "BIRD", "Белка", "Полярная сова", 4, 2.1, Diet.CARNIVORE, Climate.ARCTIC, FoodType.MEAT, "150");
            animal(zoo, 2, "BAT", "Тень", "Крыланчик", 2, 0.4, Diet.HERBIVORE, Climate.TROPICAL, FoodType.PLANTS, "бурый");
            animal(zoo, 2, "BIRD", "Рио", "Ара красный", 15, 1.2, Diet.HERBIVORE, Climate.TROPICAL, FoodType.GRAIN, "100");
            animal(zoo, 2, "BIRD", "Тони", "Тукан", 7, 0.7, Diet.OMNIVORE, Climate.TROPICAL, FoodType.PLANTS, "60");
            animal(zoo, 2, "REPTILE", "Гоша", "Зелёная игуана", 5, 4.5, Diet.HERBIVORE, Climate.TROPICAL, FoodType.PLANTS, "false");
            animal(zoo, 2, "MAMMAL", "Чита", "Капуцин", 9, 3.8, Diet.OMNIVORE, Climate.TROPICAL, FoodType.PLANTS, "коричневый");
            animal(zoo, 3, "REPTILE", "Гена", "Варан", 11, 18, Diet.CARNIVORE, Climate.DESERT, FoodType.MEAT, "false");
            animal(zoo, 3, "REPTILE", "Нагайна", "Очковая кобра", 6, 3.2, Diet.CARNIVORE, Climate.DESERT, FoodType.MEAT, "true");
            animal(zoo, 3, "REPTILE", "Ромка", "Сцинк", 3, 0.4, Diet.OMNIVORE, Climate.DESERT, FoodType.INSECTS, "false");
            animal(zoo, 4, "MAMMAL", "Горбун", "Верблюд", 14, 600, Diet.HERBIVORE, Climate.DESERT, FoodType.PLANTS, "песочный");
            animal(zoo, 4, "MAMMAL", "Дина", "Верблюд", 10, 550, Diet.HERBIVORE, Climate.DESERT, FoodType.PLANTS, "рыжий");
            animal(zoo, 5, "FISH", "Барни", "Серая акула", 9, 80, Diet.CARNIVORE, Climate.AQUATIC, FoodType.FISH, "морская");
            animal(zoo, 5, "FISH", "Мантис", "Скат", 7, 45, Diet.CARNIVORE, Climate.AQUATIC, FoodType.FISH, "морская");
            animal(zoo, 6, "FISH", "Кузя", "Карп", 4, 12, Diet.HERBIVORE, Climate.AQUATIC, FoodType.GRAIN, "пресная");
            animal(zoo, 6, "FISH", "Яша", "Карась", 3, 3, Diet.HERBIVORE, Climate.AQUATIC, FoodType.GRAIN, "пресная");
            animal(zoo, 6, "FISH", "Фёдор", "Осётр", 12, 35, Diet.OMNIVORE, Climate.AQUATIC, FoodType.FISH, "пресная");
            animal(zoo, 7, "MAMMAL", "Борис", "Лось", 8, 400, Diet.HERBIVORE, Climate.TEMPERATE, FoodType.PLANTS, "тёмно-бурый");
            animal(zoo, 7, "MAMMAL", "Рудольф", "Северный олень", 6, 150, Diet.HERBIVORE, Climate.TEMPERATE, FoodType.PLANTS, "серо-бурый");
            animal(zoo, 7, "MAMMAL", "Бизон", "Зубр", 10, 700, Diet.HERBIVORE, Climate.TEMPERATE, FoodType.PLANTS, "тёмно-коричневый");
            animal(zoo, 8, "BIRD", "Ухтыш", "Филин", 9, 3.0, Diet.CARNIVORE, Climate.TEMPERATE, FoodType.MEAT, "160");

            zoo.addKeeper("Орлов Сергей");
            zoo.addKeeper("Мельникова Ирина");
            zoo.addKeeper("Громов Павел");
            zoo.addKeeper("Зайцева Ольга");
            zoo.assignKeeper(1, 1);
            zoo.assignKeeper(1, 8);
            zoo.assignKeeper(2, 2);
            zoo.assignKeeper(2, 6);
            zoo.assignKeeper(3, 3);
            zoo.assignKeeper(3, 4);
            zoo.assignKeeper(4, 5);
            zoo.assignKeeper(4, 7);

            zoo.vetExam(3, "Воспаление лапы", "Антибиотики, покой", 4500, HealthStatus.SICK, LocalDate.of(2026, 11, 20));
            zoo.vetExam(9, "Простуда", "Витамины, тёплый режим", 1200, HealthStatus.RECOVERING, LocalDate.of(2026, 11, 28));
            zoo.vetExam(13, "Плановый осмотр", "Не требуется", 800, HealthStatus.HEALTHY, LocalDate.of(2026, 12, 1));

            zoo.buyFood(FoodType.MEAT, 60);
            zoo.buyFood(FoodType.FISH, 120);
            zoo.buyFood(FoodType.PLANTS, 400);
            zoo.buyFood(FoodType.GRAIN, 120);
            zoo.buyFood(FoodType.INSECTS, 0.003);

            String[] names = {"Иванов Пётр", "Смирнова Анна", "Кузнецов Лев", "Попова Мария", "Васильев Дед", "Петрова Алиса", "Соколов Егор", "Морозова Вера"};
            int[] ages = {35, 29, 8, 41, 67, 11, 22, 63};
            for (int i = 0; i < names.length; i++) {
                zoo.sellTicket(names[i], ages[i]);
            }
        } catch (IncompatibleAnimalsException e) {
            throw new IllegalStateException("Ошибка демонстрационных данных: " + e.getMessage(), e);
        }
    }
}
