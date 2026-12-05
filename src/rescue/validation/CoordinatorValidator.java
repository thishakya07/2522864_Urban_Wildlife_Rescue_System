package rescue.validation;

import java.util.Locale;
import java.util.regex.Pattern;
import rescue.exceptions.InvalidCoordinatorException;
import rescue.exceptions.WildlifeRescueException;
import rescue.model.RescueCoordinator;

public final class CoordinatorValidator {
    private static final Pattern ID = Pattern.compile("^RC\\d{3}$");

    private CoordinatorValidator() { }

    public static String validateId(String id) throws InvalidCoordinatorException {
        if (id == null || id.trim().isEmpty()) throw new InvalidCoordinatorException("Coordinator ID is required.");
        String t = id.trim().toUpperCase(Locale.ROOT);
        if (!ID.matcher(t).matches()) {
            throw new InvalidCoordinatorException("Invalid coordinator ID '" + id.trim() + "'. Use the format RCXXX, e.g. RC001.");
        }
        return t;
    }

    public static void validate(RescueCoordinator c) throws WildlifeRescueException {
        validateId(c.getId());
        IncidentValidator.validateName(c.getName());
        IncidentValidator.validateEmail(c.getEmail());
        IncidentValidator.validatePhone(c.getPhone());
    }
}
