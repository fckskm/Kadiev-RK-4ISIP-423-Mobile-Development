package zoo.service;

import java.time.LocalDate;
import zoo.exception.FoodShortageException;
import zoo.exception.IncompatibleAnimalsException;
import zoo.exception.ValidationException;
import zoo.model.Animal;
import zoo.model.Enclosure;
import zoo.model.FeedingPlan;
import zoo.model.FoodStock;
import zoo.model.FoodType;
import zoo.model.HealthStatus;
import zoo.model.Keeper;
import zoo.model.TicketType;
import zoo.model.VetRecord;
import zoo.model.Visitor;
import zoo.storage.AnimalStorage;
import zoo.storage.EnclosureStorage;
import zoo.storage.KeeperStorage;
import zoo.storage.PlanStorage;
import zoo.storage.VetRecordStorage;
import zoo.storage.VisitorStorage;

/** Зоопарк: хранилища и бизнес-операции (размещение, кормление, осмотры, билеты). */
public class Zoo {
    private final AnimalStorage animals = new AnimalStorage();
    private final EnclosureStorage enclosures = new EnclosureStorage();
    private final KeeperStorage keepers = new KeeperStorage();
    private final VetRecordStorage vetRecords = new VetRecordStorage();
    private final VisitorStorage visitors = new VisitorStorage();
    private final PlanStorage plans = new PlanStorage();
    private final FoodStock foodStock = new FoodStock();
    private final Logger logger;

    public Zoo(Logger logger) {
        this.logger = logger;
    }

    public AnimalStorage getAnimals() {
        return animals;
    }

    public EnclosureStorage getEnclosures() {
        return enclosures;
    }

    public KeeperStorage getKeepers() {
        return keepers;
    }

    public VetRecordStorage getVetRecords() {
        return vetRecords;
    }

    public VisitorStorage getVisitors() {
        return visitors;
    }

    public PlanStorage getPlans() {
        return plans;
    }

    public FoodStock getFoodStock() {
        return foodStock;
    }

    public Logger getLogger() {
        return logger;
    }

    /** Полная очистка данных (перед загрузкой из файла). */
    public void clearAll() {
        animals.clear();
        enclosures.clear();
        keepers.clear();
        vetRecords.clear();
        visitors.clear();
        plans.clear();
        for (FoodType t : FoodType.values()) {
            foodStock.set(t, 0);
        }
    }

    // ---------------------------------------------------------------- животные и вольеры

    public void addEnclosure(Enclosure enclosure) {
        if (enclosures.findById(enclosure.getId()) != null) {
            throw new ValidationException("Вольер с номером " + enclosure.getId() + " уже существует");
        }
        enclosures.add(enclosure);
        logger.log("Добавлен " + enclosure);
    }

    /** Регистрирует животное (без размещения в вольере). */
    public void registerAnimal(Animal animal) {
        if (animals.findById(animal.getId()) != null) {
            throw new ValidationException("Животное с номером " + animal.getId() + " уже есть");
        }
        animals.add(animal);
        logger.log("Принято животное: " + animal);
    }

    /** Размещение животного в вольере с проверкой правил. */
    public void placeAnimal(int animalId, int enclosureId) throws IncompatibleAnimalsException {
        Animal animal = requireAnimal(animalId);
        Enclosure target = requireEnclosure(enclosureId);
        if (animal.getEnclosureId() != 0) {
            throw new ValidationException("«" + animal.getName() + "» уже живёт в вольере №" + animal.getEnclosureId()
                    + ", используйте перемещение");
        }
        target.add(animal);
        logger.log("«" + animal.getName() + "» размещён в вольере №" + enclosureId);
    }

    /** Перемещение: если новый вольер не подходит, животное остаётся на прежнем месте. */
    public void moveAnimal(int animalId, int enclosureId) throws IncompatibleAnimalsException {
        Animal animal = requireAnimal(animalId);
        Enclosure target = requireEnclosure(enclosureId);
        int fromId = animal.getEnclosureId();
        if (fromId == enclosureId) {
            throw new ValidationException("Животное уже находится в вольере №" + enclosureId);
        }
        target.checkCanAccept(animal);
        if (fromId != 0) {
            requireEnclosure(fromId).remove(animal);
        }
        target.add(animal);
        logger.log("«" + animal.getName() + "» перемещён: вольер №" + fromId + " -> №" + enclosureId);
    }

