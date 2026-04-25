package sk.fiit.ithelper.exceptions;

/**
 * The type Game load exception.
 */
public class GameLoadException extends RuntimeException {
    /**
     * Instantiates a new Game load exception.
     *
     * @param message the message
     * @param cause   the cause
     */
    public GameLoadException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Instantiates a new Game load exception.
     *
     * @param message the message
     */
    public GameLoadException(String message) {
        super(message);
    }
}
