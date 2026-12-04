package rescue.exceptions;

public class IncidentNotFoundException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public IncidentNotFoundException(String message) { super(message); }
    public IncidentNotFoundException(String message, Throwable cause) { super(message, cause); }
}
