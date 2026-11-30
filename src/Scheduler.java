import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Places tasks into the free blocks of a week. */
public class Scheduler {

    /**
     * Fills the schedule and returns a warning for every task that did not fully fit.
     *
     * Tasks are handled earliest deadline first. This is a simple greedy approach:
     * the task that is due soonest gets first pick of the free time, which gives
     * the best chance that everything with a deadline still fits.
     */
    public static List<String> schedule(List<Task> tasks, Schedule week) {
        List<Task> ordered = new ArrayList<>(tasks);
        // The sort is stable, so tasks with the same deadline stay in file order.
        ordered.sort(Comparator.comparingInt(Task::getDeadlineDay));

        List<String> warnings = new ArrayList<>();
        for (Task task : ordered) {
            int remaining = placeTask(task, week);
            if (remaining > 0) {
                warnings.add("Not enough free time for '" + task.getName() + "': "
                        + remaining + " of " + task.getHoursNeeded()
                        + " hours could not be scheduled before "
                        + Days.NAMES[task.getDeadlineDay()] + ".");
            }
        }
        return warnings;
    }

    /** Uses the earliest free blocks up to the deadline. Returns hours that did not fit. */
    private static int placeTask(Task task, Schedule week) {
        int remaining = task.getHoursNeeded();
        for (int day = 0; day <= task.getDeadlineDay() && remaining > 0; day++) {
            for (int hour = Schedule.START_HOUR; hour < Schedule.END_HOUR && remaining > 0; hour++) {
                if (week.isFree(day, hour)) {
                    week.place(day, hour, task.getName());
                    remaining--;
                }
            }
        }
        return remaining;
    }
}
