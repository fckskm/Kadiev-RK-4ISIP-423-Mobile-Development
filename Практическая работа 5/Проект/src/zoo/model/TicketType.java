package zoo.model;

/** Тип билета и его цена. */
public enum TicketType {
    CHILD("Детский", 150),
    ADULT("Взрослый", 400),
    SENIOR("Пенсионный", 250);

    private final String title;
    private final int price;

    TicketType(String title, int price) {
        this.title = title;
        this.price = price;
    }

    public String getTitle() {
        return title;
    }

    public int getPrice() {
        return price;
    }

    /** Подбор билета по возрасту посетителя. */
    public static TicketType forAge(int age) {
        if (age < 14) {
            return CHILD;
        }
        if (age >= 60) {
            return SENIOR;
        }
        return ADULT;
    }
}
