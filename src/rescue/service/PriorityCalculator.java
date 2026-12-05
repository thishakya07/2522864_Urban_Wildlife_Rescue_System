package rescue.service;

import rescue.exceptions.InvalidPriorityException;
import rescue.enums.EnvironmentRisk;
import rescue.enums.PriorityLevel;
import rescue.model.RescueIncident;


public class PriorityCalculator {
    public static final int DANGER_POINTS = 35;
    public static final int MAX_ANIMALS_COUNTED = 10;
    public static final int POINTS_PER_ANIMAL = 2;

    public int calculateScore(RescueIncident incident) {
        int score = incident.getCondition().getWeight();
        if (incident.isImmediateDanger()) score += DANGER_POINTS;
        score += Math.min(incident.getAnimal().getCount(), MAX_ANIMALS_COUNTED) * POINTS_PER_ANIMAL;
        score += EnvironmentRisk.fromLocation(incident.getLocation()).getPoints();
        score += incident.getAnimal().getBaseUrgency();
        return score;
    }

    /** Calculates and stores the score and category on the incident. */
    public void assess(RescueIncident incident) throws InvalidPriorityException {
        int score = calculateScore(incident);
        incident.setPriority(score, PriorityLevel.fromScore(score));
    }
}

