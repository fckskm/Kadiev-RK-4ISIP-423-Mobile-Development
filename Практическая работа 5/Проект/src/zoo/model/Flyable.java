package zoo.model;

/** Умеет летать. */
public interface Flyable {
    /** Максимальная высота полёта, м. */
    int getMaxAltitudeM();

    String fly();
}
