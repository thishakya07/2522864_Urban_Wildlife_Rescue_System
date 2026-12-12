package rescue.enums;

import rescue.exceptions.InvalidAnimalTypeException;
import java.util.Locale;

public enum AnimalCategory {
    BIRD, REPTILE, MAMMAL, OTHER;

    public static AnimalCategory fromString(String text) throws InvalidAnimalTypeException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidAnimalTypeException("Animal type is required. Select an animal type (bird, reptile, mammal or other).");
        }
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidAnimalTypeException("Invalid animal type. Please select a valid animal type: bird, reptile, mammal, other.");
        }
    }
}
