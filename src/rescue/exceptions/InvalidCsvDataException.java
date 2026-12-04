package rescue.exceptions;

public class InvalidCsvDataException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public InvalidCsvDataException(String message) { super(message); }
    public InvalidCsvDataException(String message, Throwable cause) { super(message, cause); }
}
