package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Npc;
import sk.fiit.ithelper.entity.NpcState;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.task.TaskManager;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Npc spawn system test.
 */
class NpcSpawnSystemTest {

    /**
     * Fill initial queue creates three npcs.
     */
    @Test
    void fillInitialQueueCreatesThreeNpcs() {
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);

        for (int i = 0; i < 500; i++) {
            system.update(0.016f);
        }

        assertEquals(3, system.getQueueNpcs().size());
    }

    /**
     * Accept task from front npc returns task.
     */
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

    /**
     * Complete departure shifts queue and spawns new.
     */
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

    /**
     * Accept task returns null when npc not waiting.
     */
    @Test
    void acceptTaskReturnsNullWhenNpcNotWaiting() {
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);
        system.update(0.1f);
        // NPC is moving, not WAITING_IN_QUEUE yet
        assertNull(system.acceptTaskFromFrontNpc());
    }

    /**
     * Accept task from empty queue returns null.
     */
    @Test
    void acceptTaskFromEmptyQueueReturnsNull() {
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);
        assertNull(system.acceptTaskFromFrontNpc());
    }

    /**
     * Gets active npcs returns all.
     */
    @Test
    void getActiveNpcsReturnsAll() {
        TaskManager manager = new TaskManager();
        NpcSpawnSystem system = new NpcSpawnSystem(manager);
        for (int i = 0; i < 1000; i++) system.update(0.1f);
        assertFalse(system.getActiveNpcs().isEmpty());
    }
}
