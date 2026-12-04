package rescue.exceptions;

public class MissingLocationException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public MissingLocationException(String message) { super(message); }
    public MissingLocationException(String message, Throwable cause) { super(message, cause); }
}

