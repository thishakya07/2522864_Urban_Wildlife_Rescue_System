package rescue.enums;

public enum Action {
    REPORT_INCIDENT("Report incident"),
    VIEW_INCIDENT("View incidents"),
    ASSIGN_TEAM("Assign rescue team"),
    UPDATE_STATUS("Update incident status"),
    REGISTER_TEAM("Register rescue team"),
    VIEW_TEAMS("View registered teams"),
    GENERATE_REPORT("Generate rescue report"),
    CONCURRENT_PROCESSING("Run concurrent processing demo");

    private final String label;
    Action(String label) { this.label = label; }
    public String getLabel() { return label; }
}
