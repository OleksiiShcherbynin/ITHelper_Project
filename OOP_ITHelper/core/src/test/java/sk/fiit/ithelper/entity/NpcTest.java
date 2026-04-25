package sk.fiit.ithelper.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The type Npc test.
 */
class NpcTest {

    /**
     * Npc moves to station and reaches it.
     */
    @Test
    void npcMovesToStationAndReachesIt() {
        Npc npc = new Npc(0f, 0f, "TestNPC");
        npc.setSpeed(100f);

        float[] pathToStation = { 0f, 0f, 100f, 0f };
        npc.setPaths(pathToStation, new float[] { 100f, 100f });

        assertEquals(NpcState.SPAWNED, npc.getState());

        npc.update(0.1f);
        assertEquals(NpcState.MOVING_TO_STATION, npc.getState());

        npc.update(0.1f);
        npc.update(1.0f);
        npc.update(0.1f);

        assertEquals(NpcState.WAITING_IN_QUEUE, npc.getState());
        assertEquals(100f, npc.getX(), 15f);
    }

    /**
     * Npc skin is assigned correctly.
     */
    @Test
    void npcSkinIsAssignedCorrectly() {
        Npc student = new Npc(0f, 0f, "S", NpcSkin.STUDENT);
        Npc teacher = new Npc(0f, 0f, "T", NpcSkin.TEACHER);
        Npc dean = new Npc(0f, 0f, "D", NpcSkin.DEAN);

        assertEquals(NpcSkin.STUDENT, student.getSkin());
        assertEquals(NpcSkin.TEACHER, teacher.getSkin());
        assertEquals(NpcSkin.DEAN, dean.getSkin());
    }
}
