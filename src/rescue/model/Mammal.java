package rescue.model;

import rescue.enums.AnimalCategory;
import rescue.enums.AnimalCondition;

import java.util.ArrayList;
import java.util.List;

public class Mammal extends Animal {

    private final String sizeCategory;   // SMALL, MEDIUM or LARGE

    public Mammal(AnimalCondition condition, String sizeCategory) {
        super(condition);
        this.sizeCategory = (sizeCategory == null) ? "MEDIUM" : sizeCategory.toUpperCase();
    }

    public Mammal(AnimalCondition condition) {
        this(condition, "MEDIUM");
    }

    public String getSizeCategory() {
        return sizeCategory;
    }

    @Override
    public AnimalCategory getCategory() {
        return AnimalCategory.MAMMAL;
    }

    @Override
    public int getRiskFactor() {
        return sizeCategory.equals("LARGE") ? 4 : 2;
    }

    @Override
    public List<String> getRequiredSkills() {
        List<String> skills = new ArrayList<>();
        skills.add("Mammal handling");
        if (sizeCategory.equals("LARGE")) {
            skills.add("Large animal handling");
        }
        return skills;
    }
}
