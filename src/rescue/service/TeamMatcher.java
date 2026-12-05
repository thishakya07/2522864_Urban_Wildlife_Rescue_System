package rescue.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import rescue.exceptions.MissingEquipmentException;
import rescue.exceptions.TeamIncompatibleException;
import rescue.exceptions.TeamUnavailableException;
import rescue.model.Equipment;
import rescue.model.RescueIncident;
import rescue.model.RescueTeam;
import rescue.enums.TeamStatus;

public class TeamMatcher {

    public boolean isSuitable(RescueIncident incident, RescueTeam team) {
        return team.isAvailable()
                && team.canHandle(incident.getAnimal().getType())
                && team.hasSkills(incident.getRequiredSkills())
                && team.hasEquipment(incident.getRequiredEquipment());
    }

    public List<TeamMatch> findSuitableTeams(RescueIncident incident, Collection<RescueTeam> teams) {
        List<TeamMatch> matches = new ArrayList<>();
        for (RescueTeam team : teams) {
            if (isSuitable(incident, team)) matches.add(new TeamMatch(team, score(team)));
        }
        Collections.sort(matches);
        return matches;
    }

    private int score(RescueTeam team) {
        int freeSlots = team.getMaxSimultaneousIncidents() - team.getCurrentLoad();
        int specialisation = 5 - team.getAnimalCategories().size();
        return 50 + freeSlots * 10 + specialisation * 5;
    }

    public void ensureAssignable(RescueIncident incident, RescueTeam team)
            throws TeamUnavailableException, TeamIncompatibleException, MissingEquipmentException {
        if (team.getStatus() == TeamStatus.UNAVAILABLE) {
            throw new TeamUnavailableException("Team " + team.getId() + " is marked Unavailable.");
        }
        if (team.getCurrentLoad() >= team.getMaxSimultaneousIncidents()) {
            throw new TeamUnavailableException("Team " + team.getId() + " has reached its maximum workload ("
                    + team.getMaxSimultaneousIncidents() + ").");
        }
        if (!team.canHandle(incident.getAnimal().getType())) {
            throw new TeamIncompatibleException("Team " + team.getId() + " does not handle "
                    + incident.getAnimal().getType() + " incidents.");
        }
        if (!team.hasSkills(incident.getRequiredSkills())) {
            throw new TeamIncompatibleException("Team " + team.getId() + " lacks required skills " + incident.getRequiredSkills() + ".");
        }
        if (!team.hasEquipment(incident.getRequiredEquipment())) {
            List<Equipment> missing = new ArrayList<>(incident.getRequiredEquipment());
            missing.removeAll(team.getEquipment());
            throw new MissingEquipmentException("Team " + team.getId() + " lacks required equipment: " + missing + ".");
        }
    }
}