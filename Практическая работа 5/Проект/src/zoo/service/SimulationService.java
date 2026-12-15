package zoo.service;

import java.io.PrintStream;
import java.util.Random;
import zoo.model.Animal;
import zoo.model.HealthStatus;
import zoo.model.Keeper;
import zoo.model.Visitor;
import java.time.LocalDate;

/**
 * Пошаговая симуляция дня зоопарка: обычный цикл по часам (с 8 до 20), без потоков.
 * Каждый час: кормление по расписанию, посетители, обход смотрителей (9 ч), ветеринарный обход (12 ч).
 */
public class SimulationService {
    public static final int OPEN_HOUR = 8;
    public static final int CLOSE_HOUR = 20;

    private final Zoo zoo;
    private final Random random;

    public SimulationService(Zoo zoo, long seed) {
        this.zoo = zoo;
        this.random = new Random(seed);
    }

    public void simulateDay(PrintStream out) {
        int visitorsBefore = zoo.getVisitors().size();
        long revenueBefore = zoo.ticketRevenue();
        int fed = 0;
        int missed = 0;
        out.println("=== СИМУЛЯЦИЯ ДНЯ ЗООПАРКА ===");
        for (int hour = OPEN_HOUR; hour <= CLOSE_HOUR; hour++) {
            out.println("--- " + String.format("%02d:00", hour) + " ---");
            String[] feedLines = zoo.feedHour(hour);
            for (int i = 0; i < feedLines.length; i++) {
                out.println("  " + feedLines[i]);
                if (feedLines[i].contains("НЕ накормлен")) {
                    missed++;
                } else {
                    fed++;
                }
            }
            if (hour == 9) {
                keeperRound(out);
            }
            if (hour == 12) {
                vetRound(out);
            }
            int arrived = random.nextInt(5) + 1;
            for (int v = 0; v < arrived; v++) {
                int age = 3 + random.nextInt(70);
                Visitor visitor = zoo.sellTicket("Посетитель " + (zoo.getVisitors().size() + 1), age);
                if (v == 0) {
                    out.println("  Пришло посетителей: " + arrived + ", первый: " + visitor);
                }
            }
            randomIllness(out);
        }
        out.println("=== ИТОГИ ДНЯ ===");
        out.println("  Кормлений выполнено: " + fed + ", пропущено из-за нехватки корма: " + missed);
        out.println("  Посетителей за день: " + (zoo.getVisitors().size() - visitorsBefore));
        out.println("  Выручка за день: " + (zoo.ticketRevenue() - revenueBefore) + " руб.");
        int sick = 0;
        for (int i = 0; i < zoo.getAnimals().size(); i++) {
            if (zoo.getAnimals().get(i).getStatus().needsVet()) {
                sick++;
            }
        }
        out.println("  Животных, нуждающихся в лечении, на конец дня: " + sick);
    }

    private void keeperRound(PrintStream out) {
        for (int i = 0; i < zoo.getKeepers().size(); i++) {
            Keeper k = zoo.getKeepers().get(i);
            int animals = 0;
            int[] ids = k.getEnclosureIds();
            for (int j = 0; j < ids.length; j++) {
                animals += zoo.getEnclosures().findById(ids[j]).getCount();
            }
            out.println("  Обход: " + k.getName() + " проверил вольеров: " + ids.length + ", животных: " + animals);
        }
    }

    private void vetRound(PrintStream out) {
        for (int i = 0; i < zoo.getAnimals().size(); i++) {
            Animal a = zoo.getAnimals().get(i);
            if (a.getStatus() == HealthStatus.SICK) {
                zoo.vetExam(a.getId(), "Повторный осмотр", "Продолжение лечения", 1500, HealthStatus.RECOVERING, LocalDate.now());
                out.println("  Ветеринар: «" + a.getName() + "» теперь выздоравливает");
            } else if (a.getStatus() == HealthStatus.RECOVERING) {
                zoo.vetExam(a.getId(), "Контрольный осмотр", "Лечение завершено", 800, HealthStatus.HEALTHY, LocalDate.now());
                out.println("  Ветеринар: «" + a.getName() + "» здоров");
            }
        }
    }

    private void randomIllness(PrintStream out) {
        if (random.nextInt(100) < 10 && zoo.getAnimals().size() > 0) {
            Animal a = zoo.getAnimals().get(random.nextInt(zoo.getAnimals().size()));
            if (a.getStatus() == HealthStatus.HEALTHY) {
                a.setStatus(HealthStatus.SICK);
                zoo.getLogger().log("Заболело животное «" + a.getName() + "»");
                out.println("  Внимание: заболело животное «" + a.getName() + "» (" + a.getSpecies() + ")");
            }
        }
    }
}
