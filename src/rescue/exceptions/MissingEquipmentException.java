package rescue.exceptions;

public class MissingEquipmentException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public MissingEquipmentException(String message) { super(message); }
    public MissingEquipmentException(String message, Throwable cause) { super(message, cause); }
}
