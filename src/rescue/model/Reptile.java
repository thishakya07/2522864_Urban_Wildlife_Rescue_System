package rescue.model;

import rescue.enums.AnimalCategory;
public class Reptile extends Animal {
    public Reptile(int count) { super(AnimalCategory.REPTILE, count); }
    @Override public int getBaseUrgency() { return 4; }
    @Override public String getRequiredSkill() { return "reptile-handling"; }
}
