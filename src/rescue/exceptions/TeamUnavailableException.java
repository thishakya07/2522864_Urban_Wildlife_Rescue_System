package rescue.exceptions;

public class TeamUnavailableException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public TeamUnavailableException(String message) { super(message); }
    public TeamUnavailableException(String message, Throwable cause) { super(message, cause); }
}
