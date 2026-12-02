package rescue.enums;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import rescue.exceptions.InvalidStatusException;


public enum IncidentStatus {
    REPORTED, PENDING_ASSIGNMENT, ASSIGNED, IN_PROGRESS, COMPLETED;

    public Set<IncidentStatus> nextStatuses() {
        switch (this) {
            case REPORTED:
                return EnumSet.of(PENDING_ASSIGNMENT, ASSIGNED);
            case PENDING_ASSIGNMENT:
                return EnumSet.of(ASSIGNED);
            case ASSIGNED:
                return EnumSet.of(IN_PROGRESS, COMPLETED);
            case IN_PROGRESS:
                return EnumSet.of(COMPLETED);
            default:
                return EnumSet.noneOf(IncidentStatus.class);
        }
    }

    public boolean canMoveTo(IncidentStatus next) {
        return nextStatuses().contains(next);
    }
    //True while the incident still needs a team.
    public boolean isPending() {
        return this == REPORTED || this == PENDING_ASSIGNMENT;
    }

    public boolean isActive() {
        return this == ASSIGNED || this == IN_PROGRESS;
    }

    public static IncidentStatus fromString(String text) throws InvalidStatusException {
        if (text == null || text.trim().isEmpty()) throw new InvalidStatusException("Status is required.");
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT).replace(' ', '_').replace('-', '_'));
        } catch (IllegalArgumentException e) {
            throw new InvalidStatusException("Unknown incident status '" + text.trim() + "'.");
        }
    }
}
