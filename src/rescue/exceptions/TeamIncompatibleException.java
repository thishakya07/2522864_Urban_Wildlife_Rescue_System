package rescue.exceptions;

public class TeamIncompatibleException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public TeamIncompatibleException(String message) { super(message); }
    public TeamIncompatibleException(String message, Throwable cause) { super(message, cause); }
}

