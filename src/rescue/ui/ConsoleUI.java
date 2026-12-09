package rescue.ui;

import java.io.PrintStream;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.logging.Logger;
import rescue.exceptions.FileOperationException;
import rescue.exceptions.InvalidReportException;
import rescue.exceptions.InvalidTeamException;
import rescue.exceptions.TeamNotFoundException;
import rescue.exceptions.WildlifeRescueException;
import rescue.io.FileManager;
import rescue.enums.Action;
import rescue.model.Actor;
import rescue.enums.AnimalCategory;
import rescue.enums.AnimalCondition;
import rescue.model.Equipment;
import rescue.enums.IncidentStatus;
import rescue.model.Reporter;
import rescue.model.RescueCoordinator;
import rescue.model.RescueIncident;
import rescue.model.RescueTeam;
import rescue.model.Staff;
import rescue.model.StaffMember;
import rescue.enums.TeamStatus;
import rescue.service.CoordinatorRegistry;
import rescue.service.IncidentManager;
import rescue.service.ReportGenerator;
import rescue.service.TeamMatch;
import rescue.util.AppLogger;
import rescue.validation.CoordinatorValidator;
import rescue.validation.IncidentValidator;
import rescue.validation.ReportRequest;
import rescue.validation.TeamValidator;


public class ConsoleUI {
    private static final Logger LOG = AppLogger.get(ConsoleUI.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private interface Check { String apply(String input) throws WildlifeRescueException; }

    private final Scanner in;
    private final PrintStream out;
    private final IncidentManager manager;
    private final CoordinatorRegistry coordinators;
    private final FileManager files;
    private final Path teamsFile;
    private final Path incidentsFile;
    private final Path coordinatorsFile;
    private final Path reportFile;
    private final ReportGenerator reportGenerator = new ReportGenerator();
    private Actor actor;

    public ConsoleUI(Scanner in, PrintStream out, IncidentManager manager, CoordinatorRegistry coordinators,
                     FileManager files, Path teamsFile, Path incidentsFile, Path coordinatorsFile, Path reportFile) {
        this.in = in;
        this.out = out;
        this.manager = manager;
        this.coordinators = coordinators;
        this.files = files;
        this.teamsFile = teamsFile;
        this.incidentsFile = incidentsFile;
        this.coordinatorsFile = coordinatorsFile;
        this.reportFile = reportFile;
    }

    private boolean isCoordinator() { return actor instanceof RescueCoordinator; }

    public void run() {
        out.println("  Urban Wildlife Rescue Coordination System");
        out.println("_____________________________________________");
        try {
            while (true) {
                actor = chooseActor();
                if (actor == null) break;
                menuLoop();
            }
        } catch (NoSuchElementException e) {
            out.println("\n(input closed)");
        }
        out.println("Goodbye.");
    }

    private Actor chooseActor() {
        while (true) {
            out.println("\nContinue as:\n  1. Reporter (member of the public)\n  2. Rescue Coordinator\n  3. Rescue Team\n  4. Other staff member\n  0. Exit");
            int choice = askInt("Choice: ", 0, 4);
            switch (choice) {
                case 0:
                    return null;
                case 1:
                    return new Reporter(); // details are asked for when reporting/viewing
                case 2: {
                    RescueCoordinator c = coordinatorLogin();
                    if (c != null) return c;
                    break;
                }
                case 4:
                    return new StaffMember("STAFF", askValid("Your name (letters and spaces): ", IncidentValidator::validateName));
                default: {
                    if (manager.getTeams().isEmpty()) { out.println("  No rescue teams are registered yet."); break; }
                    for (RescueTeam t : manager.getTeams()) out.println("  " + t);
                    try {
                        return manager.getTeam(askNonEmpty("Your team ID: "));
                    } catch (TeamNotFoundException e) {
                        out.println("   " + e.getMessage());
                    }
                }
            }
        }
    }

    private RescueCoordinator coordinatorLogin() {
        if (askYesNo("Are you already registered as a Rescue Coordinator? (yes/no): ")) {
            return loginExisting();
        }
        return registerNewCoordinator();
    }

    private static final int MAX_LOGIN_ATTEMPTS = 3;


    private RescueCoordinator loginExisting() {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            String id = askValid("Coordinator ID (format RCXXX, e.g. RC001): ", CoordinatorValidator::validateId);
            String name = askValid("Your name (letters and spaces): ", IncidentValidator::validateName);
            RescueCoordinator found = coordinators.find(id);
            if (found == null) {
                out.println("  Coordinator ID " + id + " is not registered. You have to register first.");
                LOG.warning("Login attempt with unregistered coordinator ID " + id);
                if (askYesNo("Would you like to register now? (yes/no): ")) return registerNewCoordinator();
                return null;
            }
            if (found.getName().equalsIgnoreCase(name)) {
                out.println("  Welcome back, " + found.getName() + ".");
                return found;
            }
            out.println("  The details do not match a registered coordinator. Please check the details again.");
            LOG.warning("Coordinator details mismatch for ID " + id);
            if (attempt < MAX_LOGIN_ATTEMPTS) out.println("    (attempt " + attempt + " of " + MAX_LOGIN_ATTEMPTS + ")");
        }
        out.println("  Too many unsuccessful attempts. Returning to the main menu.");
        return null;
    }

