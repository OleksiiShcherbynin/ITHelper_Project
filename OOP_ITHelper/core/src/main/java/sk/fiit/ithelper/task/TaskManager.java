package sk.fiit.ithelper.task;

import sk.fiit.ithelper.station.InteractiveObject;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

public class TaskManager {

    // очередь
    private final Queue<Task> Queue;
    private final Random rng;

    public TaskManager() {
        Queue = new LinkedList<>();
        rng = new Random();
        fillQueue();
    }

    // набить очередь
    private void fillQueue() {
        for (int i = 0; i < 10; i++) {
            Queue.add(makeRandomTask());
        }
    }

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
        int roll = rng.nextInt(3);
        return switch (roll) {
            case 0 -> new WifiFixTask();
            case 1 -> new ServerMaintenanceTask();
            case 2 -> new PrinterRepairTask();
            default -> new WifiFixTask();

        };

    }

    public boolean hasTasksLeft() { return !Queue.isEmpty(); }
}
