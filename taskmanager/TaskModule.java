package common.taskmanager;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

// ===== Custom Exception =====
class TaskException extends Exception {
    public TaskException(String msg) {
        super(msg);
    }
}

// ===== Task Entity =====
class Task {
    private String description;
    private LocalTime startTime;
    private LocalTime endTime;
    private String priority;

    public Task(String description, String start, String end, String priority) throws TaskException {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            this.startTime = LocalTime.parse(start, formatter);
            this.endTime = LocalTime.parse(end, formatter);
        } catch (DateTimeParseException e) {
            throw new TaskException("Invalid time format. Use HH:mm.");
        }

        if (this.endTime.isBefore(this.startTime)) {
            throw new TaskException("End time must be after start time.");
        }
        this.description = description;
        this.priority = priority;
    }

    public String getDescription() { return description; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getPriority() { return priority; }

    @Override
    public String toString() {
        return startTime + " - " + endTime + ": " + description + " [" + priority + "]";
    }
}

// ===== Factory Pattern =====
class TaskFactory {
    public static Task createTask(String description, String start, String end, String priority) throws TaskException {
        return new Task(description, start, end, priority);
    }
}

// ===== Observer Pattern =====
interface TaskObserver {
    void onConflict(Task newTask, Task existingTask);
}

class TaskConflictObserver implements TaskObserver {
    public void onConflict(Task newTask, Task existingTask) {
        System.out.println("Error: Task \"" + newTask.getDescription() +
                "\" conflicts with existing task \"" + existingTask.getDescription() + "\".");
    }
}

// ===== Singleton Schedule Manager =====
class ScheduleManager {
    private static ScheduleManager instance;
    private final List<Task> tasks;
    private final List<TaskObserver> observers;

    private ScheduleManager() {
        tasks = new ArrayList<>();
        observers = new ArrayList<>();
        observers.add(new TaskConflictObserver()); // attach default observer
    }

    public static synchronized ScheduleManager getInstance() {
        if (instance == null) {
            instance = new ScheduleManager();
        }
        return instance;
    }

    public void addTask(String description, String start, String end, String priority) throws TaskException {
        Task newTask = TaskFactory.createTask(description, start, end, priority);

        for (Task existing : tasks) {
            boolean overlap = !(newTask.getEndTime().isBefore(existing.getStartTime())
                             || newTask.getStartTime().isAfter(existing.getEndTime()));
            if (overlap) {
                for (TaskObserver obs : observers) {
                    obs.onConflict(newTask, existing);
                }
                throw new TaskException("Task conflicts with existing task \"" + existing.getDescription() + "\".");
            }
        }
        tasks.add(newTask);
        tasks.sort(Comparator.comparing(Task::getStartTime));
        System.out.println("Task added successfully. No conflicts.");
    }

    public void removeTask(String description) throws TaskException {
        boolean removed = tasks.removeIf(t -> t.getDescription().equalsIgnoreCase(description));
        if (!removed) {
            throw new TaskException("Task not found.");
        }
        System.out.println("Task removed successfully.");
    }

    public void viewTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled for the day.");
        } else {
            for (Task t : tasks) {
                System.out.println(t);
            }
        }
    }
}