    private RescueCoordinator registerNewCoordinator() {
        out.println("\n--- New coordinator registration ---");
        String name = askValid("Your name (letters and spaces): ", IncidentValidator::validateName);
        String email = askValid("Email address (must contain @): ", IncidentValidator::validateEmail);
        String phone = askValid("Contact number (10 digits): ", IncidentValidator::validatePhone);
        RescueCoordinator created;
        try {
            created = coordinators.registerNew(name, email, phone);
        } catch (WildlifeRescueException e) {
            out.println("   " + e.getMessage());
            return null;
        }
        try {
            coordinators.save(files, coordinatorsFile);
        } catch (FileOperationException e) {
            out.println("  Registration could not be saved to file: " + e.getMessage());
            LOG.severe("Coordinator save failed: " + e.getMessage());
        }
        LOG.info("Registered new coordinator " + created.getId());
        out.println("\n  Registration successful!");
        out.println("    Coordinator ID : " + created.getId());
        out.println("    Name           : " + created.getName());
        out.println("    Email          : " + created.getEmail());
        out.println("    Phone          : " + created.getPhone());
        out.println("  Please remember your ID; you will need it (with your name) to log in next time.");
        return created;
    }

    private void menuLoop() {
        while (true) {
            List<Action> actions = new ArrayList<>(actor.allowedActions());
            out.println("\n--- " + actor.getRole() + ": " + actor.getName()
                    + (actor instanceof RescueCoordinator || actor instanceof RescueTeam ? " (" + ((Staff) actor).getId() + ")" : "") + " ---");
            for (int i = 0; i < actions.size(); i++) out.printf("  %d. %s%n", i + 1, label(actions.get(i)));
            out.println("  0. Switch user / exit");
            int choice = askInt("Choice: ", 0, actions.size());
            if (choice == 0) return;
            try {
                perform(actions.get(choice - 1));
            } catch (WildlifeRescueException e) {
                out.println("  " + e.getMessage());
                LOG.warning(actor.getRole() + " action failed: " + e.getMessage());
            }
        }
    }

    private String label(Action action) {
        if (actor instanceof Reporter && action == Action.VIEW_INCIDENT) return "View my reported incidents";
        return action.getLabel();
    }

    private void perform(Action action) throws WildlifeRescueException {
        switch (action) {
            case REPORT_INCIDENT:        reportIncident(); break;
            case VIEW_INCIDENT:          if (actor instanceof Reporter) viewOwnIncidents(); else viewIncidents(); break;
            case ASSIGN_TEAM:            assignTeam(); break;
            case UPDATE_STATUS:          updateStatus(); break;
            case REGISTER_TEAM:          registerTeam(); break;
            case VIEW_TEAMS:             viewTeams(); break;
            case GENERATE_REPORT:        generateReport(); break;
            default: break;
        }
    }

