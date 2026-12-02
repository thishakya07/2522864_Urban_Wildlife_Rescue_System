package rescue.exceptions;

public class InvalidPriorityException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public InvalidPriorityException(String message) { super(message); }
    public InvalidPriorityException(String message, Throwable cause) { super(message, cause); }
}
