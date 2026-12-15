package zoo.exception;

/**
 * Проверяемое исключение: животное нельзя поместить в вольер
 * (хищник и травоядное рядом, неподходящий климат).
 */
public class IncompatibleAnimalsException extends Exception {
    public IncompatibleAnimalsException(String message) {
        super(message);
    }
}
