package de.example.advancedmute;

import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DurationParser {
    private static final Pattern FORMAT = Pattern.compile("([1-9][0-9]*)([smhdw])", Pattern.CASE_INSENSITIVE);
    private DurationParser() {}

    public static Duration parse(String input) {
        if (input == null) throw new IllegalArgumentException("duration");
        Matcher matcher = FORMAT.matcher(input.trim().toLowerCase(Locale.ROOT));
        if (!matcher.matches()) throw new IllegalArgumentException("duration");
        long amount;
        try { amount = Long.parseLong(matcher.group(1)); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("duration", ex); }
        long seconds = switch (matcher.group(2)) {
            case "s" -> amount;
            case "m" -> Math.multiplyExact(amount, 60L);
            case "h" -> Math.multiplyExact(amount, 3600L);
            case "d" -> Math.multiplyExact(amount, 86400L);
            case "w" -> Math.multiplyExact(amount, 604800L);
            default -> throw new IllegalArgumentException("duration");
        };
        if (seconds > Duration.ofDays(36500).toSeconds()) throw new IllegalArgumentException("duration");
        return Duration.ofSeconds(seconds);
    }
}
