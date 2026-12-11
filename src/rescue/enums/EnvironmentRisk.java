package rescue.enums;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Location risk for an urban incident. The location text is matched against
 * keyword lists the whole words only
 * HIGH   = immediate threat to the animal or the rescuer (traffic, trains, height, water, electricity, building sites).
 * MEDIUM = likely hazard or crowd problem, but not immediate.
 * LOW    = no known hazard.
 */
public enum EnvironmentRisk {
    LOW(0), MEDIUM(8), HIGH(15);

    private static final String[] HIGH_KEYWORDS = {
            // traffic
            "highway", "expressway", "motorway", "flyover", "junction", "road", "level crossing",
            // trains
            "railway", "railroad", "train track",
            // height
            "rooftop", "roof", "tower", "high-rise", "cliff",
            // water
            "river", "canal", "lake", "flood", "bridge",
            // electricity
            "power line", "transformer", "pylon", "substation", "electric",
            // building sites
            "construction", "demolition"
    };
    private static final String[] MEDIUM_KEYWORDS = {
            // crowds
            "school", "hospital", "market", "mall", "temple", "playground",
            // industry
            "industrial", "factory", "warehouse",
            // water and drains
            "drain", "ditch", "pond", "paddy",
            // traffic areas
            "street", "lane", "car park", "parking", "bus stand", "bus stop", "station",
            // height (low)
            "balcony", "attic", "terrace"
    };

    private static final Pattern HIGH_PATTERN = build(HIGH_KEYWORDS);
    private static final Pattern MEDIUM_PATTERN = build(MEDIUM_KEYWORDS);

    private final int points;
    EnvironmentRisk(int points) { this.points = points; }
    public int getPoints() { return points; }

    //Builds one whole word pattern, allows a plural "s" or "es" ("roads", "bridges")
    private static Pattern build(String[] keywords) {
        StringBuilder sb = new StringBuilder("\\b(?:");
        for (int i = 0; i < keywords.length; i++) {
            if (i > 0) sb.append('|');
            sb.append(Pattern.quote(keywords[i]));
        }
        sb.append(")(?:s|es)?\\b");
        return Pattern.compile(sb.toString());
    }

    public static EnvironmentRisk fromLocation(String location) {
        String text = location == null ? "" : location.toLowerCase(Locale.ROOT);
        if (HIGH_PATTERN.matcher(text).find()) return HIGH;
        if (MEDIUM_PATTERN.matcher(text).find()) return MEDIUM;
        return LOW;
    }
}