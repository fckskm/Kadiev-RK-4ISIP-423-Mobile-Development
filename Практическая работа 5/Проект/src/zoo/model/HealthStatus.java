package zoo.model;

import zoo.exception.ValidationException;

/** Состояние здоровья животного. */
public enum HealthStatus {
    HEALTHY("Здоров"),
    SICK("Болен"),
    RECOVERING("Выздоравливает");

    private final String title;

    HealthStatus(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public boolean needsVet() {
        return this != HEALTHY;
    }

    public static HealthStatus parse(String text) {
        for (HealthStatus s : values()) {
            if (s.name().equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        throw new ValidationException("Неизвестный статус здоровья: " + text);
    }
}
