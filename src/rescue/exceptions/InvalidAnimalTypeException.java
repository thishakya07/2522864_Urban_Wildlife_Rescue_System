package rescue.exceptions;

public class InvalidAnimalTypeException extends WildlifeRescueException {
    private static final long serialVersionUID = 1L;
    public InvalidAnimalTypeException(String message) { super(message); }
    public InvalidAnimalTypeException(String message, Throwable cause) { super(message, cause); }
}

