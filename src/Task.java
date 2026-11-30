/** Something that needs time this week: homework, a hobby, a hangout. */
public class Task {
    private final String name;
    private final int hoursNeeded;
    private final int deadlineDay;  // 0 = Mon ... 6 = Sun, the last day it can be scheduled

    public Task(String name, int hoursNeeded, int deadlineDay) {
        this.name = name;
        this.hoursNeeded = hoursNeeded;
        this.deadlineDay = deadlineDay;
    }

    public String getName() { return name; }
    public int getHoursNeeded() { return hoursNeeded; }
    public int getDeadlineDay() { return deadlineDay; }
}
