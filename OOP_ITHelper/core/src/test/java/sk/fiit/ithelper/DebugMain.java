package sk.fiit.ithelper;

import sk.fiit.ithelper.core.NpcSpawnSystem;
import sk.fiit.ithelper.entity.Npc;
import sk.fiit.ithelper.task.TaskManager;
import sk.fiit.ithelper.task.Task;

/**
 * The type Debug main.
 */
public class DebugMain {
    /**
     * The entry point of application.
     *
     * @param args the input arguments
     */
    public static void main(String[] args) {
        System.out.println("Starting debug...");
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);
        system.fillInitialQueue();

        System.out.println("Queue size: " + system.getQueueNpcs().size());

        for (int i = 0; i < 1500; i++) {
            system.update(0.016f);
        }

        Npc front = system.getFrontNpc();
        System.out.println("Front NPC state: " + (front != null ? front.getState() : "null"));

        Task task = system.acceptTaskFromFrontNpc();
        System.out.println("Accepted task: " + (task != null ? task.getName() : "null"));
    }
}
