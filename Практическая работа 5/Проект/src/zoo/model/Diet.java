package zoo.model;

import zoo.exception.ValidationException;

/** Тип питания животного. */
public enum Diet {
    HERBIVORE("Травоядное"),
    CARNIVORE("Хищник"),
    OMNIVORE("Всеядное");

    private final String title;

    Diet(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    /** Хищники и травоядные не делят вольер; остальные сочетания допустимы. */
    public boolean canShareEnclosureWith(Diet other) {
        boolean conflict = (this == CARNIVORE && other == HERBIVORE)
                || (this == HERBIVORE && other == CARNIVORE);
        return !conflict;
    }

    public static Diet parse(String text) {
        for (Diet d : values()) {
            if (d.name().equalsIgnoreCase(text.trim())) {
                return d;
            }
        }
        throw new ValidationException("Неизвестный тип питания: " + text);
    }
}
