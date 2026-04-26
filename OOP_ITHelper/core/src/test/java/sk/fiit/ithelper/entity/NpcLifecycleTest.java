package sk.fiit.ithelper.entity;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.task.WifiFixTask;
import static org.junit.jupiter.api.Assertions.*;

class NpcLifecycleTest {

    @Test
    void testFullNpcLifecycle() {
        Npc npc = new Npc(0, 0, "LifecycleNPC", NpcSkin.DEAN);
        
        // Path to station
        float[] toStation = {10, 10, 20, 20};
        float[] toExit = {0, 0};
        npc.setPaths(toStation, toExit);
        npc.setState(NpcState.MOVING_TO_STATION);
        
        // Update to move through waypoints
        for(int i=0; i<100; i++) npc.update(0.1f);
        
        // At station
        npc.setState(NpcState.AT_STATION);
        npc.update(1.0f);
        
        // Task delivered and happy departure
        npc.setAssignedTask(new WifiFixTask());
        npc.markTaskDelivered();
        npc.beginDepartingHappy();
        assertEquals(NpcState.DEPARTING_HAPPY, npc.getState());
        
        // Move to exit
        for(int i=0; i<100; i++) npc.update(0.1f);
        
        // Final state
        npc.setState(NpcState.DONE);
        assertTrue(npc.isTaskDelivered());
        assertNotNull(npc.toString());
    }
}
