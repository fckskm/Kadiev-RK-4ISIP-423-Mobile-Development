package zoo.ui;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Scanner;
import zoo.exception.FoodShortageException;
import zoo.exception.IncompatibleAnimalsException;
import zoo.exception.StorageFormatException;
import zoo.exception.ValidationException;
import zoo.model.Animal;
import zoo.model.Climate;
import zoo.model.Diet;
import zoo.model.Enclosure;
import zoo.model.FeedingPlan;
import zoo.model.Flyable;
import zoo.model.FoodType;
import zoo.model.HealthStatus;
import zoo.model.Keeper;
import zoo.model.Swimmable;
import zoo.model.VetRecord;
import zoo.model.Visitor;
import zoo.service.AnimalFactory;
import zoo.service.ReportService;
import zoo.service.SimulationService;
import zoo.service.Zoo;
import zoo.storage.AnimalComparator;
import zoo.storage.ByAgeComparator;
import zoo.storage.ByFoodComparator;
import zoo.storage.ByNameComparator;
import zoo.storage.FileStorage;

/** Консольное меню с подменю. Любой неверный ввод приводит к повторному запросу, а не к падению. */
public class ConsoleUi {
    private static final String DATA_FILE = "zoo_data.csv";

    /** Внутреннее исключение: поток ввода закончился (Ctrl+Z / конец файла). */
    private static class InputEndedException extends RuntimeException {
        InputEndedException() {
            super("Ввод завершён");
        }
    }

    private final Zoo zoo;
    private final ReportService reports;
    private final Scanner scanner;
    private final boolean echo;

    public ConsoleUi(Zoo zoo, Scanner scanner) {
        this.zoo = zoo;
        this.reports = new ReportService(zoo);
        this.scanner = scanner;
        this.echo = System.console() == null; // при вводе из файла показываем введённые строки
    }

