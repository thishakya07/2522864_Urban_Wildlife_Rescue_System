package rescue.model;

import rescue.enums.AnimalCategory;
public class Mammal extends Animal {
    public Mammal(int count) { super(AnimalCategory.MAMMAL, count); }
    @Override public int getBaseUrgency() { return 6; }
    @Override public String getRequiredSkill() { return "mammal-handling"; }
}
