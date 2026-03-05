package server;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class TimeParser {

    // follows ung 24 hr so 14:30 type stuff
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    public static LocalTime parse(String timeString) {
        try {
            return LocalTime.parse(timeString, TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid time format. Use HH:mm (e.g., 09:30)");
        }
    }

    public static boolean isValid(String timeString) {
        try {
            LocalTime.parse(timeString, TIME_FORMAT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}