package rescue.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import rescue.exceptions.FileOperationException;
import rescue.exceptions.InvalidCoordinatorException;
import rescue.exceptions.InvalidCsvDataException;
import rescue.exceptions.WildlifeRescueException;
import rescue.io.FileManager;
import rescue.io.LoadResult;
import rescue.model.RescueCoordinator;
import rescue.validation.CoordinatorValidator;

public class CoordinatorRegistry {
    private final Map<String, RescueCoordinator> coordinators = new ConcurrentHashMap<>();

    private static String key(String id) { return id == null ? "" : id.trim().toUpperCase(Locale.ROOT); }

    public RescueCoordinator find(String id) { return coordinators.get(key(id)); }

    public void register(RescueCoordinator c) throws WildlifeRescueException {
        CoordinatorValidator.validate(c);
        if (coordinators.putIfAbsent(key(c.getId()), c) != null) {
            throw new InvalidCoordinatorException("Coordinator ID " + c.getId() + " is already registered.");
        }
    }

    public synchronized String nextId() throws InvalidCoordinatorException {
        int max = 0;
        for (String id : coordinators.keySet()) {
            try {
                max = Math.max(max, Integer.parseInt(id.substring(2)));
            } catch (NumberFormatException | StringIndexOutOfBoundsException ignored) { }
        }
        if (max >= 999) throw new InvalidCoordinatorException("No more coordinator IDs are available (RC999 reached).");
        return String.format("RC%03d", max + 1);
    }

    public synchronized RescueCoordinator registerNew(String name, String email, String phone) throws WildlifeRescueException {
        RescueCoordinator c = new RescueCoordinator(nextId(), name, email, phone);
        register(c);
        return c;
    }

    public List<RescueCoordinator> getAll() {
        List<RescueCoordinator> list = new ArrayList<>(coordinators.values());
        list.sort((a, b) -> a.getId().compareTo(b.getId()));
        return list;
    }

    public List<String> load(FileManager files, Path file) throws FileOperationException, InvalidCsvDataException {
        List<String> notes = new ArrayList<>();
        if (!Files.exists(file)) return notes;
        LoadResult<RescueCoordinator> result = files.loadCoordinators(file);
        notes.addAll(result.getErrors());
        for (RescueCoordinator c : result.getItems()) {
            try {
                register(c);
            } catch (WildlifeRescueException e) {
                notes.add("Coordinator " + c.getId() + ": " + e.getMessage());
            }
        }
        return notes;
    }

    public void save(FileManager files, Path file) throws FileOperationException {
        files.saveCoordinators(getAll(), file);
    }
}
