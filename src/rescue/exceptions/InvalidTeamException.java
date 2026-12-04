package rescue.exceptions;

public class InvalidTeamException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public InvalidTeamException(String message) { super(message); }
    public InvalidTeamException(String message, Throwable cause) { super(message, cause); }
}

