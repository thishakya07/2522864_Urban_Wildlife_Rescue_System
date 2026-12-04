package rescue.exceptions;

public class TeamNotFoundException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public TeamNotFoundException(String message) { super(message); }
    public TeamNotFoundException(String message, Throwable cause) { super(message, cause); }
}
