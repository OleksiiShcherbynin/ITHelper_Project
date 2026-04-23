package sk.fiit.ithelper.core;

public final class GameConfig {

    public static final float DEFAULT_NPC_SPAWN_INTERVAL = 8f;
    public static final float DEFAULT_NPC_SPEED = 130f;
    public static final int DEFAULT_MAX_ACTIVE_NPCS = 3;
    public static final float DEFAULT_NPC_WAIT_TIMEOUT = 2.5f;

    private final float npcSpawnInterval;
    private final float npcSpeed;
    private final int maxActiveNpcs;
    private final float npcWaitTimeout;

    public GameConfig(float npcSpawnInterval, float npcSpeed, int maxActiveNpcs, float npcWaitTimeout) {
        this.npcSpawnInterval = (npcSpawnInterval > 0f) ? npcSpawnInterval : DEFAULT_NPC_SPAWN_INTERVAL;
        this.npcSpeed = (npcSpeed > 0f) ? npcSpeed : DEFAULT_NPC_SPEED;
        this.maxActiveNpcs = Math.max(1, maxActiveNpcs);
        this.npcWaitTimeout = (npcWaitTimeout > 0f) ? npcWaitTimeout : DEFAULT_NPC_WAIT_TIMEOUT;
    }

    public static GameConfig defaults() {
        return new GameConfig(
            DEFAULT_NPC_SPAWN_INTERVAL,
            DEFAULT_NPC_SPEED,
            DEFAULT_MAX_ACTIVE_NPCS,
            DEFAULT_NPC_WAIT_TIMEOUT
        );
    }

    public float getNpcSpawnInterval() {
        return npcSpawnInterval;
    }

    public float getNpcSpeed() {
        return npcSpeed;
    }

    public int getMaxActiveNpcs() {
        return maxActiveNpcs;
    }

    public float getNpcWaitTimeout() {
        return npcWaitTimeout;
    }
}

