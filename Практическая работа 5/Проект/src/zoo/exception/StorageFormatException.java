package zoo.exception;

/**
 * Непроверяемое исключение: повреждённая строка в файле данных.
 */
public class StorageFormatException extends RuntimeException {
    public StorageFormatException(String message) {
        super(message);
    }
}
