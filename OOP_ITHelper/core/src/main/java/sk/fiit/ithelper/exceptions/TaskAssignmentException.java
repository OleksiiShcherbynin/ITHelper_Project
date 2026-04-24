package sk.fiit.ithelper.exceptions;

public class TaskAssignmentException extends RuntimeException {
    public TaskAssignmentException(String message) {
        super(message);
    }

    public TaskAssignmentException(String message, Throwable cause) {
        super(message, cause);
    }
}
