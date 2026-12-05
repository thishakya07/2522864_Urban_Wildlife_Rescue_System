package rescue.validation;

import java.util.Locale;
import java.util.regex.Pattern;
import rescue.exceptions.InvalidTeamException;
import rescue.model.RescueTeam;

public final class TeamValidator {
    private static final Pattern ID = Pattern.compile("^[A-Za-z0-9_-]{1,20}$");
    private static final Pattern LETTERS_AND_SPACES = Pattern.compile("^\\p{L}[\\p{L} ]*$");
    private static final Pattern SKILL = Pattern.compile("^\\p{L}[\\p{L} -]*$");
    public static final int MAX_WORKLOAD = 20;

    private TeamValidator() { }

    public static String validateId(String id) throws InvalidTeamException {
        if (id == null || id.trim().isEmpty()) throw new InvalidTeamException("Team ID is required.");
        String t = id.trim();
        if (!ID.matcher(t).matches()) {
            throw new InvalidTeamException("Invalid team ID '" + t + "' (use letters, digits, '-' or '_' only, max 20 characters).");
        }
        return t;
    }

    public static String validateName(String name) throws InvalidTeamException {
        if (name == null || name.trim().isEmpty()) throw new InvalidTeamException("Team name is required.");
        String n = name.trim();
        if (!LETTERS_AND_SPACES.matcher(n).matches()) {
            throw new InvalidTeamException("Team name must contain letters and spaces only (no numbers or symbols).");
        }
        return n.replaceAll(" +", " ");
    }

    public static String validateMember(String member) throws InvalidTeamException {
        if (member == null || member.trim().isEmpty()) throw new InvalidTeamException("Member names must not be blank.");
        String m = member.trim();
        if (!LETTERS_AND_SPACES.matcher(m).matches()) {
            throw new InvalidTeamException("Member name '" + m + "' must contain letters and spaces only (no numbers).");
        }
        return m.replaceAll(" +", " ");
    }

    public static String validateSkill(String skill) throws InvalidTeamException {
        if (skill == null || skill.trim().isEmpty()) throw new InvalidTeamException("Skill names must not be blank.");
        String s = skill.trim();
        if (!SKILL.matcher(s).matches()) {
            throw new InvalidTeamException("Skill '" + s + "' must contain letters only (no numbers or symbols; '-' is allowed).");
        }
        return s.toLowerCase(Locale.ROOT).replaceAll("[ -]+", "-");
    }

    public static void validate(RescueTeam t) throws InvalidTeamException {
        if (t == null) throw new InvalidTeamException("Team is missing.");
        validateId(t.getId());
        validateName(t.getName());
        if (t.getMembers().isEmpty()) throw new InvalidTeamException("Team " + t.getId() + ": at least one member is required.");
        for (String m : t.getMembers()) validateMember(m);
        if (t.getAnimalCategories().isEmpty()) throw new InvalidTeamException("Team " + t.getId() + ": at least one animal category is required.");
        if (t.getSkills().isEmpty()) throw new InvalidTeamException("Team " + t.getId() + ": at least one rescue skill is required.");
        for (String s : t.getSkills()) validateSkill(s);
        int max = t.getMaxSimultaneousIncidents();
        if (max < 1 || max > MAX_WORKLOAD) {
            throw new InvalidTeamException("Team " + t.getId() + ": maximum simultaneous incidents must be 1-" + MAX_WORKLOAD + " (got " + max + ").");
        }
    }
}
