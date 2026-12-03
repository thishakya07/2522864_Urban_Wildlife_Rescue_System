package rescue.model;

import rescue.enums.AnimalCategory;

public class Bird extends Animal {
    public Bird(int count) { super(AnimalCategory.BIRD, count); }
    @Override public int getBaseUrgency() { return 8; }
    @Override public String getRequiredSkill() { return "bird-handling"; }
}