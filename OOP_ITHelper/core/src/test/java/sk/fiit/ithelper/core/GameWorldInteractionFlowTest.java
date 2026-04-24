package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameWorldInteractionFlowTest {

    @Test
    void worldCreatesWithoutErrors() {
        GameWorld world = new GameWorld();
        assertNotNull(world.getPlayer());
        assertNotNull(world.getObjects());
        assertNotNull(world.getNpcs());
    }

    @Test
    void receptionDeskInteractionGivesPlayerTask() {
        GameWorld world = new GameWorld();
        world.getPlayer().setPosition(1080f, 150f);

        for (int i = 0; i < 1000; i++) {
            world.update(0.016f, WorldInputState.none());
        }

        world.update(0.016f, new WorldInputState(0f, 0f, true, true));

        assertNotNull(world.getActivePlayerTask());
    }
}
