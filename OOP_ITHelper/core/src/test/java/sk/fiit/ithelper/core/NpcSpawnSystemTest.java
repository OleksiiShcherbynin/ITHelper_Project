package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Npc;
import sk.fiit.ithelper.entity.NpcState;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.task.TaskManager;

import static org.junit.jupiter.api.Assertions.*;

class NpcSpawnSystemTest {

    @Test
    void fillInitialQueueCreatesThreeNpcs() {
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);

        for (int i = 0; i < 500; i++) {
            system.update(0.016f);
        }

        assertEquals(3, system.getQueueNpcs().size());
    }

    @Test
    void acceptTaskFromFrontNpcReturnsTask() {
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);

        for (int i = 0; i < 1500; i++) {
            system.update(0.016f);
        }

        Npc front = system.getFrontNpc();
        assertNotNull(front);
        assertEquals(NpcState.WAITING_IN_QUEUE, front.getState());

        Task task = system.acceptTaskFromFrontNpc();
        assertNotNull(task);
        assertEquals(NpcState.WAITING_IN_QUEUE, front.getState());
    }

    @Test
    void completeDepartureShiftsQueueAndSpawnsNew() {
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);

        for (int i = 0; i < 1500; i++) {
            system.update(0.016f);
        }

        system.acceptTaskFromFrontNpc();
        system.completeFrontNpcDeparture();

        assertEquals(2, system.getQueueNpcs().size());
    }
}
