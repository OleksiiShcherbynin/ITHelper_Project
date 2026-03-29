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
    public void assignNextTask(InteractiveObject station) {
        if (Queue.isEmpty()) return;

        Task next = Queue.poll();
        station.assignTask(next);
        Queue.add(makeRandomTask());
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
