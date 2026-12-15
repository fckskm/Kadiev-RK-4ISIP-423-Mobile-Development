package zoo.model;

import java.time.LocalDate;
import zoo.exception.ValidationException;

/** Запись ветеринарного осмотра. */
public class VetRecord {
    private int id;
    private int animalId;
    private LocalDate date;
    private String diagnosis;
    private String treatment;
    private double cost;
    private HealthStatus resultStatus;

    public VetRecord(int id, int animalId, LocalDate date, String diagnosis, String treatment,
                     double cost, HealthStatus resultStatus) {
        if (id <= 0 || animalId <= 0) {
            throw new ValidationException("Некорректный номер записи или животного");
        }
        if (date == null) {
            throw new ValidationException("Не указана дата осмотра");
        }
        if (diagnosis == null || diagnosis.trim().isEmpty()) {
            throw new ValidationException("Диагноз не может быть пустым");
        }
        if (cost < 0) {
            throw new ValidationException("Стоимость лечения не может быть отрицательной");
        }
        if (resultStatus == null) {
            throw new ValidationException("Не указан результат осмотра");
        }
        this.id = id;
        this.animalId = animalId;
        this.date = date;
        this.diagnosis = diagnosis.trim();
        this.treatment = treatment == null ? "" : treatment.trim();
        this.cost = cost;
        this.resultStatus = resultStatus;
    }

    public int getId() {
        return id;
    }

    public int getAnimalId() {
        return animalId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getTreatment() {
        return treatment;
    }

    public double getCost() {
        return cost;
    }

    public HealthStatus getResultStatus() {
        return resultStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((VetRecord) o).id;
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public String toString() {
        return String.format("%s, животное №%d: %s (%s), %.0f руб., итог: %s",
                date, animalId, diagnosis, treatment, cost, resultStatus.getTitle());
    }
}