    private Reporter askReporterDetails(String who) {
        String name = askValid(who + " name (letters and spaces): ", IncidentValidator::validateName);
        String phone = askValid(who + " phone number (10 digits): ", IncidentValidator::validatePhone);
        String email = askValid(who + " email address (must contain @): ", IncidentValidator::validateEmail);
        return new Reporter(name, phone, email);
    }

    private void reportIncident() throws WildlifeRescueException {
        out.println("\n--- Report incident ---");
        Reporter reporter = askReporterDetails(actor instanceof Reporter ? "Your" : "Reporter's");
        String type = askValid("Animal type (bird/reptile/mammal/other): ", IncidentValidator::validateAnimalType);
        String condition = askValid("Condition (injured/trapped/displaced/abandoned): ", s -> AnimalCondition.fromString(s).name());
        String location = askValid("Approximate location: ", IncidentValidator::requireLocation);
        int count = askInt("Number of animals: ", 1, 500);
        boolean danger = askYesNo("Immediate danger to the animal(s) or public? (yes/no): ");
        out.print("Special requirements (e.g. ladder, animal carrier; comma separated, blank for none): ");
        String special = in.nextLine().trim();
        RescueIncident incident = manager.reportIncident(new ReportRequest(type, condition, location,
                String.valueOf(count), danger ? "yes" : "no", special,
                reporter.getName(), reporter.getPhone(), reporter.getEmail()));
        out.println("\n  Incident reported. ID: " + incident.getIncidentId());
        out.println("  Priority: " + priorityText(incident));
        out.println("  Status: " + incident.getStatus());
        if (isCoordinator()) showSuggestions(incident);
        persist();
    }

    private void viewOwnIncidents() throws WildlifeRescueException {
        out.println("\n--- View my reported incidents ---");
        out.println("  1. View by incident ID\n  2. View by my details (name, phone, email)\n  0. Back");
        int choice = askInt("Choice: ", 0, 2);
        if (choice == 1) {
            printDetails(manager.getIncident(askNonEmpty("Incident ID: "))); // throws "Incident X not found." if unknown
        } else if (choice == 2) {
            Reporter r = askReporterDetails("Your");
            List<RescueIncident> mine = manager.getIncidentsByReporter(r.getName(), r.getPhone(), r.getEmail());
            if (mine.isEmpty()) {
                out.println("  No incidents found for these details.");
                return;
            }
            out.println("  Incidents reported by " + r.getName() + ":");
            listIncidents(mine);
        }
    }

    private void viewIncidents() throws WildlifeRescueException {
        out.println("\n  1. All incidents (most urgent first)\n  2. Pending incidents\n  3. Incident details by ID\n  0. Back");
        int choice = askInt("Choice: ", 0, 3);
        if (choice == 1) listIncidents(manager.getAllIncidents());
        else if (choice == 2) listIncidents(manager.getPendingIncidents());
        else if (choice == 3) printDetails(manager.getIncident(askNonEmpty("Incident ID: ")));
    }

    private void listIncidents(List<RescueIncident> list) {
        if (list.isEmpty()) { out.println("  (no incidents)"); return; }
        boolean score = isCoordinator();
        if (score) out.printf("  %-9s %-8s %-3s %-19s %-14s %s%n", "ID", "PRIORITY", "SCR", "STATUS", "ANIMALS", "LOCATION");
        else out.printf("  %-9s %-8s %-19s %-14s %s%n", "ID", "PRIORITY", "STATUS", "ANIMALS", "LOCATION");
        for (RescueIncident i : list) out.println("  " + i.toSummary(score));
    }

    private String priorityText(RescueIncident i) {
        return isCoordinator() ? i.getPriority() + " (score " + i.getPriorityScore() + ")" : String.valueOf(i.getPriority());
    }

