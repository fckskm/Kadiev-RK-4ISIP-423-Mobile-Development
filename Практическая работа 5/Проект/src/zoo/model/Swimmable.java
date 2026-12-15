package zoo.model;

/** Умеет плавать. */
public interface Swimmable {
    /** Максимальная глубина погружения, м. */
    int getMaxDepthM();

    String swim();
}
