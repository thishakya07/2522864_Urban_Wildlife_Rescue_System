package rescue.enums;

import rescue.exceptions.InvalidTeamException;

import java.util.Locale;

public enum TeamStatus {
    AVAILABLE,
    ASSIGNED,
    UNAVAILABLE;

    public static TeamStatus fromString(String text) throws InvalidTeamException {
        if (text == null || text.trim().isEmpty()) throw new InvalidTeamException("Team status is required.");
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidTeamException("Invalid team status '" + text.trim() + "'. Valid: available, assigned, unavailable.");
        }
    }
}
