package zoo.service;

import zoo.model.Animal;
import zoo.model.Enclosure;
import zoo.model.FoodStock;
import zoo.model.FoodType;
import zoo.model.Keeper;
import zoo.model.TicketType;
import zoo.model.VetRecord;
import zoo.storage.ByFoodComparator;

/** Аналитические отчёты. Каждый метод возвращает готовый к печати текст. */
public class ReportService {
    private final Zoo zoo;

    public ReportService(Zoo zoo) {
        this.zoo = zoo;
    }

    private static String line(char ch, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }

    /** Отчёт 1: затраты на корм (по животным, по видам корма, итого). */
    public String foodCostReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("ОТЧЁТ «ЗАТРАТЫ НА КОРМ» (за сутки)\n");
        sb.append(line('=', 78)).append('\n');
        sb.append(String.format("%-4s %-12s %-14s %-18s %8s %10s%n", "№", "Кличка", "Класс", "Корм", "кг/сут", "руб/сут"));
        sb.append(line('-', 78)).append('\n');
        Animal[] sorted = zoo.getAnimals().sorted(new ByFoodComparator(), true);
        double total = 0;
        double[] byType = new double[FoodType.values().length];
        double[] kgByType = new double[FoodType.values().length];
        for (int i = 0; i < sorted.length; i++) {
            Animal a = sorted[i];
            sb.append(String.format("%-4d %-12s %-14s %-18s %8.2f %10.2f%n", a.getId(), cut(a.getName(), 12),
                    a.getAnimalClass(), a.getFood().getTitle(), a.getDailyFoodKg(), a.getDailyFoodCost()));
            total += a.getDailyFoodCost();
            byType[a.getFood().ordinal()] += a.getDailyFoodCost();
            kgByType[a.getFood().ordinal()] += a.getDailyFoodKg();
        }
        sb.append(line('-', 78)).append('\n');
        sb.append("По видам корма:\n");
        FoodStock stock = zoo.getFoodStock();
        for (FoodType t : FoodType.values()) {
            int k = t.ordinal();
            double days = kgByType[k] > 0 ? stock.get(t) / kgByType[k] : 0;
            sb.append(String.format("  %-18s потребность %7.2f кг/сут, %9.2f руб., запас %7.1f кг (хватит на %.1f сут.)%n",
                    t.getTitle(), kgByType[k], byType[k], stock.get(t), days));
        }
        sb.append(String.format("ИТОГО в сутки: %.2f руб., в месяц (30 сут.): %.2f руб.%n", total, total * 30));
        return sb.toString();
    }

    /** Отчёт 2: заполненность вольеров и состав по классам животных. */
    public String enclosureReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("ОТЧЁТ «ЗАПОЛНЕННОСТЬ ВОЛЬЕРОВ»\n");
        sb.append(line('=', 78)).append('\n');
        sb.append(String.format("%-3s %-22s %-12s %-8s %-9s %s%n", "№", "Название", "Климат", "Занято", "Заполн.", "Смотритель"));
        sb.append(line('-', 78)).append('\n');
        for (int i = 0; i < zoo.getEnclosures().size(); i++) {
            Enclosure e = zoo.getEnclosures().get(i);
            String keeperName = "не назначен";
            for (int k = 0; k < zoo.getKeepers().size(); k++) {
                if (zoo.getKeepers().get(k).isAssigned(e.getId())) {
                    keeperName = zoo.getKeepers().get(k).getName();
                }
            }
            sb.append(String.format("%-3d %-22s %-12s %-8s %6.0f%%   %s%n", e.getId(), cut(e.getName(), 22),
                    e.getClimate().getTitle(), e.getCount() + "/" + e.getCapacity(),
                    100.0 * e.getCount() / e.getCapacity(), keeperName));
        }
        sb.append(line('-', 78)).append('\n');
        sb.append("Состав по классам животных:\n");
        String[] names = {"Млекопитающее", "Птица", "Рептилия", "Рыба"};
        for (int c = 0; c < names.length; c++) {
            int n = 0;
            double weight = 0;
            for (int i = 0; i < zoo.getAnimals().size(); i++) {
                Animal a = zoo.getAnimals().get(i);
                if (a.getAnimalClass().equals(names[c])) {
                    n++;
                    weight += a.getWeightKg();
                }
            }
            sb.append(String.format("  %-14s %3d шт., общая масса %8.1f кг%n", names[c], n, weight));
        }
        int unplaced = 0;
        for (int i = 0; i < zoo.getAnimals().size(); i++) {
            if (zoo.getAnimals().get(i).getEnclosureId() == 0) {
                unplaced++;
            }
        }
        sb.append("Не размещено в вольерах: ").append(unplaced).append('\n');
        return sb.toString();
    }

    /** Отчёт 3: больные животные и ветеринарные затраты. */
    public String sickReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("ОТЧЁТ «БОЛЬНЫЕ ЖИВОТНЫЕ И ВЕТЕРИНАРНЫЕ ЗАТРАТЫ»\n");
        sb.append(line('=', 78)).append('\n');
        int sick = 0;
        for (int i = 0; i < zoo.getAnimals().size(); i++) {
            Animal a = zoo.getAnimals().get(i);
            if (a.getStatus().needsVet()) {
                sick++;
                String diagnosis = "осмотров не было";
                for (int r = 0; r < zoo.getVetRecords().size(); r++) {
                    VetRecord rec = zoo.getVetRecords().get(r);
                    if (rec.getAnimalId() == a.getId()) {
                        diagnosis = rec.getDate() + ": " + rec.getDiagnosis();
                    }
                }
                sb.append(String.format("  #%-3d %-12s %-14s %-15s %s%n", a.getId(), cut(a.getName(), 12),
                        a.getSpecies(), a.getStatus().getTitle(), diagnosis));
            }
        }
        if (sick == 0) {
            sb.append("  Больных животных нет\n");
        }
        double cost = 0;
        for (int r = 0; r < zoo.getVetRecords().size(); r++) {
            cost += zoo.getVetRecords().get(r).getCost();
        }
        sb.append(line('-', 78)).append('\n');
        sb.append(String.format("Больных / выздоравливающих: %d из %d; осмотров: %d; затраты на лечение: %.2f руб.%n",
                sick, zoo.getAnimals().size(), zoo.getVetRecords().size(), cost));
        return sb.toString();
    }

    /** Отчёт 4: смотрители и билеты. */
    public String staffAndTicketsReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("ОТЧЁТ «СМОТРИТЕЛИ И ПРОДАЖА БИЛЕТОВ»\n");
        sb.append(line('=', 78)).append('\n');
        for (int i = 0; i < zoo.getKeepers().size(); i++) {
            Keeper k = zoo.getKeepers().get(i);
            int animalsCount = 0;
            StringBuilder ids = new StringBuilder();
            int[] encl = k.getEnclosureIds();
            for (int j = 0; j < encl.length; j++) {
                animalsCount += zoo.getEnclosures().findById(encl[j]).getCount();
                ids.append(j > 0 ? ", " : "").append(encl[j]);
            }
            sb.append(String.format("  %-22s вольеры: %-10s животных под присмотром: %d%n", k.getName(), ids, animalsCount));
        }
        sb.append(line('-', 78)).append('\n');
        int[] byType = new int[3];
        for (int i = 0; i < zoo.getVisitors().size(); i++) {
            byType[zoo.getVisitors().get(i).getTicket().ordinal()]++;
        }
        TicketType[] types = TicketType.values();
        for (int t = 0; t < types.length; t++) {
            sb.append(String.format("  %-12s %3d шт. x %4d руб. = %7d руб.%n", types[t].getTitle(), byType[t],
                    types[t].getPrice(), byType[t] * types[t].getPrice()));
        }
        sb.append(String.format("Выручка от билетов: %d руб.%n", zoo.ticketRevenue()));
        return sb.toString();
    }

    private static String cut(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 1) + "…";
    }
}
