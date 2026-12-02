package rescue.enums;

import java.util.Locale;
import rescue.exceptions.InvalidPriorityException;


/** Priority categories, declared from most to least urgent. */
public enum PriorityLevel {
    CRITICAL(70), HIGH(50), MEDIUM(30), LOW(0);

    /** Highest score the calculator can produce. */
    public static final int MAX_SCORE = 110;
    private final int minScore;

    PriorityLevel(int minScore) { this.minScore = minScore; }
    public int getMinScore() { return minScore; }

    /** Maps a numeric score to its category. */
    public static PriorityLevel fromScore(int score) throws InvalidPriorityException {
        if (score < 0 || score > MAX_SCORE) {
            throw new InvalidPriorityException("Priority score " + score + " is outside the valid range 0-" + MAX_SCORE + ".");
        }
        for (PriorityLevel p : values()) {
            if (score >= p.minScore) return p;
        }
        return LOW;
    }

    public static PriorityLevel fromString(String text) throws InvalidPriorityException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidPriorityException("Priority category is required.");
        }
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidPriorityException("Invalid priority '" + text.trim() + "'. Valid: critical, high, medium, low.");
        }
    }
}
