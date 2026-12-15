package zoo.model;

import java.util.Arrays;
import zoo.exception.ValidationException;

/** Расписание кормления животного: часы суток, в которые его кормят. */
public class FeedingPlan {
    private int animalId;
    private int[] hours;

    public FeedingPlan(int animalId, int[] hours) {
        if (animalId <= 0) {
            throw new ValidationException("Не указано животное для расписания");
        }
        if (hours == null || hours.length == 0 || hours.length > 6) {
            throw new ValidationException("Кормлений в сутки должно быть от 1 до 6");
        }
        for (int h : hours) {
            if (h < 0 || h > 23) {
                throw new ValidationException("Час кормления должен быть от 0 до 23, получено: " + h);
            }
        }
        this.animalId = animalId;
        this.hours = Arrays.copyOf(hours, hours.length);
        Arrays.sort(this.hours);
    }

    public int getAnimalId() {
        return animalId;
    }

    public int[] getHours() {
        return Arrays.copyOf(hours, hours.length);
    }

    public boolean isFeedingHour(int hour) {
        for (int h : hours) {
            if (h == hour) {
                return true;
            }
        }
        return false;
    }

    /** Строка вида «8|14|19» для файла данных. */
    public String hoursToString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hours.length; i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(hours[i]);
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return animalId == ((FeedingPlan) o).animalId;
    }

    @Override
    public int hashCode() {
        return animalId;
    }

    @Override
    public String toString() {
        return "Животное №" + animalId + ": кормление в " + hoursToString().replace('|', ',') + " ч";
    }
}