    public void removeAnimal(int animalId) {
        Animal animal = requireAnimal(animalId);
        if (animal.getEnclosureId() != 0) {
            requireEnclosure(animal.getEnclosureId()).remove(animal);
        }
        plans.removeByAnimal(animalId);
        animals.removeById(animalId);
        logger.log("Животное «" + animal.getName() + "» убыло из зоопарка");
    }

    public Animal requireAnimal(int id) {
        Animal a = animals.findById(id);
        if (a == null) {
            throw new ValidationException("Нет животного с номером " + id);
        }
        return a;
    }

    public Enclosure requireEnclosure(int id) {
        Enclosure e = enclosures.findById(id);
        if (e == null) {
            throw new ValidationException("Нет вольера с номером " + id);
        }
        return e;
    }

    // ---------------------------------------------------------------- кормление

    public void setFeedingPlan(int animalId, int[] hours) {
        requireAnimal(animalId);
        plans.put(new FeedingPlan(animalId, hours));
        logger.log("Установлено расписание кормления животного №" + animalId);
    }

    /** Одно кормление: списывает порцию со склада. Порция = суточная норма / число кормлений. */
    public double feedAnimal(Animal animal) {
        FeedingPlan plan = plans.findByAnimal(animal.getId());
        int times = plan == null ? 1 : plan.getHours().length;
        double portion = animal.getDailyFoodKg() / times;
        foodStock.take(animal.getFood(), portion);
        logger.log(String.format("Покормлен «%s»: %.2f кг (%s)", animal.getName(), portion, animal.getFood().getTitle()));
        return portion;
    }

    /**
     * Кормление всех животных, у кого в указанный час по расписанию кормление.
     * Нехватка корма не прерывает обход: такие животные попадают в журнал.
     */
    public String[] feedHour(int hour) {
        String[] lines = new String[Math.max(1, animals.size())];
        int n = 0;
        for (int i = 0; i < animals.size(); i++) {
            Animal a = animals.get(i);
            FeedingPlan plan = plans.findByAnimal(a.getId());
            if (plan == null || !plan.isFeedingHour(hour)) {
                continue;
            }
            try {
                double kg = feedAnimal(a);
                lines[n++] = String.format("%02d:00  %s «%s» накормлен(а): %.2f кг", hour, a.getSpecies(), a.getName(), kg);
            } catch (FoodShortageException e) {
                logger.log("НЕХВАТКА КОРМА: " + a.getName() + " - " + e.getMessage());
                lines[n++] = String.format("%02d:00  %s «%s» НЕ накормлен(а): %s", hour, a.getSpecies(), a.getName(), e.getMessage());
            }
        }
        String[] result = new String[n];
        for (int i = 0; i < n; i++) {
            result[i] = lines[i];
        }
        return result;
    }

    // ---------------------------------------------------------------- ветеринария

    public VetRecord vetExam(int animalId, String diagnosis, String treatment, double cost,
                             HealthStatus result, LocalDate date) {
        Animal animal = requireAnimal(animalId);
        VetRecord record = new VetRecord(vetRecords.nextId(), animalId, date, diagnosis, treatment, cost, result);
        vetRecords.add(record);
        animal.setStatus(result);
        logger.log("Осмотр «" + animal.getName() + "»: " + diagnosis + " -> " + result.getTitle());
        return record;
    }

    // ---------------------------------------------------------------- смотрители

    public Keeper addKeeper(String name) {
        Keeper keeper = new Keeper(keepers.nextId(), name);
        keepers.add(keeper);
        logger.log("Принят на работу " + keeper);
        return keeper;
    }

    public void assignKeeper(int keeperId, int enclosureId) {
        Keeper keeper = keepers.findById(keeperId);
        if (keeper == null) {
            throw new ValidationException("Нет смотрителя с номером " + keeperId);
        }
        requireEnclosure(enclosureId);
        keeper.assign(enclosureId);
        logger.log("Смотритель " + keeper.getName() + " закреплён за вольером №" + enclosureId);
    }

    // ---------------------------------------------------------------- билеты

    public Visitor sellTicket(String name, int age) {
        TicketType type = TicketType.forAge(age);
        Visitor visitor = new Visitor(visitors.nextId(), name, age, type);
        visitors.add(visitor);
        logger.log("Продан " + visitor);
        return visitor;
    }

    public long ticketRevenue() {
        long sum = 0;
        for (int i = 0; i < visitors.size(); i++) {
            sum += visitors.get(i).getTicket().getPrice();
        }
        return sum;
    }

    /** Закупка корма на склад. */
    public void buyFood(FoodType type, double kg) {
        foodStock.add(type, kg);
        logger.log(String.format("Закуплено %.1f кг: %s", kg, type.getTitle()));
    }
}
