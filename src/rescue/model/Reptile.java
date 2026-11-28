package rescue.model;

import rescue.enums.AnimalCategory;
import rescue.enums.AnimalCondition;

import java.util.ArrayList;
import java.util.List;

public class Reptile extends Animal {

    private final boolean venomous;

    public Reptile(AnimalCondition condition, boolean venomous) {
        super(condition);
        this.venomous = venomous;
    }

    public Reptile(AnimalCondition condition) {
        this(condition, false);
    }

    public boolean isVenomous() {
        return venomous;
    }

    @Override
    public AnimalCategory getCategory() {
        return AnimalCategory.REPTILE;
    }

    @Override
    public int getRiskFactor() {
        return venomous ? 5 : 3;
    }

    @Override
    public List<String> getRequiredSkills() {
        List<String> skills = new ArrayList<>();
        skills.add("Reptile handling");
        if (venomous) {
            skills.add("Venomous animal handling");
        }
        return skills;
    }
}
