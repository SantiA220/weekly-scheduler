/** Something that is already planned, like a class. It blocks time on the schedule. */
public class FixedEvent {
    private final String name;
    private final int day;        // 0 = Mon ... 6 = Sun
    private final int startHour;  // 24-hour clock, inclusive
    private final int endHour;    // 24-hour clock, exclusive

    public FixedEvent(String name, int day, int startHour, int endHour) {
        this.name = name;
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public String getName() { return name; }
    public int getDay() { return day; }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }
}
