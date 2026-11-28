package rescue.model;

import rescue.enums.AnimalCategory;
import rescue.enums.AnimalCondition;

import java.util.ArrayList;
import java.util.List;

public class Bird extends Animal {

    private final boolean canFly;

    public Bird(AnimalCondition condition, boolean canFly) {
        super(condition);
        this.canFly = canFly;
    }

    public Bird(AnimalCondition condition) {
        this(condition, true);
    }

    public boolean canFly() {
        return canFly;
    }

    @Override
    public AnimalCategory getCategory() {
        return AnimalCategory.BIRD;
    }

    @Override
    public int getRiskFactor() {
        return 1;
    }

    @Override
    public List<String> getRequiredSkills() {
        List<String> skills = new ArrayList<>();
        skills.add("Bird handling");
        return skills;
    }
}
