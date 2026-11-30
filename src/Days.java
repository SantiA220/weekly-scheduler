/** Helpers for the seven days of the week. Days are stored as 0 = Mon ... 6 = Sun. */
public class Days {
    public static final String[] NAMES = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    /** Converts text like "Mon" or "monday" to a day number, or throws if it isn't a day. */
    public static int parse(String text) {
        // Only the first three letters matter, so "Monday", "mon" and "MON" all work.
        String start = text.trim().toLowerCase();
        if (start.length() >= 3) {
            start = start.substring(0, 3);
            for (int i = 0; i < NAMES.length; i++) {
                if (NAMES[i].toLowerCase().equals(start)) {
                    return i;
                }
            }
        }
        throw new IllegalArgumentException("'" + text + "' is not a day (use Mon, Tue, ... Sun)");
    }
}
