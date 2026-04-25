package sk.fiit.ithelper.exceptions;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.station.StationState;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.entity.Player;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * The type Exception test.
 */
public class ExceptionTest {

    /**
     * Test invalid station state exception.
     */
    @Test
    public void testInvalidStationStateException() {
        TestStation station = new TestStation();
        station.setState(StationState.BUSY);

        assertThrows(InvalidStationStateException.class, () -> {
            station.assignTask(new TestTask());
        });
    }

    /**
     * Test game load exception.
     */
    @Test
    public void testGameLoadException() {
        assertThrows(GameLoadException.class, () -> {
            throw new GameLoadException("Test");
        });
    }

    private static class TestStation extends InteractiveObject {
        /**
         * Instantiates a new Test station.
         */
        public TestStation() { super(0, 0, "Test"); }
        @Override public void update(float d) {}
        @Override public void render(SpriteBatch b) {}
    }

    private static class TestTask extends Task {
        /**
         * Instantiates a new Test task.
         */
        public TestTask() { super("Test", 1, 1); }
        @Override public void process(Player p, float d) {}
        @Override public String getTargetStationName() { return "Test"; }
    }
}
