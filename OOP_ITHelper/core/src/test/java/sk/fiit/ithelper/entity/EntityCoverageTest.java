package sk.fiit.ithelper.entity;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.task.WifiFixTask;

import static org.junit.jupiter.api.Assertions.*;

class EntityCoverageTest {

    @Test
    void testNpcMovementAndState() {
        Npc npc = new Npc(0, 0, "TestNPC", NpcSkin.STUDENT);
        assertEquals(NpcState.SPAWNED, npc.getState());

        npc.setQueueTarget(100, 100);
        npc.update(0.1f);

        npc.setState(NpcState.WAITING_IN_QUEUE);
        npc.update(1.0f);

        npc.setAssignedTask(new WifiFixTask());
        npc.markTaskDelivered();
        assertTrue(npc.isTaskDelivered());

        npc.beginDepartingHappy();
        assertEquals(NpcState.DEPARTING_HAPPY, npc.getState());
    }

    @Test
    void testClientEntity() {
        Client client = new Client(50, 50, new WifiFixTask());
        client.update(0.1f);
        assertNotNull(client.getTask());
    }

    @Test
    void testPlayerFacing() {
        Player player = new Player(0, 0);
        player.setMovementState(1, 0, true);
        player.update(0.1f);
        assertEquals(Player.Facing.BACK, player.getFacing());

        player.setMovementState(0, 1, true);
        player.update(0.1f);
        assertEquals(Player.Facing.RIGHT, player.getFacing());
    }

    private static class TestCharacter extends Character {
        public TestCharacter(float x, float y) {
            super(x, y, 100f, "Tester");
        }

        @Override
        public void move(float dx, float dy) {
            this.x += dx;
            this.y += dy;
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(com.badlogic.gdx.graphics.g2d.SpriteBatch batch) {
        }
    }

    @Test
    void testCharacterMovementOverloads() {
        TestCharacter tc = new TestCharacter(10, 10);
        tc.move(100, 100, 1.0f);
        assertTrue(tc.getX() > 10);

        tc.move(100, 100, 1000f);
        assertEquals(100, tc.getX());
        assertEquals(100, tc.getY());
        assertEquals("Tester", tc.getName());
    }
}
