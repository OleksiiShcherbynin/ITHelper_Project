package sk.fiit.ithelper.station;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.task.WifiFixTask;

import static org.junit.jupiter.api.Assertions.*;

class StationCoverageTest {

    @Test
    void testInteractiveObjectBasics() {
        InteractiveObject station = new Printer(100, 100);
        assertEquals("Printer", station.getName());
        assertTrue(station.isAvailable());
        assertFalse(station.hasTask());
        
        Task task = new WifiFixTask();
        station.assignTask(task);
        assertTrue(station.hasTask());
        assertFalse(station.isAvailable());
        
        station.startInteraction();
        station.interact(new Player(0, 0), 1.0f);
        station.stopInteraction();
        
        station.finishTask();
        assertFalse(station.hasTask());
        assertEquals(StationState.COOLDOWN, station.getState());
    }

    @Test
    void testStationStateTransition() {
        InteractiveObject station = new ServerRack(200, 200);
        station.setState(StationState.COOLDOWN);
        assertFalse(station.isAvailable());
        station.update(10.0f); // Should finish cooldown
        assertTrue(station.isAvailable());
    }
    
    @Test
    void testReceptionDesk() {
        ReceptionDesk desk = new ReceptionDesk(0, 0);
        desk.interact(new Player(0,0), 0.1f);
        desk.update(0.1f);
        assertTrue(desk.isAvailable());
    }

    @Test
    void testHighlightsAndGetters() {
        Printer printer = new Printer(10, 20);
        printer.setHighlighted(true);
        printer.setHighlighted(false);
        
        assertEquals(10, printer.getX());
        assertEquals(20, printer.getY());
        assertNotNull(printer.getBounds());
        
        printer.setAvailable(true);
        assertTrue(printer.isAvailable());
        printer.setAvailable(false);
        assertFalse(printer.isAvailable());
        
        printer.setSize(200, 200);
        assertEquals(200, printer.getWidth());
        assertEquals(200, printer.getHeight());
        
        assertNotNull(printer.getInteractionHint());
        assertNotNull(printer.getStationId());
        
        printer.dispose();
    }
}
