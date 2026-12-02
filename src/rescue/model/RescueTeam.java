package rescue.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import rescue.enums.Action;
import rescue.enums.AnimalCategory;
import rescue.enums.TeamStatus;
import rescue.exceptions.TeamUnavailableException;


public class RescueTeam extends Staff {
    private final List<String> members;
    private final Set<AnimalCategory> animalCategories;
    private final Set<String> skills;
    private final Set<Equipment> equipment;
    private final int maxSimultaneousIncidents;
    private TeamStatus status;
    private int currentLoad;

    public RescueTeam(String teamId, String name, List<String> members, Set<AnimalCategory> animalCategories,
                      Set<String> skills, Set<Equipment> equipment, TeamStatus status, int maxSimultaneousIncidents) {
        super(teamId == null ? "" : teamId.trim(), name == null ? "" : name.trim());
        this.members = new ArrayList<>(members);
        this.animalCategories = animalCategories.isEmpty() ? EnumSet.noneOf(AnimalCategory.class) : EnumSet.copyOf(animalCategories);
        this.skills = new TreeSet<>();
        for (String s : skills) this.skills.add(s.trim().toLowerCase(Locale.ROOT));
        this.equipment = new TreeSet<>(equipment);
        this.status = status;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        refreshStatus();
    }

    @Override public String getRole() { return "Rescue Team"; }
    @Override public Set<Action> allowedActions() {
        return EnumSet.of(Action.REPORT_INCIDENT, Action.VIEW_INCIDENT, Action.UPDATE_STATUS);
    }

    public List<String> getMembers() { return Collections.unmodifiableList(members); }
    public Set<AnimalCategory> getAnimalCategories() { return Collections.unmodifiableSet(animalCategories); }
    public Set<String> getSkills() { return Collections.unmodifiableSet(skills); }
    public Set<Equipment> getEquipment() { return Collections.unmodifiableSet(equipment); }
    public int getMaxSimultaneousIncidents() { return maxSimultaneousIncidents; }
    public synchronized TeamStatus getStatus() { return status; }
    public synchronized int getCurrentLoad() { return currentLoad; }

    public boolean canHandle(AnimalCategory type) { return animalCategories.contains(type); }
    public boolean hasSkills(Set<String> required) { return skills.containsAll(required); }
    public boolean hasEquipment(Set<Equipment> required) { return equipment.containsAll(required); }

    public synchronized boolean isAvailable() {
        return status == TeamStatus.AVAILABLE && currentLoad < maxSimultaneousIncidents;
    }

    public synchronized void assignIncident() throws TeamUnavailableException {
        if (status == TeamStatus.UNAVAILABLE) {
            throw new TeamUnavailableException("Team " + getId() + " is marked Unavailable.");
        }
        if (currentLoad >= maxSimultaneousIncidents) {
            throw new TeamUnavailableException("Team " + getId() + " has reached its maximum of "
                    + maxSimultaneousIncidents + " simultaneous incident(s).");
        }
        currentLoad++;
        refreshStatus();
    }

    public synchronized void releaseIncident() {
        if (currentLoad > 0) currentLoad--;
        refreshStatus();
    }

    public synchronized void setCurrentLoad(int load) {
        this.currentLoad = Math.max(0, load);
        refreshStatus();
    }

    public synchronized void setStatus(TeamStatus newStatus) {
        this.status = newStatus;
        refreshStatus();
    }

    public final synchronized void refreshStatus() {
        if (status != TeamStatus.UNAVAILABLE) {
            status = currentLoad >= maxSimultaneousIncidents ? TeamStatus.ASSIGNED : TeamStatus.AVAILABLE;
        }
    }

    @Override public String toString() {
        return String.format("%s %-22s [%s, load %d/%d] skills=%s equipment=%s", getId(), getName(),
                getStatus(), getCurrentLoad(), maxSimultaneousIncidents, skills, Equipment.join(equipment, ", "));
    }
}
