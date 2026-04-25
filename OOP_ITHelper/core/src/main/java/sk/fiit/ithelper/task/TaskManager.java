package sk.fiit.ithelper.task;

import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.utils.Registry;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

/**
 * Manages the generation and assignment of tasks.
 */
public class TaskManager {

    // очередь
    private final Queue<Task> Queue;
    private final Random rng;
    private final Registry<java.util.function.Supplier<Task>> taskFactory;

    /**
     * Instantiates a new Task manager.
     */
    public TaskManager() {
        Queue = new LinkedList<>();
        rng = new Random();
        taskFactory = new Registry<>();
        initTaskFactory();
        fillQueue();
    }

    private void initTaskFactory() {
        taskFactory.register("wifi", WifiFixTask::new);
        taskFactory.register("server", ServerMaintenanceTask::new);
        taskFactory.register("printer", PrinterRepairTask::new);
        taskFactory.register("hardware", HardwareTask::new);
    }

    // набить очередь
    private void fillQueue() {
        for (int i = 0; i < 10; i++) {
            Queue.add(makeRandomTask());
        }
    }

    /**
     * Assign next task boolean.
     *
     * @param station the station
     * @return the boolean
     */
// взять задание - положить новое
    public boolean assignNextTask(InteractiveObject station) {
        if (station == null || !station.isAvailable() || station.hasTask()) {
            return false;
        }

        Task next = takeNextTask();
        if (next == null) {
            return false;
        }

        station.assignTask(next);
        return true;
    }

    /**
     * Take next task task.
     *
     * @return the task
     */
    public Task takeNextTask() {
        if (Queue.isEmpty()) {
            fillQueue();
        }

        Task next = Queue.poll();
        if (next == null) {
            return null;
        }

        Queue.add(makeRandomTask());
        return next;
    }

    private Task makeRandomTask() {
        int roll = rng.nextInt(4);
        String type = switch (roll) {
            case 0 -> "wifi";
            case 1 -> "server";
            case 2 -> "printer";
            case 3 -> "hardware";
            default -> "wifi";
        };
        return taskFactory.get(type).get();
    }

    /**
     * Has tasks left boolean.
     *
     * @return the boolean
     */
    public boolean hasTasksLeft() { return !Queue.isEmpty(); }
}
