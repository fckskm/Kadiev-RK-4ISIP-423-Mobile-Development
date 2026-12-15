package zoo.storage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import zoo.exception.IncompatibleAnimalsException;
import zoo.exception.StorageFormatException;
import zoo.exception.ValidationException;
import zoo.model.Animal;
import zoo.model.Climate;
import zoo.model.Diet;
import zoo.model.Enclosure;
import zoo.model.FoodType;
import zoo.model.HealthStatus;
import zoo.model.Keeper;
import zoo.model.TicketType;
import zoo.model.VetRecord;
import zoo.model.Visitor;
import zoo.service.AnimalFactory;
import zoo.service.Zoo;

/**
 * Сохранение и загрузка данных зоопарка в текстовый файл (CSV с разделителем «;»).
 * Каждая строка начинается с кода записи: ENCLOSURE, KEEPER, ANIMAL, PLAN, VET, VISITOR, FOOD.
 */
public final class FileStorage {
    private FileStorage() {
    }

    /** Итог загрузки: сколько строк принято и сколько пропущено как повреждённые. */
    public static class LoadResult {
        public int loaded;
        public int skipped;
        public String[] problems = new String[0];

        void addProblem(String text) {
            String[] copy = new String[problems.length + 1];
            System.arraycopy(problems, 0, copy, 0, problems.length);
            copy[problems.length] = text;
            problems = copy;
        }
    }

    private static String clean(String s) {
        return s.replace(';', ',').replace('\n', ' ');
    }

