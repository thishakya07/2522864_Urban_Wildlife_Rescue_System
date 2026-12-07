package rescue.model;

import java.util.EnumSet;
import java.util.Set;
import rescue.enums.Action;


public class StaffMember extends Staff {
    public StaffMember(String id, String name) { super(id, name); }

    @Override public String getRole() { return "Staff Member"; }

    @Override public Set<Action> allowedActions() {
        return EnumSet.of(Action.REPORT_INCIDENT, Action.VIEW_INCIDENT);
    }
}
