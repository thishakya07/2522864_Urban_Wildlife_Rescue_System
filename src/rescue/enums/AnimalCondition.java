package rescue.enums;

import java.util.Locale;
import rescue.exceptions.InvalidReportException;


public enum AnimalCondition {
    INJURED(30), TRAPPED(25), ABANDONED(15), DISPLACED(10);

    private final int weight;
    AnimalCondition(int weight) { this.weight = weight; }
    public int getWeight() { return weight; }

    public static AnimalCondition fromString(String text) throws InvalidReportException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidReportException("Condition is required (injured, trapped, displaced, abandoned).");
        }
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidReportException("Invalid condition '" + text.trim()
                    + "'. Valid: injured, trapped, displaced, abandoned.");
        }
    }
}
