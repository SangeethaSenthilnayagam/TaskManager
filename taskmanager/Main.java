package common.taskmanager;
import java.util.Scanner;
import java.util.logging.*;

public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // Setup logging
        Logger rootLogger = Logger.getLogger("");
        for (var handler : rootLogger.getHandlers()) {
            rootLogger.removeHandler(handler);
        }
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.ALL);
        rootLogger.addHandler(consoleHandler);
        rootLogger.setLevel(Level.ALL);

        Scanner scanner = new Scanner(System.in);
        ScheduleManager manager = ScheduleManager.getInstance();

        logger.info("Astronaut Daily Schedule Organizer started.");
        boolean running = true;

        while (running) {
            try {
                System.out.println("\n=== Astronaut Daily Schedule Organizer ===");
                System.out.println("1. Add Task");
                System.out.println("2. Remove Task");
                System.out.println("3. View Tasks");
                System.out.println("4. Exit");
                System.out.print("Enter choice: ");
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        System.out.print("Enter description: ");
                        String desc = scanner.nextLine();
                        System.out.print("Enter start time (HH:mm): ");
                        String start = scanner.nextLine();
                        System.out.print("Enter end time (HH:mm): ");
                        String end = scanner.nextLine();
                        System.out.print("Enter priority (High/Medium/Low): ");
                        String priority = scanner.nextLine();

                        manager.addTask(desc, start, end, priority);
                        break;
                    case "2":
                        System.out.print("Enter description to remove: ");
                        String rdesc = scanner.nextLine();
                        manager.removeTask(rdesc);
                        break;
                    case "3":
                        manager.viewTasks();
                        break;
                    case "4":
                        running = false;
                        logger.info("Application exiting...");
                        break;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            } catch (TaskException ex) {
                logger.warning(ex.getMessage());
                System.out.println("Error: " + ex.getMessage());
            } catch (Exception ex) {
                logger.severe("Unexpected error: " + ex.getMessage());
                System.out.println("An unexpected error occurred.");
            }
        }
        scanner.close();
    }
}
