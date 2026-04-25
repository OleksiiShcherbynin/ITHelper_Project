package sk.fiit.ithelper.exceptions;

/**
 * The type Task assignment exception.
 */
public class TaskAssignmentException extends RuntimeException {
    /**
     * Instantiates a new Task assignment exception.
     *
     * @param message the message
     */
    public TaskAssignmentException(String message) {
        super(message);
    }

    /**
     * Instantiates a new Task assignment exception.
     *
     * @param message the message
     * @param cause   the cause
     */
    public TaskAssignmentException(String message, Throwable cause) {
        super(message, cause);
    }
}
