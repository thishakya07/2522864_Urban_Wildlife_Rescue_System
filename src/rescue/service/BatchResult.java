package rescue.service;

import java.util.ArrayList;
import java.util.List;
import rescue.model.RescueIncident;

public class BatchResult {
    private final List<RescueIncident> created = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();
    private final List<String> threadLog = new ArrayList<>();

    void addCreated(RescueIncident incident, String threadName) {
        created.add(incident);
        threadLog.add(incident.getIncidentId() + " processed by " + threadName);
    }
    void addError(String message) { errors.add(message); }

    public List<RescueIncident> getCreated() { return created; }
    public List<String> getErrors() { return errors; }
    public List<String> getThreadLog() { return threadLog; }
}
