/** The week as a grid of 1-hour blocks. A null block is free; otherwise it holds a label. */
public class Schedule {
    public static final int START_HOUR = 8;   // first block is 8:00-9:00
    public static final int END_HOUR = 22;    // last block is 21:00-22:00
    private static final int DAYS = 7;
    private static final int CELL_WIDTH = 12;

    private final String[][] grid = new String[DAYS][END_HOUR - START_HOUR];

    public boolean isFree(int day, int hour) {
        return grid[day][hour - START_HOUR] == null;
    }

    public void place(int day, int hour, String label) {
        grid[day][hour - START_HOUR] = label;
    }

    /** Marks every hour of a fixed event as busy. */
    public void blockFixedEvent(FixedEvent event) {
        for (int hour = event.getStartHour(); hour < event.getEndHour(); hour++) {
            place(event.getDay(), hour, event.getName());
        }
    }

    /** Builds a text table with one row per hour and one column per day. */
    public String render() {
        StringBuilder out = new StringBuilder();
        out.append(String.format("%-7s", "Time"));
        for (String day : Days.NAMES) {
            out.append(pad(day));
        }
        out.append("\n");
        out.append("-".repeat(7 + DAYS * CELL_WIDTH)).append("\n");

        for (int hour = START_HOUR; hour < END_HOUR; hour++) {
            out.append(String.format("%-7s", hour + ":00"));
            for (int day = 0; day < DAYS; day++) {
                String label = grid[day][hour - START_HOUR];
                out.append(pad(label == null ? "" : label));
            }
            out.append("\n");
        }
        return out.toString();
    }

    // Long names are cut off so the columns stay lined up in the terminal.
    private String pad(String text) {
        if (text.length() > CELL_WIDTH - 1) {
            text = text.substring(0, CELL_WIDTH - 1);
        }
        return String.format("%-" + CELL_WIDTH + "s", text);
    }
}
