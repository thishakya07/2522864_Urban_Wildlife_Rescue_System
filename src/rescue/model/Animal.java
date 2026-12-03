package rescue.model;

import rescue.enums.AnimalCategory;
import rescue.exceptions.InvalidAnimalTypeException;
import rescue.exceptions.InvalidReportException;

public abstract class Animal {
    public static final int MAX_ANIMALS = 500;

    private final AnimalCategory type;
    private final int count;

    protected Animal(AnimalCategory type, int count) {
        this.type = type;
        this.count = count;
    }


    public static Animal of(String typeText, int count) throws InvalidAnimalTypeException, InvalidReportException {
        AnimalCategory type = AnimalCategory.fromString(typeText);
        if (count < 1 || count > MAX_ANIMALS) {
            throw new InvalidReportException("Number of animals must be between 1 and " + MAX_ANIMALS + " (got " + count + ").");
        }
        switch (type) {
            case BIRD:    return new Bird(count);
            case REPTILE: return new Reptile(count);
            case MAMMAL:  return new Mammal(count);
            default:      return new OtherAnimal(count);
        }
    }

    public AnimalCategory getType() { return type; }
    public int getCount() { return count; }

    public abstract int getBaseUrgency();

    public abstract String getRequiredSkill();

    @Override public String toString() { return count + " x " + type; }
}