package zoo.exception;

/**
 * Непроверяемое исключение: некорректные данные (пустое имя, отрицательный возраст,
 * переполненный вольер, несуществующий номер и т. п.).
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
