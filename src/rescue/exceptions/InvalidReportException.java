package rescue.exceptions;

public class InvalidReportException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public InvalidReportException(String message) { super(message); }
    public InvalidReportException(String message, Throwable cause) { super(message, cause); }
}