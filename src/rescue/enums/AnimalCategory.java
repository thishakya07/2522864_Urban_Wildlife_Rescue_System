package rescue.enums;

import rescue.exceptions.InvalidDataException;

public enum AnimalCategory {
    BIRD,
    REPTILE,
    MAMMAL;

    public static AnimalCategory fromString(String text) throws InvalidDataException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidDataException("Animal type is missing.");
        }
        try {
            return valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException("Invalid animal type: '" + text
                    + "'. Use BIRD, REPTILE or MAMMAL.");
        }
    }
}
