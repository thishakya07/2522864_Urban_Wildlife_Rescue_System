package rescue.enums;

import rescue.exceptions.InvalidAnimalTypeException;
import java.util.Locale;

public enum AnimalCategory {
    BIRD,
    REPTILE,
    MAMMAL,
    AMPHIBIAN;

    public static AnimalCategory fromString(String text) throws InvalidAnimalTypeException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidAnimalTypeException("Animal type is required (bird, reptile, mammal or amphibian).");
        }
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidAnimalTypeException("Invalid animal type '" + text.trim()
                    + "'. Valid types: bird, reptile, mammal, amphibian.");
        }
    }
}
