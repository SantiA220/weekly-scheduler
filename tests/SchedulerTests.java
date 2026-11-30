import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Plain-Java tests (no libraries). Run with: java -cp out SchedulerTests */
public class SchedulerTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws IOException {
        parsesDayNames();
        rejectsBadDay();
        fixedEventBlocksTime();
        taskUsesEarliestFreeBlocks();
        taskSkipsBusyBlocks();
        earliestDeadlineGetsFirstPick();
        warnsWhenNotEnoughTime();
        emptyTaskListIsFine();
        highPriorityGetsFirstPick();
        loaderRejectsBadPriority();
        loaderReadsPriorityColumn();
        loaderReportsMissingFile();
        loaderReportsBadLine();
        loaderSkipsBlankLinesAndComments();

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void parsesDayNames() {
        check("Days.parse accepts 'Monday' and 'sun'", Days.parse("Monday") == 0 && Days.parse("sun") == 6);
    }

    private static void rejectsBadDay() {
        boolean threw = false;
        try {
            Days.parse("Funday");
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        check("Days.parse rejects 'Funday'", threw);
    }

    private static void fixedEventBlocksTime() {
        Schedule week = new Schedule();
        week.blockFixedEvent(new FixedEvent("Class", 0, 9, 11));
        check("fixed event blocks 9 and 10", !week.isFree(0, 9) && !week.isFree(0, 10));
        check("fixed event leaves 11 free", week.isFree(0, 11));
    }

    private static void taskUsesEarliestFreeBlocks() {
        Schedule week = new Schedule();
        Scheduler.schedule(Collections.singletonList(new Task("HW", 2, 0)), week);
        check("task fills 8 and 9 on Monday", !week.isFree(0, 8) && !week.isFree(0, 9) && week.isFree(0, 10));
    }

    private static void taskSkipsBusyBlocks() {
        Schedule week = new Schedule();
        week.blockFixedEvent(new FixedEvent("Class", 0, 8, 10));
        Scheduler.schedule(Collections.singletonList(new Task("HW", 1, 0)), week);
        check("task is placed after the class", !week.isFree(0, 10));
    }

    private static void earliestDeadlineGetsFirstPick() {
        Schedule week = new Schedule();
        // Listed late-deadline first on purpose: the sort should still serve Mon first.
        List<Task> tasks = Arrays.asList(new Task("Later", 1, 6), new Task("Sooner", 1, 0));
        Scheduler.schedule(tasks, week);
        check("task due Monday is scheduled on Monday", !week.isFree(0, 8) && !week.isFree(0, 9));
    }

    private static void warnsWhenNotEnoughTime() {
        Schedule week = new Schedule();
        // Monday has 14 free blocks, so 15 hours due Monday cannot fit.
        List<String> warnings = Scheduler.schedule(Collections.singletonList(new Task("Big", 15, 0)), week);
        check("warning is returned when a task does not fit", warnings.size() == 1);
    }

    private static void emptyTaskListIsFine() {
        List<String> warnings = Scheduler.schedule(Collections.<Task>emptyList(), new Schedule());
        check("empty task list gives no warnings", warnings.isEmpty());
    }

    private static void highPriorityGetsFirstPick() {
        Schedule week = new Schedule();
        // The low-priority task is due sooner, but the high-priority one should still go first.
        List<Task> tasks = Arrays.asList(new Task("Low", 1, 0, 3), new Task("High", 1, 6, 1));
        Scheduler.schedule(tasks, week);
        check("high priority task takes the 8:00 block", !week.isFree(0, 8) && !week.isFree(0, 9));
    }

    private static void loaderRejectsBadPriority() throws IOException {
        Path file = Files.createTempFile("tasks", ".csv");
        Files.write(file, Arrays.asList("name,hoursNeeded,deadlineDay,priority", "HW,2,Tue,9"));
        String message = "";
        try {
            CsvLoader.loadTasks(file);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }
        check("priority outside 1-3 is rejected", message.contains("priority"));
    }

    private static void loaderReadsPriorityColumn() throws IOException {
        Path file = Files.createTempFile("tasks", ".csv");
        Files.write(file, Arrays.asList("name,hoursNeeded,deadlineDay,priority", "HW,2,Tue,1", "Game,1,Wed"));
        List<Task> tasks = CsvLoader.loadTasks(file);
        check("priority column is read, and is optional",
                tasks.get(0).getPriority() == 1 && tasks.get(1).getPriority() == Task.DEFAULT_PRIORITY);
    }

    private static void loaderReportsMissingFile() throws IOException {
        boolean threw = false;
        try {
            CsvLoader.loadTasks(Path.of("does-not-exist.csv"));
        } catch (IOException e) {
            threw = e.getMessage().contains("File not found");
        }
        check("missing file gives a clear error", threw);
    }

    private static void loaderReportsBadLine() throws IOException {
        Path file = Files.createTempFile("tasks", ".csv");
        Files.write(file, Arrays.asList("name,hoursNeeded,deadlineDay", "HW,abc,Mon"));
        String message = "";
        try {
            CsvLoader.loadTasks(file);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
        }
        check("bad number is reported with its line", message.contains("line 2") && message.contains("abc"));
    }

    private static void loaderSkipsBlankLinesAndComments() throws IOException {
        Path file = Files.createTempFile("tasks", ".csv");
        Files.write(file, Arrays.asList("name,hoursNeeded,deadlineDay", "", "# a comment", "HW,2,Tue"));
        check("blank lines and comments are skipped", CsvLoader.loadTasks(file).size() == 1);
    }

    private static void check(String description, boolean condition) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("FAILED: " + description);
        }
    }
}
