package rescue.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import rescue.enums.IncidentStatus;
import rescue.model.RescueIncident;

public class ReportGenerator {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String generate(List<RescueIncident> sortedIncidents) {
        StringBuilder sb = new StringBuilder();
        sb.append("URBAN WILDLIFE RESCUE REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(FORMAT)).append("\n");
        sb.append("============================================================\n\n");
        section(sb, "COMPLETED INCIDENTS", sortedIncidents, IncidentStatus.COMPLETED);
        section(sb, "IN PROGRESS / ASSIGNED INCIDENTS", sortedIncidents, IncidentStatus.ASSIGNED, IncidentStatus.IN_PROGRESS);
        section(sb, "PENDING INCIDENTS (awaiting a team)", sortedIncidents, IncidentStatus.REPORTED, IncidentStatus.PENDING_ASSIGNMENT);
        long completed = count(sortedIncidents, IncidentStatus.COMPLETED);
        long pending = count(sortedIncidents, IncidentStatus.REPORTED, IncidentStatus.PENDING_ASSIGNMENT);
        sb.append("SUMMARY\n");
        sb.append("  Total incidents : ").append(sortedIncidents.size()).append("\n");
        sb.append("  Completed       : ").append(completed).append("\n");
        sb.append("  Pending         : ").append(pending).append("\n");
        sb.append("  Active          : ").append(sortedIncidents.size() - completed - pending).append("\n");
        return sb.toString();
    }

    private static final String ROW = "  %-9s %-9s %-5s %-19s %-14s %-6s %s%n";

    private void section(StringBuilder sb, String title, Collection<RescueIncident> all, IncidentStatus... statuses) {
        sb.append(title).append("\n");
        boolean any = false;
        for (RescueIncident i : all) {
            if (!matches(i, statuses)) continue;
            if (!any) {
                any = true;
                sb.append(String.format(ROW, "ID", "PRIORITY", "SCORE", "STATUS", "ANIMALS", "TEAM", "LOCATION"));
                sb.append("  ").append("-".repeat(86)).append("\n");
            }
            sb.append(String.format(ROW, i.getIncidentId(),
                    i.getPriority() == null ? "-" : i.getPriority().name(),
                    i.getPriorityScore(), i.getStatus(), i.getAnimal(),
                    i.getAssignedTeamId() == null ? "-" : i.getAssignedTeamId(), i.getLocation()));
        }
        if (!any) sb.append("  (none)\n");
        sb.append("\n");
    }

    private long count(Collection<RescueIncident> all, IncidentStatus... statuses) {
        long n = 0;
        for (RescueIncident i : all) if (matches(i, statuses)) n++;
        return n;
    }

    private boolean matches(RescueIncident i, IncidentStatus[] statuses) {
        for (IncidentStatus s : statuses) if (i.getStatus() == s) return true;
        return false;
    }
}
