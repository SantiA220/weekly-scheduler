import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/** Entry point: reads the CSV files, builds the week, prints it and saves schedule.txt. */
public class Main {
    private static final Path OUTPUT_FILE = Paths.get("schedule.txt");

    public static void main(String[] args) {
        // Optional arguments let you try other input files without editing the code.
        Path fixedPath = Paths.get(args.length > 0 ? args[0] : "data/fixed.csv");
        Path tasksPath = Paths.get(args.length > 1 ? args[1] : "data/tasks.csv");

        try {
            List<FixedEvent> events = CsvLoader.loadFixedEvents(fixedPath);
            List<Task> tasks = CsvLoader.loadTasks(tasksPath);

            Schedule week = new Schedule();
            for (FixedEvent event : events) {
                week.blockFixedEvent(event);
            }
            List<String> warnings = Scheduler.schedule(tasks, week);

            StringBuilder output = new StringBuilder(week.render());
            if (tasks.isEmpty()) {
                output.append("\nNo tasks found in ").append(tasksPath).append(".\n");
            }
            for (String warning : warnings) {
                output.append("\nWARNING: ").append(warning);
            }
            output.append("\n");

            System.out.print(output);
            Files.write(OUTPUT_FILE, output.toString().getBytes(StandardCharsets.UTF_8));
            System.out.println("Saved to " + OUTPUT_FILE);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
}
