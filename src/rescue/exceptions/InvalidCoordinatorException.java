package rescue.exceptions;

public class InvalidCoordinatorException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public InvalidCoordinatorException(String message) { super(message); }
    public InvalidCoordinatorException(String message, Throwable cause) { super(message, cause); }
}
