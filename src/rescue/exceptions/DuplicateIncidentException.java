package rescue.exceptions;

public class DuplicateIncidentException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public DuplicateIncidentException(String message) { super(message); }
    public DuplicateIncidentException(String message, Throwable cause) { super(message, cause); }
}