package rescue.validation;

import java.util.Locale;
import java.util.regex.Pattern;
import rescue.exceptions.InvalidAnimalTypeException;
import rescue.exceptions.InvalidReportException;
import rescue.exceptions.MissingLocationException;
import rescue.exceptions.WildlifeRescueException;
import rescue.enums.AnimalCategory;
import rescue.enums.AnimalCondition;
import java.util.ArrayList;
import java.util.List;

public final class IncidentValidator {
    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} ]*$");
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern EQUIPMENT = Pattern.compile("^\\p{L}[\\p{L} -]*$");
    private static final int MAX_EQUIPMENT_LENGTH = 30;

    private IncidentValidator() { }

    public static void validate(ReportRequest r) throws WildlifeRescueException {
        if (r == null) throw new InvalidReportException("Report is missing.");
        AnimalCategory.fromString(r.getAnimalType());
        AnimalCondition.fromString(r.getCondition());
        requireLocation(r.getLocation());
        parseCount(r.getCount());
        parseDanger(r.getImmediateDanger());
        validateEquipmentList(r.getSpecialRequirements());   // new
        validateReporter(r.getReporterName(), r.getReporterPhone(), r.getReporterEmail());
    }

    public static String requireLocation(String location) throws MissingLocationException {
        if (location == null || location.trim().isEmpty()) {
            throw new MissingLocationException("Incident location is required.");
        }
        return location.trim();
    }

    public static int parseCount(String text) throws InvalidReportException {
        if (text == null || text.trim().isEmpty()) throw new InvalidReportException("Number of animals is required.");
        try {
            int n = Integer.parseInt(text.trim());
            if (n < 1) throw new InvalidReportException("Number of animals must be at least 1.");
            return n;
        } catch (NumberFormatException e) {
            throw new InvalidReportException("Number of animals must be a whole number (got '" + text.trim() + "').");
        }
    }

    public static boolean parseDanger(String text) throws InvalidReportException {
        if (text == null) throw new InvalidReportException("Immediate danger must be Yes or No.");
        String t = text.trim().toLowerCase(Locale.ROOT);
        if (t.equals("yes") || t.equals("y") || t.equals("true")) return true;
        if (t.equals("no") || t.equals("n") || t.equals("false")) return false;
        throw new InvalidReportException("Immediate danger must be Yes or No (got '" + text.trim() + "').");
    }

    public static String validateName(String name) throws InvalidReportException {
        if (name == null || name.trim().isEmpty()) throw new InvalidReportException("Name is required.");
        String n = name.trim();
        if (!NAME.matcher(n).matches()) {
            throw new InvalidReportException("Name must contain letters and spaces only (no numbers or symbols).");
        }
        return n.replaceAll(" +", " ");
    }

    public static String validatePhone(String phone) throws InvalidReportException {
        if (phone == null || phone.trim().isEmpty()) throw new InvalidReportException("Phone number is required.");
        String p = phone.trim();
        if (!PHONE.matcher(p).matches()) {
            throw new InvalidReportException("Phone number must contain exactly 10 digits (digits only).");
        }
        return p;
    }

    public static String validateEmail(String email) throws InvalidReportException {
        if (email == null || email.trim().isEmpty()) throw new InvalidReportException("Email address is required.");
        String e = email.trim();
        if (!EMAIL.matcher(e).matches()) {
            throw new InvalidReportException("Email must be a valid address containing '@' (e.g. name@example.com).");
        }
        return e;
    }

    public static void validateReporter(String name, String phone, String email) throws InvalidReportException {
        validateName(name);
        validatePhone(phone);
        validateEmail(email);
    }

    public static String validateAnimalType(String text) throws InvalidAnimalTypeException {
        return AnimalCategory.fromString(text).name();
    }

    public static String validateEquipmentList(String text) throws InvalidReportException {
        if (text == null || text.trim().isEmpty()) return "";
        List<String> items = new ArrayList<>();
        for (String part : text.split("[;,]")) {
            String item = part.trim();
            if (item.isEmpty()) continue;
            if (item.length() > MAX_EQUIPMENT_LENGTH) {
                throw new InvalidReportException("Special requirement '" + item + "' is too long (maximum "
                        + MAX_EQUIPMENT_LENGTH + " characters).");
            }
            if (!EQUIPMENT.matcher(item).matches()) {
                throw new InvalidReportException("Special requirement '" + item
                        + "' must contain letters only (no numbers or symbols; '-' is allowed).");
            }
            items.add(item.toLowerCase(Locale.ROOT).replaceAll("\\s+", " "));
        }
        return String.join(", ", items);
    }
}