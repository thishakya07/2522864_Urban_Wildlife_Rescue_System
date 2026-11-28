package rescue.model;

import rescue.enums.AnimalCategory;
import rescue.enums.AnimalCondition;
import rescue.exceptions.InvalidDataException;

import java.util.List;
public abstract class Animal {
    private final AnimalCondition condition;

    protected Animal(AnimalCondition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Animal condition must not be null.");
        }
        this.condition = condition;
    }
    public AnimalCondition getCondition() {
        return condition;
    }

    public abstract AnimalCategory getCategory();

    public abstract int getRiskFactor();

    public abstract List<String> getRequiredSkills();

    public static Animal create(String type, AnimalCondition condition) throws InvalidDataException {
        AnimalCategory category = AnimalCategory.fromString(type);
        switch (category) {
            case BIRD:    return new Bird(condition);
            case REPTILE: return new Reptile(condition);
            case MAMMAL:  return new Mammal(condition);
            default:      throw new InvalidDataException("Unsupported animal type: " + type);
        }
    }

    @Override
    public String toString() {
        return getCategory() + " (" + condition + ")";
    }

}
