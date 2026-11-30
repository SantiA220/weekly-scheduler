import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads fixed events and tasks from CSV files. The first line of each file is a header. */
public class CsvLoader {

    /** Expected columns: name,day,startHour,endHour */
    public static List<FixedEvent> loadFixedEvents(Path path) throws IOException {
        List<FixedEvent> events = new ArrayList<>();
        List<String> lines = readLines(path);

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            try {
                String[] parts = splitLine(lines.get(i), 4, 4);
                if (parts == null) {
                    continue;
                }
                int day = Days.parse(parts[1]);
                int start = parseInt(parts[2]);
                int end = parseInt(parts[3]);
                if (start < Schedule.START_HOUR || end > Schedule.END_HOUR || start >= end) {
                    throw new IllegalArgumentException("hours must be between " + Schedule.START_HOUR
                            + " and " + Schedule.END_HOUR + ", and start must be before end");
                }
                events.add(new FixedEvent(parts[0], day, start, end));
            } catch (IllegalArgumentException e) {
                throw lineError(path, lineNumber, e);
            }
        }
        return events;
    }

    /** Expected columns: name,hoursNeeded,deadlineDay[,priority]. Priority is optional (1-3). */
    public static List<Task> loadTasks(Path path) throws IOException {
        List<Task> tasks = new ArrayList<>();
        List<String> lines = readLines(path);

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            try {
                String[] parts = splitLine(lines.get(i), 3, 4);
                if (parts == null) {
                    continue;
                }
                int hours = parseInt(parts[1]);
                if (hours <= 0) {
                    throw new IllegalArgumentException("hoursNeeded must be at least 1");
                }
                int priority = Task.DEFAULT_PRIORITY;
                if (parts.length == 4) {
                    priority = parseInt(parts[3]);
                    if (priority < 1 || priority > 3) {
                        throw new IllegalArgumentException("priority must be 1 (high), 2 or 3 (low)");
                    }
                }
                tasks.add(new Task(parts[0], hours, Days.parse(parts[2]), priority));
            } catch (IllegalArgumentException e) {
                throw lineError(path, lineNumber, e);
            }
        }
        return tasks;
    }

    private static List<String> readLines(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + path);
        }
        return Files.readAllLines(path);
    }

    /** Returns the trimmed columns, or null for blank lines and # comments. */
    private static String[] splitLine(String line, int minColumns, int maxColumns) {
        if (line.trim().isEmpty() || line.trim().startsWith("#")) {
            return null;
        }
        // The -1 keeps empty trailing columns so a missing value is caught below.
        String[] parts = line.split(",", -1);
        if (parts.length < minColumns || parts.length > maxColumns) {
            String expected = minColumns == maxColumns ? "" + minColumns : minColumns + " or " + maxColumns;
            throw new IllegalArgumentException(
                    "expected " + expected + " columns but found " + parts.length);
        }
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    private static int parseInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a whole number");
        }
    }

    private static IllegalArgumentException lineError(Path path, int lineNumber, Exception cause) {
        return new IllegalArgumentException(
                path.getFileName() + " line " + lineNumber + ": " + cause.getMessage());
    }
}