    public static void save(Zoo zoo, String path) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(path), "UTF-8"))) {
            for (int i = 0; i < zoo.getEnclosures().size(); i++) {
                Enclosure e = zoo.getEnclosures().get(i);
                out.println("ENCLOSURE;" + e.getId() + ";" + clean(e.getName()) + ";" + e.getClimate().name() + ";" + e.getCapacity());
            }
            for (int i = 0; i < zoo.getKeepers().size(); i++) {
                Keeper k = zoo.getKeepers().get(i);
                StringBuilder ids = new StringBuilder();
                int[] encl = k.getEnclosureIds();
                for (int j = 0; j < encl.length; j++) {
                    ids.append(j > 0 ? "|" : "").append(encl[j]);
                }
                out.println("KEEPER;" + k.getId() + ";" + clean(k.getName()) + ";" + ids);
            }
            for (int i = 0; i < zoo.getAnimals().size(); i++) {
                Animal a = zoo.getAnimals().get(i);
                out.println("ANIMAL;" + a.getKind() + ";" + a.getId() + ";" + clean(a.getName()) + ";" + clean(a.getSpecies())
                        + ";" + a.getAge() + ";" + a.getWeightKg() + ";" + a.getDiet().name() + ";" + a.getClimate().name()
                        + ";" + a.getFood().name() + ";" + a.getStatus().name() + ";" + a.getEnclosureId() + ";" + clean(a.getExtra()));
            }
            for (int i = 0; i < zoo.getPlans().size(); i++) {
                out.println("PLAN;" + zoo.getPlans().get(i).getAnimalId() + ";" + zoo.getPlans().get(i).hoursToString());
            }
            for (int i = 0; i < zoo.getVetRecords().size(); i++) {
                VetRecord r = zoo.getVetRecords().get(i);
                out.println("VET;" + r.getId() + ";" + r.getAnimalId() + ";" + r.getDate() + ";" + clean(r.getDiagnosis())
                        + ";" + clean(r.getTreatment()) + ";" + r.getCost() + ";" + r.getResultStatus().name());
            }
            for (int i = 0; i < zoo.getVisitors().size(); i++) {
                Visitor v = zoo.getVisitors().get(i);
                out.println("VISITOR;" + v.getId() + ";" + clean(v.getName()) + ";" + v.getAge());
            }
            for (FoodType t : FoodType.values()) {
                out.println("FOOD;" + t.name() + ";" + zoo.getFoodStock().get(t));
            }
            if (out.checkError()) {
                throw new IOException("Ошибка записи в файл " + path);
            }
        }
        zoo.getLogger().log("Данные сохранены в файл " + path);
    }

    public static LoadResult load(Zoo zoo, String path) throws IOException {
        File file = new File(path);
        if (!file.exists()) {
            throw new IOException("Файл не найден: " + path);
        }
        LoadResult result = new LoadResult();
        zoo.clearAll();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            int number = 0;
            while ((line = in.readLine()) != null) {
                number++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    parseLine(zoo, line);
                    result.loaded++;
                } catch (NumberFormatException e) {
                    result.skipped++;
                    result.addProblem("строка " + number + ": неверное число или дата (" + e.getMessage() + ")");
                } catch (ArrayIndexOutOfBoundsException e) {
                    result.skipped++;
                    result.addProblem("строка " + number + ": недостаточно полей в записи");
                } catch (java.time.format.DateTimeParseException e) {
                    result.skipped++;
                    result.addProblem("строка " + number + ": неверная дата");
                } catch (StorageFormatException | ValidationException | IncompatibleAnimalsException e) {
                    result.skipped++;
                    result.addProblem("строка " + number + ": " + e.getMessage());
                }
            }
        }
        zoo.getLogger().log("Загружено из " + path + ": принято " + result.loaded + ", пропущено " + result.skipped);
        return result;
    }

    private static void parseLine(Zoo zoo, String line) throws IncompatibleAnimalsException {
        String[] f = line.split(";", -1);
        switch (f[0]) {
            case "ENCLOSURE":
                zoo.addEnclosure(new Enclosure(Integer.parseInt(f[1]), f[2], Climate.parse(f[3]), Integer.parseInt(f[4])));
                break;
            case "KEEPER": {
                Keeper k = new Keeper(Integer.parseInt(f[1]), f[2]);
                zoo.getKeepers().add(k);
                if (!f[3].isEmpty()) {
                    String[] ids = f[3].split("\\|");
                    for (int i = 0; i < ids.length; i++) {
                        zoo.requireEnclosure(Integer.parseInt(ids[i]));
                        k.assign(Integer.parseInt(ids[i]));
                    }
                }
                break;
            }
            case "ANIMAL": {
                Animal a = AnimalFactory.create(f[1], Integer.parseInt(f[2]), f[3], f[4], Integer.parseInt(f[5]),
                        Double.parseDouble(f[6]), Diet.parse(f[7]), Climate.parse(f[8]), FoodType.parse(f[9]), f[12]);
                a.setStatus(HealthStatus.parse(f[10]));
                zoo.registerAnimal(a);
                int enclosureId = Integer.parseInt(f[11]);
                if (enclosureId != 0) {
                    try {
                        zoo.placeAnimal(a.getId(), enclosureId);
                    } catch (IncompatibleAnimalsException | ValidationException e) {
                        zoo.getAnimals().removeById(a.getId());
                        throw e;
                    }
                }
                break;
            }
            case "PLAN": {
                String[] parts = f[2].split("\\|");
                int[] hours = new int[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    hours[i] = Integer.parseInt(parts[i]);
                }
                zoo.setFeedingPlan(Integer.parseInt(f[1]), hours);
                break;
            }
            case "VET":
                zoo.getVetRecords().add(new VetRecord(Integer.parseInt(f[1]), Integer.parseInt(f[2]), LocalDate.parse(f[3]),
                        f[4], f[5], Double.parseDouble(f[6]), HealthStatus.parse(f[7])));
                break;
            case "VISITOR":
                zoo.getVisitors().add(new Visitor(Integer.parseInt(f[1]), f[2], Integer.parseInt(f[3]),
                        TicketType.forAge(Integer.parseInt(f[3]))));
                break;
            case "FOOD":
                zoo.getFoodStock().set(FoodType.parse(f[1]), Double.parseDouble(f[2]));
                break;
            default:
                throw new StorageFormatException("неизвестный код записи «" + f[0] + "»");
        }
    }
}
