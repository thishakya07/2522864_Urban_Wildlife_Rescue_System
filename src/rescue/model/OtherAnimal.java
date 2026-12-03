package rescue.model;

import rescue.enums.AnimalCategory;

public class OtherAnimal extends Animal {
    public OtherAnimal(int count) { super(AnimalCategory.OTHER, count); }
    @Override public int getBaseUrgency() { return 5; }
    @Override public String getRequiredSkill() { return "other-animal-handling"; }
}