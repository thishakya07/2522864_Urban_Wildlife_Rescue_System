package rescue.exceptions;

public class WildlifeRescueException extends Exception {
    private static final long serialVersionUID = 1L;
    public WildlifeRescueException(String message) { super(message); }
    public WildlifeRescueException(String message, Throwable cause) { super(message, cause); }
}