    // ------------------------------------------------------------------ ввод

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new InputEndedException();
        }
        String line = scanner.nextLine();
        if (echo) {
            System.out.println(line);
        }
        return line.trim();
    }

    private String readText(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("  ! Значение не может быть пустым, повторите ввод");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) {
                    System.out.println("  ! Введите число от " + min + " до " + max);
                } else {
                    return v;
                }
            } catch (NumberFormatException e) {
                System.out.println("  ! Нужно целое число, получено: «" + s + "»");
            }
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            String s = readLine(prompt).replace(',', '.');
            try {
                double v = Double.parseDouble(s);
                if (v < min || v > max) {
                    System.out.println("  ! Введите число от " + min + " до " + max);
                } else {
                    return v;
                }
            } catch (NumberFormatException e) {
                System.out.println("  ! Нужно число, получено: «" + s + "»");
            }
        }
    }

    private Diet readDiet() {
        Diet[] all = Diet.values();
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].getTitle());
        }
        return all[readInt("Тип питания: ", 1, all.length) - 1];
    }

    private Climate readClimate() {
        Climate[] all = Climate.values();
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].getTitle());
        }
        return all[readInt("Климат: ", 1, all.length) - 1];
    }

    private FoodType readFood() {
        FoodType[] all = FoodType.values();
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i].getTitle());
        }
        return all[readInt("Вид корма: ", 1, all.length) - 1];
    }

    // ------------------------------------------------------------------ главное меню

    public void run() {
        System.out.println("Добро пожаловать в информационную систему зоопарка «Сафари»");
        try {
            while (true) {
                System.out.println();
                System.out.println("========== ГЛАВНОЕ МЕНЮ ==========");
                System.out.println(" 1. Животные");
                System.out.println(" 2. Вольеры");
                System.out.println(" 3. Кормление и склад");
                System.out.println(" 4. Ветеринария");
                System.out.println(" 5. Смотрители");
                System.out.println(" 6. Билеты и посетители");
                System.out.println(" 7. Отчёты");
                System.out.println(" 8. Данные (сохранение и загрузка)");
                System.out.println(" 9. Симуляция дня зоопарка");
                System.out.println("10. Журнал действий");
                System.out.println(" 0. Выход");
                int choice = readInt("Выбор: ", 0, 10);
                if (choice == 0) {
                    break;
                }
                try {
                    switch (choice) {
                        case 1: animalsMenu(); break;
                        case 2: enclosuresMenu(); break;
                        case 3: feedingMenu(); break;
                        case 4: vetMenu(); break;
                        case 5: keepersMenu(); break;
                        case 6: ticketsMenu(); break;
                        case 7: reportsMenu(); break;
                        case 8: dataMenu(); break;
                        case 9: new SimulationService(zoo, 2026).simulateDay(System.out); break;
                        case 10: showLog(); break;
                        default: break;
                    }
                } catch (ValidationException | FoodShortageException | StorageFormatException e) {
                    System.out.println("  ОШИБКА: " + e.getMessage());
                }
            }
        } catch (InputEndedException e) {
            System.out.println();
            System.out.println("Ввод завершён, работа программы остановлена.");
        }
        zoo.getLogger().log("Работа программы завершена");
        System.out.println("До свидания!");
    }

    // ------------------------------------------------------------------ животные

    private void animalsMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Животные ---");
            System.out.println("1. Список животных");
            System.out.println("2. Добавить животное");
            System.out.println("3. Разместить в вольере");
            System.out.println("4. Переместить в другой вольер");
            System.out.println("5. Убрать из зоопарка");
            System.out.println("6. Поиск по кличке или виду");
            System.out.println("7. Сортировка списка");
            System.out.println("8. Особенности (полёт / плавание)");
            System.out.println("0. Назад");
            int c = readInt("Выбор: ", 0, 8);
            if (c == 0) {
                return;
            }
            try {
                switch (c) {
                    case 1: printAnimals(zoo.getAnimals().toArray()); break;
                    case 2: addAnimal(); break;
                    case 3: placeAnimal(); break;
                    case 4: moveAnimal(); break;
                    case 5: removeAnimal(); break;
                    case 6: searchAnimals(); break;
                    case 7: sortAnimals(); break;
                    case 8: showAbilities(); break;
                    default: break;
                }
            } catch (IncompatibleAnimalsException e) {
                System.out.println("  НЕЛЬЗЯ РАЗМЕСТИТЬ: " + e.getMessage());
            } catch (ValidationException | NumberFormatException e) {
                System.out.println("  ОШИБКА: " + e.getMessage());
            }
        }
    }

    private void printAnimals(Animal[] list) {
        if (list.length == 0) {
            System.out.println("  (список пуст)");
            return;
        }
        System.out.println(String.format("%-4s %-12s %-18s %-14s %-4s %-8s %-8s %s", "№", "Кличка", "Вид", "Класс", "Лет", "Масса", "Вольер", "Здоровье"));
        for (int i = 0; i < list.length; i++) {
            Animal a = list[i];
            System.out.println(String.format("%-4d %-12s %-18s %-14s %-4d %-8.1f %-8s %s", a.getId(), a.getName(), a.getSpecies(),
                    a.getAnimalClass(), a.getAge(), a.getWeightKg(), a.getEnclosureId() == 0 ? "-" : String.valueOf(a.getEnclosureId()),
                    a.getStatus().getTitle()));
        }
        System.out.println("Всего: " + list.length);
    }

    private void addAnimal() throws IncompatibleAnimalsException {
        for (int i = 0; i < AnimalFactory.KINDS.length; i++) {
            System.out.println("  " + (i + 1) + ". " + AnimalFactory.KIND_TITLES[i]);
        }
        int k = readInt("Тип животного: ", 1, AnimalFactory.KINDS.length) - 1;
        String kind = AnimalFactory.KINDS[k];
        String name = readText("Кличка: ");
        String species = readText("Вид (например, Лев): ");
        int age = readInt("Возраст (лет): ", 0, 150);
        double weight = readDouble("Масса (кг): ", 0.01, 10000);
        Diet diet = readDiet();
        Climate climate = readClimate();
        FoodType food = readFood();
        String extra;
        if (kind.equals("BIRD")) {
            extra = String.valueOf(readInt("Размах крыльев (см): ", 1, 500));
        } else if (kind.equals("REPTILE")) {
            extra = readInt("Ядовитая? 1 - да, 0 - нет: ", 0, 1) == 1 ? "true" : "false";
        } else if (kind.equals("FISH")) {
            extra = readInt("Вода: 1 - пресная, 2 - морская: ", 1, 2) == 1 ? "пресная" : "морская";
        } else {
            extra = readText("Окрас: ");
        }
        Animal animal = AnimalFactory.create(kind, zoo.getAnimals().nextId(), name, species, age, weight, diet, climate, food, extra);
        zoo.registerAnimal(animal);
        System.out.println("  Животное принято: " + animal);
        int enclosureId = readInt("Номер вольера для размещения (0 — позже): ", 0, 9999);
        if (enclosureId != 0) {
            try {
                zoo.placeAnimal(animal.getId(), enclosureId);
                System.out.println("  Размещено в вольере №" + enclosureId);
            } catch (IncompatibleAnimalsException | ValidationException e) {
                System.out.println("  Не размещено: " + e.getMessage());
                System.out.println("  Животное остаётся в списке без вольера.");
            }
        }
    }

    private void placeAnimal() throws IncompatibleAnimalsException {
        int id = readInt("Номер животного: ", 1, 9999);
        int enclosureId = readInt("Номер вольера: ", 1, 9999);
        zoo.placeAnimal(id, enclosureId);
        System.out.println("  Готово: животное размещено.");
    }

    private void moveAnimal() throws IncompatibleAnimalsException {
        int id = readInt("Номер животного: ", 1, 9999);
        int enclosureId = readInt("Номер нового вольера: ", 1, 9999);
        zoo.moveAnimal(id, enclosureId);
        System.out.println("  Готово: животное перемещено.");
    }

    private void removeAnimal() {
        int id = readInt("Номер животного: ", 1, 9999);
        Animal a = zoo.requireAnimal(id);
        String answer = readLine("Убрать «" + a.getName() + "» из зоопарка? (да/нет): ");
        if (answer.equalsIgnoreCase("да")) {
            zoo.removeAnimal(id);
            System.out.println("  Животное удалено.");
        } else {
            System.out.println("  Отменено.");
        }
    }

    private void searchAnimals() {
        String q = readText("Часть клички или вида: ");
        printAnimals(zoo.getAnimals().search(q));
    }

    private void sortAnimals() {
        System.out.println("  1. По кличке  2. По возрасту  3. По суточной норме корма");
        int field = readInt("Поле сортировки: ", 1, 3);
        System.out.println("  1. Сортировка вставками  2. Сортировка выбором");
        int algo = readInt("Алгоритм: ", 1, 2);
        AnimalComparator cmp = field == 1 ? new ByNameComparator() : field == 2 ? new ByAgeComparator() : new ByFoodComparator();
        System.out.println("  Сортировка " + cmp.title() + (algo == 1 ? " (вставками)" : " (выбором)"));
        printAnimals(zoo.getAnimals().sorted(cmp, algo == 1));
    }

    /** Полиморфизм: через ссылку на Animal определяем интерфейсы Flyable и Swimmable. */
    private void showAbilities() {
        Animal[] all = zoo.getAnimals().toArray();
        int shown = 0;
        for (int i = 0; i < all.length; i++) {
            Animal a = all[i];
            if (a instanceof Flyable) {
                System.out.println("  [полёт] " + ((Flyable) a).fly());
                shown++;
            }
            if (a instanceof Swimmable) {
                System.out.println("  [плавание] " + ((Swimmable) a).swim());
                shown++;
            }
        }
        System.out.println("Всего особенностей: " + shown);
    }

    // ------------------------------------------------------------------ вольеры

    private void enclosuresMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Вольеры ---");
            System.out.println("1. Список вольеров");
            System.out.println("2. Добавить вольер");
            System.out.println("3. Состав вольера");
            System.out.println("0. Назад");
            int c = readInt("Выбор: ", 0, 3);
            if (c == 0) {
                return;
            }
            try {
                if (c == 1) {
                    for (int i = 0; i < zoo.getEnclosures().size(); i++) {
                        System.out.println("  " + zoo.getEnclosures().get(i));
                    }
                } else if (c == 2) {
                    String name = readText("Название: ");
                    Climate climate = readClimate();
                    int capacity = readInt("Вместимость (1-100): ", 1, 100);
                    zoo.addEnclosure(new Enclosure(zoo.getEnclosures().nextId(), name, climate, capacity));
                    System.out.println("  Вольер добавлен.");
                } else {
                    Enclosure e = zoo.requireEnclosure(readInt("Номер вольера: ", 1, 9999));
                    System.out.println("  " + e);
                    printAnimals(e.getAnimals());
                }
            } catch (ValidationException e) {
                System.out.println("  ОШИБКА: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ кормление

    private void feedingMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Кормление и склад ---");
            System.out.println("1. Остатки корма на складе");
            System.out.println("2. Закупить корм");
            System.out.println("3. Задать расписание кормления животного");
            System.out.println("4. Показать расписание");
            System.out.println("5. Выполнить кормление за указанный час");
            System.out.println("6. Накормить одно животное сейчас");
            System.out.println("0. Назад");
            int c = readInt("Выбор: ", 0, 6);
            if (c == 0) {
                return;
            }
            try {
                switch (c) {
                    case 1:
                        for (FoodType t : FoodType.values()) {
                            System.out.println(String.format("  %-18s %8.3f кг  (%.0f руб./кг)", t.getTitle(), zoo.getFoodStock().get(t), t.getPricePerKg()));
                        }
                        break;
                    case 2: {
                        FoodType t = readFood();
                        double kg = readDouble("Сколько кг: ", 0.001, 100000);
                        zoo.buyFood(t, kg);
                        System.out.println("  Закуплено.");
                        break;
                    }
                    case 3: {
                        int id = readInt("Номер животного: ", 1, 9999);
                        int times = readInt("Кормлений в сутки (1-6): ", 1, 6);
                        int[] hours = new int[times];
                        for (int i = 0; i < times; i++) {
                            hours[i] = readInt("  Час кормления №" + (i + 1) + " (0-23): ", 0, 23);
                        }
                        zoo.setFeedingPlan(id, hours);
                        System.out.println("  Расписание сохранено.");
                        break;
                    }
                    case 4:
                        for (int i = 0; i < zoo.getPlans().size(); i++) {
                            FeedingPlan p = zoo.getPlans().get(i);
                            Animal a = zoo.getAnimals().findById(p.getAnimalId());
                            System.out.println("  " + (a == null ? "?" : a.getName()) + ": " + p);
                        }
                        break;
                    case 5: {
                        int hour = readInt("Час (0-23): ", 0, 23);
                        String[] lines = zoo.feedHour(hour);
                        if (lines.length == 0) {
                            System.out.println("  В этот час кормлений нет.");
                        }
                        for (int i = 0; i < lines.length; i++) {
                            System.out.println("  " + lines[i]);
                        }
                        break;
                    }
                    case 6: {
                        Animal a = zoo.requireAnimal(readInt("Номер животного: ", 1, 9999));
                        double kg = zoo.feedAnimal(a);
                        System.out.println(String.format("  «%s» накормлен(а): %.2f кг", a.getName(), kg));
                        break;
                    }
                    default:
                        break;
                }
            } catch (FoodShortageException e) {
                System.out.println("  НЕХВАТКА КОРМА: " + e.getMessage());
            } catch (ValidationException e) {
                System.out.println("  ОШИБКА: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ ветеринария

    private void vetMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Ветеринария ---");
            System.out.println("1. Провести осмотр");
            System.out.println("2. История осмотров животного");
            System.out.println("3. Список больных");
            System.out.println("0. Назад");
            int c = readInt("Выбор: ", 0, 3);
            if (c == 0) {
                return;
            }
            try {
                if (c == 1) {
                    int id = readInt("Номер животного: ", 1, 9999);
                    zoo.requireAnimal(id);
                    String diagnosis = readText("Диагноз: ");
                    String treatment = readText("Лечение: ");
                    double cost = readDouble("Стоимость (руб.): ", 0, 10000000);
                    System.out.println("  1. Здоров  2. Болен  3. Выздоравливает");
                    HealthStatus result = HealthStatus.values()[readInt("Результат: ", 1, 3) - 1];
                    VetRecord r = zoo.vetExam(id, diagnosis, treatment, cost, result, LocalDate.now());
                    System.out.println("  Запись добавлена: " + r);
                } else if (c == 2) {
                    int id = readInt("Номер животного: ", 1, 9999);
                    zoo.requireAnimal(id);
                    int n = 0;
                    for (int i = 0; i < zoo.getVetRecords().size(); i++) {
                        if (zoo.getVetRecords().get(i).getAnimalId() == id) {
                            System.out.println("  " + zoo.getVetRecords().get(i));
                            n++;
                        }
                    }
                    if (n == 0) {
                        System.out.println("  Осмотров не было.");
                    }
                } else {
                    System.out.print(reports.sickReport());
                }
            } catch (ValidationException e) {
                System.out.println("  ОШИБКА: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ смотрители

    private void keepersMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Смотрители ---");
            System.out.println("1. Список смотрителей");
            System.out.println("2. Принять смотрителя");
            System.out.println("3. Закрепить смотрителя за вольером");
            System.out.println("0. Назад");
            int c = readInt("Выбор: ", 0, 3);
            if (c == 0) {
                return;
            }
            try {
                if (c == 1) {
                    for (int i = 0; i < zoo.getKeepers().size(); i++) {
                        Keeper k = zoo.getKeepers().get(i);
                        StringBuilder ids = new StringBuilder();
                        int[] e = k.getEnclosureIds();
                        for (int j = 0; j < e.length; j++) {
                            ids.append(j > 0 ? ", " : "").append(e[j]);
                        }
                        System.out.println("  " + k + " [вольеры: " + ids + "]");
                    }
                } else if (c == 2) {
                    zoo.addKeeper(readText("ФИО: "));
                    System.out.println("  Смотритель принят.");
                } else {
                    int keeperId = readInt("Номер смотрителя: ", 1, 9999);
                    int enclosureId = readInt("Номер вольера: ", 1, 9999);
                    zoo.assignKeeper(keeperId, enclosureId);
                    System.out.println("  Закреплено.");
                }
            } catch (ValidationException e) {
                System.out.println("  ОШИБКА: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ билеты

    private void ticketsMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Билеты и посетители ---");
            System.out.println("1. Продать билет");
            System.out.println("2. Список проданных билетов");
            System.out.println("3. Выручка");
            System.out.println("0. Назад");
            int c = readInt("Выбор: ", 0, 3);
            if (c == 0) {
                return;
            }
            try {
                if (c == 1) {
                    String name = readText("Имя посетителя: ");
                    int age = readInt("Возраст: ", 0, 120);
                    Visitor v = zoo.sellTicket(name, age);
                    System.out.println("  " + v);
                } else if (c == 2) {
                    for (int i = 0; i < zoo.getVisitors().size(); i++) {
                        System.out.println("  " + zoo.getVisitors().get(i));
                    }
                } else {
                    System.out.println("  Выручка: " + zoo.ticketRevenue() + " руб. (билетов: " + zoo.getVisitors().size() + ")");
                }
            } catch (ValidationException e) {
                System.out.println("  ОШИБКА: " + e.getMessage());
            }
        }
    }

    // ------------------------------------------------------------------ отчёты, данные, журнал

    private void reportsMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Отчёты ---");
            System.out.println("1. Затраты на корм");
            System.out.println("2. Заполненность вольеров");
            System.out.println("3. Больные животные и ветеринарные затраты");
            System.out.println("4. Смотрители и продажа билетов");
            System.out.println("0. Назад");
            int c = readInt("Выбор: ", 0, 4);
            if (c == 0) {
                return;
            }
            String text = c == 1 ? reports.foodCostReport() : c == 2 ? reports.enclosureReport()
                    : c == 3 ? reports.sickReport() : reports.staffAndTicketsReport();
            System.out.println();
            System.out.print(text);
            zoo.getLogger().log("Сформирован отчёт №" + c);
        }
    }

    private void dataMenu() {
        System.out.println();
        System.out.println("--- Данные ---");
        System.out.println("1. Сохранить в файл " + DATA_FILE);
        System.out.println("2. Загрузить из файла " + DATA_FILE);
        System.out.println("0. Назад");
        int c = readInt("Выбор: ", 0, 2);
        try {
            if (c == 1) {
                FileStorage.save(zoo, DATA_FILE);
                System.out.println("  Данные сохранены.");
            } else if (c == 2) {
                FileStorage.LoadResult r = FileStorage.load(zoo, DATA_FILE);
                System.out.println("  Загрузка завершена: принято строк " + r.loaded + ", пропущено повреждённых " + r.skipped);
                for (int i = 0; i < r.problems.length; i++) {
                    System.out.println("    - " + r.problems[i]);
                }
            }
        } catch (IOException e) {
            System.out.println("  ОШИБКА ФАЙЛА: " + e.getMessage());
        }
    }

    private void showLog() {
        String[] last = zoo.getLogger().last(15);
        System.out.println("Последние записи журнала (всего " + zoo.getLogger().size() + "):");
        for (int i = 0; i < last.length; i++) {
            System.out.println("  " + last[i]);
        }
    }
}