    private void printDetails(RescueIncident i) {
        out.println("\n  Incident " + i.getIncidentId());
        out.println("    Animals         : " + i.getAnimal() + " (" + i.getCondition() + ")");
        out.println("    Location        : " + i.getLocation());
        out.println("    Immediate danger: " + (i.isImmediateDanger() ? "Yes" : "No"));
        out.println("    Requirements    : " + (i.getRequiredEquipment().isEmpty() ? "none" : Equipment.join(i.getRequiredEquipment(), ", ")));
        if (!(actor instanceof Reporter)) out.println("    Reporter        : " + i.getReporter()); // private to staff
        out.println("    Reported at     : " + i.getReportedAt().format(TIME));
        out.println("    Priority        : " + priorityText(i));
        out.println("    Status          : " + i.getStatus() + (i.getAssignedTeamId() == null ? "" : ", team " + i.getAssignedTeamId()));
    }

    private void registerTeam() throws WildlifeRescueException {
        out.println("\n--- Register rescue team ---");
        out.println("  (A unique team ID in the format Txxx is generated automatically.)");
        String name = askValid("Team name (letters and spaces): ", TeamValidator::validateName);
        List<String> members = new ArrayList<>();
        askValid("Members (comma separated, letters and spaces): ", s -> {
            members.clear();
            for (String m : splitCsv(s)) members.add(TeamValidator.validateMember(m));
            if (members.isEmpty()) throw new InvalidTeamException("Enter at least one member.");
            return s;
        });
        Set<AnimalCategory> categories = EnumSet.noneOf(AnimalCategory.class);
        askValid("Animal categories (comma separated: bird, reptile, mammal, other): ", s -> {
            categories.clear();
            for (String part : splitCsv(s)) categories.add(AnimalCategory.fromString(part));
            if (categories.isEmpty()) throw new InvalidTeamException("Enter at least one animal category.");
            return s;
        });
        Set<String> skills = new TreeSet<>();
        askValid("Rescue skills (letters only, e.g. bird-handling, first-aid): ", s -> {
            skills.clear();
            for (String part : splitCsv(s)) skills.add(TeamValidator.validateSkill(part));
            if (skills.isEmpty()) throw new InvalidTeamException("Enter at least one skill.");
            return s;
        });
        out.print("Equipment (comma separated, blank for none): ");
        Set<Equipment> equipment = Equipment.parseList(in.nextLine());
        TeamStatus status = TeamStatus.valueOf(askValid("Status (available/unavailable): ",
                s -> TeamStatus.fromString(s).name()));
        int max = askInt("Maximum simultaneous incidents (1-" + TeamValidator.MAX_WORKLOAD + "): ", 1, TeamValidator.MAX_WORKLOAD);
        RescueTeam team = manager.registerNewTeam(name, members, categories, skills, equipment, status, max);
        out.println("  Team registered. Its team ID is " + team.getId() + ".");
        persist();
    }

    private void viewTeams() {
        List<RescueTeam> teams = manager.getTeams();
        out.println("\n--- Registered rescue teams (" + teams.size() + ") ---");
        if (teams.isEmpty()) {
            out.println("  No rescue teams are registered yet.");
            return;
        }
        for (RescueTeam t : teams) {
            out.println("\n  Team ID       : " + t.getId());
            out.println("  Name          : " + t.getName());
            out.println("  Members       : " + String.join(", ", t.getMembers()));
            out.println("  Animal types  : " + t.getAnimalCategories().stream().map(Enum::name).collect(Collectors.joining(", ")));
            out.println("  Skills        : " + String.join(", ", t.getSkills()));
            out.println("  Equipment     : " + (t.getEquipment().isEmpty() ? "none" : Equipment.join(t.getEquipment(), ", ")));
            out.println("  Status        : " + t.getStatus());
            out.println("  Workload      : " + t.getCurrentLoad() + " of " + t.getMaxSimultaneousIncidents() + " incident(s)");
        }
    }

    private void assignTeam() throws WildlifeRescueException {
        out.println("\n--- Assign rescue team ---");
        List<RescueIncident> pending = manager.getPendingIncidents();
        if (pending.isEmpty()) { out.println("  No incidents are waiting for a team."); return; }
        listIncidents(pending);
        RescueIncident incident = manager.getIncident(askNonEmpty("Incident ID to assign: "));
        List<TeamMatch> matches = showSuggestions(incident);
        if (matches.isEmpty()) { out.println("  Incident stays in Pending Assignment."); persist(); return; }
        String teamId = askNonEmpty("Team ID to assign: ");
        manager.assignTeam(incident.getIncidentId(), teamId);
        out.println("  Team " + teamId + " assigned to " + incident.getIncidentId() + ".");
        persist();
    }

