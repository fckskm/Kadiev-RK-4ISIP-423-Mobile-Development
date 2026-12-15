package zoo.model;

import zoo.exception.ValidationException;

/** Климатическая зона вида и вольера. */
public enum Climate {
    TEMPERATE("Умеренный", 15),
    TROPICAL("Тропический", 28),
    ARCTIC("Арктический", -5),
    DESERT("Пустынный", 35),
    AQUATIC("Водный", 20);

    private final String title;
    private final int averageTemperature;

    Climate(String title, int averageTemperature) {
        this.title = title;
        this.averageTemperature = averageTemperature;
    }

    public String getTitle() {
        return title;
    }

    public int getAverageTemperature() {
        return averageTemperature;
    }

    /** Климат вольера должен совпадать с климатом, нужным виду. */
    public boolean fits(Climate enclosureClimate) {
        return this == enclosureClimate;
    }

    public static Climate parse(String text) {
        for (Climate c : values()) {
            if (c.name().equalsIgnoreCase(text.trim())) {
                return c;
            }
        }
        throw new ValidationException("Неизвестный климат: " + text);
    }
}
