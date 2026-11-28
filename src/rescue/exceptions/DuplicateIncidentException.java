package rescue.exceptions;

public class DuplicateIncidentException extends RuntimeException {
    public DuplicateIncidentException(String incidentId) {super("Duplicate incident ID: " + incidentId);}
}