    private List<TeamMatch> showSuggestions(RescueIncident incident) {
        List<TeamMatch> matches = manager.findSuitableTeams(incident);
        if (matches.isEmpty()) {
            manager.markPendingAssignment(incident);
            out.println("  No suitable team is available -> status: " + incident.getStatus());
        } else {
            out.println("  Suitable teams (best first):");
            for (TeamMatch m : matches) out.println("    " + m);
        }
        return matches;
    }

    private void updateStatus() throws WildlifeRescueException {
        out.println("\n--- Update incident status ---");
        List<RescueIncident> open = new ArrayList<>();
        for (RescueIncident i : manager.getAllIncidents()) {
            boolean mine = !(actor instanceof RescueTeam) || ((RescueTeam) actor).getId().equalsIgnoreCase(i.getAssignedTeamId());
            if (i.getStatus() != IncidentStatus.COMPLETED && mine) open.add(i);
        }
        if (open.isEmpty()) { out.println("  No incidents available to update."); return; }
        listIncidents(open);
        RescueIncident incident = manager.getIncident(askNonEmpty("Incident ID: "));
        if (actor instanceof RescueTeam && !((RescueTeam) actor).getId().equalsIgnoreCase(incident.getAssignedTeamId())) {
            out.println("  A rescue team can only update incidents assigned to it.");
            return;
        }
        Set<IncidentStatus> options = EnumSet.noneOf(IncidentStatus.class);
        options.addAll(incident.getStatus().nextStatuses());
        options.remove(IncidentStatus.ASSIGNED);
        if (options.isEmpty()) {
            out.println("  Nothing to update here (a coordinator assigns teams to " + incident.getStatus() + " incidents).");
            return;
        }
        out.println("  Allowed new statuses: " + options);
        IncidentStatus next = IncidentStatus.fromString(askNonEmpty("New status: "));
        manager.updateStatus(incident.getIncidentId(), next);
        out.println("  " + incident.getIncidentId() + " is now " + next + ".");
        persist();
    }

    private void generateReport() throws FileOperationException {
        String text = reportGenerator.generate(manager.getAllIncidents());
        out.println();
        out.println(text);
        files.writeReport(text, reportFile);
        out.println("  Report saved to: " + reportFile.toAbsolutePath());
        out.println("  (If you cannot see it in your IDE, refresh the project folder.)");
    }

    private void persist() {
        try {
            manager.saveData(files, teamsFile, incidentsFile);
        } catch (FileOperationException e) {
            out.println("  Data could not be saved: " + e.getMessage());
            LOG.severe("Save failed: " + e.getMessage());
        }
    }

    private String askNonEmpty(String prompt) {
        while (true) {
            out.print(prompt);
            String s = in.nextLine().trim();
            if (!s.isEmpty()) return s;
            out.println("  This field is required.");
        }
    }

    private String askValid(String prompt, Check check) {
        while (true) {
            out.print(prompt);
            try {
                return check.apply(in.nextLine());
            } catch (WildlifeRescueException e) {
                out.println("   " + e.getMessage());
            }
        }
    }

    private int askInt(String prompt, int min, int max) {
        while (true) {
            out.print(prompt);
            try {
                int n = Integer.parseInt(in.nextLine().trim());
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignored) { /* fall through to message */ }
            out.println("  Please enter a whole number between " + min + " and " + max + ".");
        }
    }

    private boolean askYesNo(String prompt) {
        while (true) {
            out.print(prompt);
            try {
                return IncidentValidator.parseDanger(in.nextLine());
            } catch (InvalidReportException e) {
                out.println("  Please answer yes or no.");
            }
        }
    }

    private static List<String> splitCsv(String text) {
        List<String> parts = new ArrayList<>();
        for (String s : text.split("[,;]")) if (!s.trim().isEmpty()) parts.add(s.trim());
        return parts;
    }
}