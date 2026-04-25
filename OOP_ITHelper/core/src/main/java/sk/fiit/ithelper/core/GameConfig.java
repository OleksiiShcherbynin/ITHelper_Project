package sk.fiit.ithelper.core;

/**
 * The type Game config.
 */
public final class GameConfig {

    /**
     * The constant DEFAULT_NPC_SPAWN_INTERVAL.
     */
    public static final float DEFAULT_NPC_SPAWN_INTERVAL = 8f;
    /**
     * The constant DEFAULT_NPC_SPEED.
     */
    public static final float DEFAULT_NPC_SPEED = 130f;
    /**
     * The constant DEFAULT_MAX_ACTIVE_NPCS.
     */
    public static final int DEFAULT_MAX_ACTIVE_NPCS = 3;
    /**
     * The constant DEFAULT_NPC_WAIT_TIMEOUT.
     */
    public static final float DEFAULT_NPC_WAIT_TIMEOUT = 2.5f;

    private final float npcSpawnInterval;
    private final float npcSpeed;
    private final int maxActiveNpcs;
    private final float npcWaitTimeout;

    /**
     * Instantiates a new Game config.
     *
     * @param npcSpawnInterval the npc spawn interval
     * @param npcSpeed         the npc speed
     * @param maxActiveNpcs    the max active npcs
     * @param npcWaitTimeout   the npc wait timeout
     */
    public GameConfig(float npcSpawnInterval, float npcSpeed, int maxActiveNpcs, float npcWaitTimeout) {
        this.npcSpawnInterval = (npcSpawnInterval > 0f) ? npcSpawnInterval : DEFAULT_NPC_SPAWN_INTERVAL;
        this.npcSpeed = (npcSpeed > 0f) ? npcSpeed : DEFAULT_NPC_SPEED;
        this.maxActiveNpcs = Math.max(1, maxActiveNpcs);
        this.npcWaitTimeout = (npcWaitTimeout > 0f) ? npcWaitTimeout : DEFAULT_NPC_WAIT_TIMEOUT;
    }

    /**
     * Defaults game config.
     *
     * @return the game config
     */
    public static GameConfig defaults() {
        return new GameConfig(
            DEFAULT_NPC_SPAWN_INTERVAL,
            DEFAULT_NPC_SPEED,
            DEFAULT_MAX_ACTIVE_NPCS,
            DEFAULT_NPC_WAIT_TIMEOUT
        );
    }

    /**
     * Gets npc spawn interval.
     *
     * @return the npc spawn interval
     */
    public float getNpcSpawnInterval() {
        return npcSpawnInterval;
    }

    /**
     * Gets npc speed.
     *
     * @return the npc speed
     */
    public float getNpcSpeed() {
        return npcSpeed;
    }

    /**
     * Gets max active npcs.
     *
     * @return the max active npcs
     */
    public int getMaxActiveNpcs() {
        return maxActiveNpcs;
    }

    /**
     * Gets npc wait timeout.
     *
     * @return the npc wait timeout
     */
    public float getNpcWaitTimeout() {
        return npcWaitTimeout;
    }
}

