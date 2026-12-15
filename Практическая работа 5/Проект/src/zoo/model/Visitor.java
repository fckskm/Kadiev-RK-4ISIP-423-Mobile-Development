package zoo.model;

import zoo.exception.ValidationException;

/** Посетитель зоопарка с купленным билетом. */
public class Visitor {
    private int id;
    private String name;
    private int age;
    private TicketType ticket;

    public Visitor(int id, String name, int age, TicketType ticket) {
        if (id <= 0) {
            throw new ValidationException("Номер посетителя должен быть положительным");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Имя посетителя не может быть пустым");
        }
        if (age < 0 || age > 120) {
            throw new ValidationException("Возраст посетителя должен быть от 0 до 120 лет");
        }
        if (ticket == null) {
            throw new ValidationException("Не указан тип билета");
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
        this.ticket = ticket;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public TicketType getTicket() {
        return ticket;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((Visitor) o).id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("Билет №%d: %s, %d л., %s, %d руб.", id, name, age, ticket.getTitle(), ticket.getPrice());
    }
}
