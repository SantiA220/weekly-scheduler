/** Something that needs time this week: homework, a hobby, a hangout. */
public class Task {
    private final String name;
    private final int hoursNeeded;
    private final int deadlineDay;  // 0 = Mon ... 6 = Sun, the last day it can be scheduled
    private final int priority;     // 1 = high, 2 = normal, 3 = low

    public static final int DEFAULT_PRIORITY = 2;

    public Task(String name, int hoursNeeded, int deadlineDay, int priority) {
        this.name = name;
        this.hoursNeeded = hoursNeeded;
        this.deadlineDay = deadlineDay;
        this.priority = priority;
    }

    /** Keeps the original MVP behavior: no priority given means normal priority. */
    public Task(String name, int hoursNeeded, int deadlineDay) {
        this(name, hoursNeeded, deadlineDay, DEFAULT_PRIORITY);
    }

    public String getName() { return name; }
    public int getHoursNeeded() { return hoursNeeded; }
    public int getDeadlineDay() { return deadlineDay; }
    public int getPriority() { return priority; }
}
